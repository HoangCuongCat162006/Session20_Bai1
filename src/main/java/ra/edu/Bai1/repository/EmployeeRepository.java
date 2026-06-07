package ra.edu.Bai1.employee.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ra.edu.Bai1.employee.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByUsername(String username);
    boolean existsByUsername(String username);
}
