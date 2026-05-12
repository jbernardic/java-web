package hr.algebra.jbernardic.javaweb.repository;

import hr.algebra.jbernardic.javaweb.model.LoginHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoginHistoryRepository extends JpaRepository<LoginHistory, Long> {
    List<LoginHistory> findAllByOrderByLoggedInAtDesc();
}
