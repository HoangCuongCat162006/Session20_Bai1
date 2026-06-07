package ra.edu.Bai1.auth.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ra.edu.Bai1.auth.dto.AuthRequest;
import ra.edu.Bai1.auth.dto.AuthResponse;
import ra.edu.Bai1.auth.dto.RefreshRequest;
import ra.edu.Bai1.auth.service.AuthService;
import ra.edu.Bai1.common.dto.MessageResponse;
import ra.edu.Bai1.employee.entity.Employee;
import ra.edu.Bai1.employee.repository.EmployeeRepository;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final EmployeeRepository employeeRepository;

    public AuthController(AuthService authService, EmployeeRepository employeeRepository) {
        this.authService = authService;
        this.employeeRepository = employeeRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(authService.refresh(request.getRefreshToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(Authentication authentication) {
        Employee employee = employeeRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        authService.logout(employee);
        return ResponseEntity.ok(new MessageResponse("Logout success"));
    }
}
