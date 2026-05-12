package hr.algebra.jbernardic.javaweb.repository;

import hr.algebra.jbernardic.javaweb.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByName(String name);
}
