package com.yapp.geulk.auth.support;

import java.util.Base64;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RefreshTokenProviderTest {

    private final RefreshTokenProvider refreshTokenProvider = new RefreshTokenProvider();

    @Test
    @DisplayName("토큰은 32바이트 난수이고 매번 다르다")
    void createRefreshToken() {
        assertThat(Base64.getUrlDecoder().decode(refreshTokenProvider.createRefreshToken())).hasSize(32);
        assertThat(Stream.generate(refreshTokenProvider::createRefreshToken).limit(100))
                .doesNotHaveDuplicates();
    }

    @Test
    @DisplayName("해시는 SHA-256 16진수 문자열이다")
    void hashRefreshToken() {
        assertThat(refreshTokenProvider.hashRefreshToken("abc"))
                .isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
    }
}
