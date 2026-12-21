package br.com.notehub.domain.code;

import br.com.notehub.domain.user.User;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sponsorship_codes")
@Data
@NoArgsConstructor
public class SponsorshipCode {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(insertable = false, updatable = false)
    private Instant createdAt;

    private Instant redeemedAt;

}