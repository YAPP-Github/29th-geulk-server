package com.yapp.geulk.auth.domain;

import com.yapp.geulk.global.common.BaseTimeEntity;
import com.yapp.geulk.global.error.RestApiException;
import com.yapp.geulk.member.domain.Member;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static com.yapp.geulk.global.error.ErrorCode.AUTH_INVALID_REFRESH_TOKEN;
import static jakarta.persistence.FetchType.LAZY;
import static jakarta.persistence.GenerationType.IDENTITY;
import static lombok.AccessLevel.PROTECTED;

@Entity
@Getter
@Table(name = "refresh_tokens")
@NoArgsConstructor(access = PROTECTED)
public class RefreshToken extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false)
    private String tokenHash;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    public static RefreshToken create(
            Member member,
            String tokenHash,
            LocalDateTime expiresAt
    ) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.member = member;
        refreshToken.tokenHash = tokenHash;
        refreshToken.expiresAt = expiresAt;
        return refreshToken;
    }

    public void rotate(
            String newTokenHash,
            LocalDateTime newExpiresAt,
            LocalDateTime now
    ) {
        if (!expiresAt.isAfter(now)) {
            throw new RestApiException(AUTH_INVALID_REFRESH_TOKEN);
        }
        tokenHash = newTokenHash;
        expiresAt = newExpiresAt;
    }
}
