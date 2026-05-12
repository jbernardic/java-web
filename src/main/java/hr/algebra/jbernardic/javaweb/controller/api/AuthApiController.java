package hr.algebra.jbernardic.javaweb.controller.api;

import hr.algebra.jbernardic.javaweb.dto.LoginRequest;
import hr.algebra.jbernardic.javaweb.dto.LoginResponse;
import hr.algebra.jbernardic.javaweb.dto.RefreshRequest;
import hr.algebra.jbernardic.javaweb.security.JwtService;
import hr.algebra.jbernardic.javaweb.security.UserDetailsServiceImpl;
import hr.algebra.jbernardic.javaweb.service.RefreshTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthApiController {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsServiceImpl userDetailsService;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid username or password"));
        }
        var user = userDetailsService.loadUserByUsername(request.username());
        var accessToken = jwtService.generateToken(user);
        var refreshToken = refreshTokenService.createToken(user);
        return ResponseEntity.ok(new LoginResponse(accessToken, refreshToken.getToken()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@Valid @RequestBody RefreshRequest request) {
        var tokenOpt = refreshTokenService.findByToken(request.refreshToken());
        if (tokenOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid refresh token"));
        }
        var refreshToken = tokenOpt.get();
        refreshTokenService.deleteById(refreshToken.getId());
        if (refreshTokenService.isExpired(refreshToken)) {
            refreshTokenService.purgeExpiredTokens(refreshToken.getUser());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Refresh token expired, please login again"));
        }
        var newRefresh = refreshTokenService.createToken(refreshToken.getUser());
        var accessToken = jwtService.generateToken(refreshToken.getUser());
        return ResponseEntity.ok(new LoginResponse(accessToken, newRefresh.getToken()));
    }
}
