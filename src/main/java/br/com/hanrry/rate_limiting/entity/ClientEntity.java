package br.com.hanrry.rate_limiting.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "tb_clients")
public class ClientEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nameEnterprise;

    @Column(unique = true)
    private UUID apiKey;

    @ManyToOne
    @JoinColumn(name = "plan_id")
    private PlanEntity plan;

    @PrePersist
    public void prePersist() {
        if (this.apiKey == null) {
            this.apiKey = UUID.randomUUID();
        }
    }
}
