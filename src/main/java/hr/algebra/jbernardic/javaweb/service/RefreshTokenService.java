package hr.algebra.jbernardic.javaweb.service;

import hr.algebra.jbernardic.javaweb.model.RefreshToken;
import hr.algebra.jbernardic.javaweb.model.User;
import hr.algebra.jbernardic.javaweb.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh-expiration-ms:604800000}")
    private long refreshExpirationMs;

    public RefreshToken createToken(User user) {
        var token = new RefreshToken();
        token.setUser(user);
        token.setToken(UUID.randomUUID().toString());
        token.setExpiryDate(Instant.now().plusMillis(refreshExpirationMs));
        return refreshTokenRepository.save(token);
    }

    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    public boolean isExpired(RefreshToken token) {
        return token.getExpiryDate().isBefore(Instant.now());
    }

    public void deleteById(Long id) {
        refreshTokenRepository.deleteById(id);
    }

    @Transactional
    public void purgeExpiredTokens(User user) {
        refreshTokenRepository.deleteAllByExpiryDateLessThanEqualAndUser(Instant.now(), user);
    }
}
