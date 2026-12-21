package br.com.notehub.domain.code;

import java.util.UUID;

public interface SponsorshipCodeService {

    void redeem(UUID idFromToken, String code);

}