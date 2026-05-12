package hr.algebra.jbernardic.javaweb.repository;

import hr.algebra.jbernardic.javaweb.model.RefreshToken;
import hr.algebra.jbernardic.javaweb.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    void deleteAllByExpiryDateLessThanEqualAndUser(Instant now, User user);
}
