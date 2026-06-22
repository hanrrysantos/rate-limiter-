fpackage br.com.hanrry.rate_limiting.filter;

import br.com.hanrry.rate_limiting.entity.ClientEntity;
import br.com.hanrry.rate_limiting.repository.IClientRepository;
import br.com.hanrry.rate_limiting.service.RateLimitService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private final IClientRepository clientRepository;
    private final RateLimitService rateLimiterService;

    public RateLimitingFilter(IClientRepository clientRepository, RateLimitService rateLimiterService) {
        this.clientRepository = clientRepository;
        this.rateLimiterService = rateLimiterService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        if (path.startsWith("/api/v1/admin")) {
            filterChain.doFilter(request, response);
            return;
        }

        String apiKeyHeader = request.getHeader("X-API-KEY");

        if (apiKeyHeader == null || apiKeyHeader.isBlank()) {
            sendErrorResponse(response, HttpStatus.UNAUTHORIZED, "Missing X-API-KEY header");
            return;
        }

        try {
            UUID apiKey = UUID.fromString(apiKeyHeader);
            ClientEntity client = clientRepository.findByApiKey(apiKey)
                    .orElseThrow(() -> new RuntimeException("Client not found with the provided API Key"));

            boolean isAllowed = Boolean.TRUE.equals(rateLimiterService.isAllowed(client.getApiKey().toString(), client.getPlan().getLimitRpm()).block());

            if (!isAllowed) {
                sendErrorResponse(response, HttpStatus.TOO_MANY_REQUESTS, "Rate limit exceeded. Try again in the next minute.");
                return;
            }

            filterChain.doFilter(request, response);

        } catch (IllegalArgumentException e) {
            sendErrorResponse(response, HttpStatus.BAD_REQUEST, "Invalid API Key format");
        } catch (RuntimeException e) {
            sendErrorResponse(response, HttpStatus.UNAUTHORIZED, e.getMessage());
        }
    }

    private void sendErrorResponse(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json");
        response.getWriter().write(String.format("{\"error\": \"%s\", \"status\": %d}", message, status.value()));
    }
}