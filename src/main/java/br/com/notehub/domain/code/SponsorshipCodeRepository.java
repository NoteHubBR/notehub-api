package br.com.notehub.domain.code;

import br.com.notehub.domain.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface SponsorshipCodeRepository extends JpaRepository<SponsorshipCode, UUID> {

    @Modifying
    @Query("""
            update SponsorshipCode c set c.user = :user, c.redeemedAt = :now
            where c.code = :code and c.redeemedAt is null
            """)
    int claim(@Param("code") String code, @Param("user") User user, @Param("now") Instant now);

}