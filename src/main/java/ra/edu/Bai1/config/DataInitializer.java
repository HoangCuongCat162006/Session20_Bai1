package ra.edu.Bai1.config;

import java.util.HashSet;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ra.edu.Bai1.employee.entity.Employee;
import ra.edu.Bai1.employee.entity.Role;
import ra.edu.Bai1.employee.repository.EmployeeRepository;
import ra.edu.Bai1.employee.repository.RoleRepository;

@Component
public class DataInitializer implements CommandLineRunner {
    private final RoleRepository roleRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository, EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Role admin = roleRepository.findByName("ADMIN").orElseGet(() -> {
            Role role = new Role();
            role.setName("ADMIN");
            return roleRepository.save(role);
        });

        if (!employeeRepository.existsByUsername("admin")) {
            Employee employee = new Employee();
            employee.setUsername("admin");
            employee.setPassword(passwordEncoder.encode("admin123"));
            employee.setActive(true);
            employee.setRoles(new HashSet<>(java.util.List.of(admin)));
            employeeRepository.save(employee);
        }
    }
}
