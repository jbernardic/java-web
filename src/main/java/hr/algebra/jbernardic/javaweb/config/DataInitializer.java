package hr.algebra.jbernardic.javaweb.config;

import hr.algebra.jbernardic.javaweb.model.Category;
import hr.algebra.jbernardic.javaweb.model.Product;
import hr.algebra.jbernardic.javaweb.model.User;
import hr.algebra.jbernardic.javaweb.model.enums.Role;
import hr.algebra.jbernardic.javaweb.repository.CategoryRepository;
import hr.algebra.jbernardic.javaweb.repository.ProductRepository;
import hr.algebra.jbernardic.javaweb.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedUsers();
        seedCatalog();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;
        createUser("admin", "admin123", Role.ADMIN);
        createUser("user", "user123", Role.USER);
    }

    private void createUser(String username, String password, Role role) {
        var user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        userRepository.save(user);
    }

    private void seedCatalog() {
        if (categoryRepository.count() > 0) return;

        var apple = save("Apple");
        var samsung = save("Samsung");
        var xiaomi = save("Xiaomi");

        product("iPhone 15 Slim Case", "Apple", "Ultra-thin matte case for iPhone 15", "12.99", apple);
        product("iPhone 15 Rugged Armor", "Apple", "Military-grade drop protection for iPhone 15", "24.99", apple);
        product("iPhone 15 Wallet Case", "Apple", "Leather flip case with 3 card slots for iPhone 15", "19.99", apple);

        product("Samsung S24 Slim Case", "Samsung", "Lightweight frosted case for Galaxy S24", "11.99", samsung);
        product("Samsung S24 Rugged Shield", "Samsung", "Shockproof heavy-duty case for Galaxy S24", "22.99", samsung);
        product("Samsung S24 Wallet Case", "Samsung", "Leather flip case with card slots for Galaxy S24", "18.99", samsung);

        product("Xiaomi 14 Slim Case", "Xiaomi", "Ultra-thin matte case for Xiaomi 14", "9.99", xiaomi);
        product("Xiaomi 14 Rugged Case", "Xiaomi", "Drop-proof heavy-duty case for Xiaomi 14", "19.99", xiaomi);
        product("Xiaomi 14 Wallet Case", "Xiaomi", "Leather flip case with card slots for Xiaomi 14", "16.99", xiaomi);
    }

    private Category save(String name) {
        var c = new Category();
        c.setName(name);
        return categoryRepository.save(c);
    }

    private void product(String name, String brand, String desc, String price, Category cat) {
        var p = new Product();
        p.setName(name);
        p.setBrand(brand);
        p.setDescription(desc);
        p.setPrice(new BigDecimal(price));
        p.setCategory(cat);
        productRepository.save(p);
    }
}
