package br.com.notehub.application.payment;

import br.com.notehub.domain.code.SponsorshipCodeRepository;
import br.com.notehub.domain.code.SponsorshipCodeService;
import br.com.notehub.domain.user.User;
import br.com.notehub.domain.user.UserRepository;
import br.com.notehub.infra.exception.CustomExceptions;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SponsorshipCodeServiceImpl implements SponsorshipCodeService {

    private final SponsorshipCodeRepository codeRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void redeem(UUID idFromToken, String code) {
        User user = userRepository.findById(idFromToken).orElseThrow(EntityNotFoundException::new);
        if (user.isSponsor()) throw new CustomExceptions.SponsorshipAlreadyExists();
        int claimed = codeRepository.claim(code.trim().toUpperCase(), user, Instant.now());
        if (claimed == 0) throw new CustomExceptions.SponsorshipCodeNotExists();
        user.setSponsor(true);
    }

}