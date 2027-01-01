package com.yapp.geulk.auth.service;

import com.yapp.geulk.auth.dto.request.LoginRequest;
import com.yapp.geulk.auth.dto.request.ReissueTokenRequest;
import com.yapp.geulk.auth.dto.response.LoginResponse;
import com.yapp.geulk.auth.dto.response.TokenResponse;
import com.yapp.geulk.member.domain.Member;
import com.yapp.geulk.socialaccount.domain.SocialAccount;
import com.yapp.geulk.socialaccount.domain.SocialProvider;
import com.yapp.geulk.socialaccount.infra.SocialTokenVerifier;
import com.yapp.geulk.socialaccount.repository.SocialAccountRepository;
import com.yapp.geulk.socialaccount.service.SocialAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SocialAccountService socialAccountService;
    private final TokenService tokenService;

    private final SocialAccountRepository socialAccountRepository;

    private final SocialTokenVerifier socialTokenVerifier;

    public LoginResponse login(LoginRequest request) {
        SocialProvider provider = request.provider();
        String providerUserId = socialTokenVerifier.verify(provider, request.idToken());

        Member member = socialAccountRepository.findByProviderAndProviderUserId(provider, providerUserId)
                .map(SocialAccount::getMember)
                .orElseGet(() -> registerMember(provider, providerUserId));

        return LoginResponse.of(tokenService.issueTokens(member), member.isOnboarded());
    }

    public TokenResponse reissueToken(ReissueTokenRequest request) {
        return tokenService.rotateTokens(request.refreshToken());
    }

    private Member registerMember(
            SocialProvider provider,
            String providerUserId
    ) {
        try {
            return socialAccountService.registerMember(provider, providerUserId);
        } catch (DataIntegrityViolationException e) {
            return socialAccountRepository.findByProviderAndProviderUserId(provider, providerUserId)
                    .map(SocialAccount::getMember)
                    .orElseThrow(() -> e);
        }
    }
}
