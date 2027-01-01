package com.yapp.geulk.auth.repository;

import com.yapp.geulk.auth.domain.RefreshToken;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import static jakarta.persistence.LockModeType.PESSIMISTIC_WRITE;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @Lock(PESSIMISTIC_WRITE)
    Optional<RefreshToken> findByTokenHash(String tokenHash);
}
