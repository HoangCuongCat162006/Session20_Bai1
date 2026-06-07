package ra.edu.Bai1.auth.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ra.edu.Bai1.auth.dto.AuthRequest;
import ra.edu.Bai1.auth.dto.AuthResponse;
import ra.edu.Bai1.employee.entity.Employee;
import ra.edu.Bai1.employee.entity.Token;
import ra.edu.Bai1.employee.entity.TokenType;
import ra.edu.Bai1.employee.repository.EmployeeRepository;
import ra.edu.Bai1.employee.repository.TokenRepository;
import ra.edu.Bai1.security.JwtService;

@Service
public class AuthService {
    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(EmployeeRepository employeeRepository, TokenRepository tokenRepository, JwtService jwtService, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.tokenRepository = tokenRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse login(AuthRequest request) {
        Employee employee = employeeRepository.findByUsername(request.getUsername())
                .filter(e -> e.isActive() && passwordEncoder.matches(request.getPassword(), e.getPassword()))
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));

        String accessToken = jwtService.generateAccessToken(employee);
        String refreshToken = jwtService.generateRefreshToken(employee);
        saveToken(employee, accessToken, TokenType.ACCESS, false, false);
        saveToken(employee, refreshToken, TokenType.REFRESH, false, false);
        return new AuthResponse(accessToken, refreshToken);
    }

    @Transactional
    public AuthResponse refresh(String refreshTokenValue) {
        Token storedToken = tokenRepository.findByTokenValue(refreshTokenValue)
                .filter(token -> token.getTokenType() == TokenType.REFRESH)
                .filter(token -> !token.isRevoked() && !token.isExpired())
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));
        if (!jwtService.isTokenValid(refreshTokenValue)) {
            throw new RuntimeException("Invalid refresh token");
        }
        String username = jwtService.extractUsername(refreshTokenValue);
        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        if (storedToken.getEmployee() == null || !storedToken.getEmployee().getId().equals(employee.getId())) {
            throw new RuntimeException("Invalid refresh token");
        }
        String newAccessToken = jwtService.generateAccessToken(employee);
        saveToken(employee, newAccessToken, TokenType.ACCESS, false, false);
        return new AuthResponse(newAccessToken, refreshTokenValue);
    }

    @Transactional
    public void logout(Employee employee) {
        List<Token> tokens = tokenRepository.findByEmployeeAndRevokedFalseAndExpiredFalse(employee);
        tokens.stream().forEach(token -> {
            token.setRevoked(true);
            token.setExpired(true);
        });
        tokenRepository.saveAll(tokens);
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
    }

    private void saveToken(Employee employee, String tokenValue, TokenType tokenType, boolean revoked, boolean expired) {
        Token token = new Token();
        token.setEmployee(employee);
        token.setTokenValue(tokenValue);
        token.setTokenType(tokenType);
        token.setRevoked(revoked);
        token.setExpired(expired);
        token.setIssuedAt(LocalDateTime.now());
        tokenRepository.save(token);
    }
}
