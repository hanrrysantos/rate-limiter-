package br.com.hanrry.rate_limiting.service;

import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Service
public class RateLimitService {

    private final ReactiveStringRedisTemplate redisTemplate;

    public RateLimitService(ReactiveStringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public Mono<Boolean> isAllowed(String apiKey, int limitRpm) {
        long currentMinute = Instant.now().getEpochSecond() / 60;

        String redisKey = "rate:limiter:" + apiKey + ":" + currentMinute;

        return redisTemplate.opsForValue().increment(redisKey)
                .flatMap(currentCount -> {
                    if (currentCount == 1) {
                        return redisTemplate.expire(redisKey, java.time.Duration.ofMinutes(1))
                                .map(expired -> currentCount <= limitRpm);
                    }

                    return Mono.just(currentCount <= limitRpm);
                });
    }
}