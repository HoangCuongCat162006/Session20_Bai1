package ra.edu.Bai1.employee.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ra.edu.Bai1.employee.entity.Employee;
import ra.edu.Bai1.employee.entity.Token;
import ra.edu.Bai1.employee.entity.TokenType;

public interface TokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findByTokenValue(String tokenValue);
    List<Token> findByEmployeeAndRevokedFalseAndExpiredFalse(Employee employee);
    List<Token> findByEmployeeAndTokenTypeAndRevokedFalseAndExpiredFalse(Employee employee, TokenType tokenType);
}
