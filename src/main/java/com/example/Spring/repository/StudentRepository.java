package com.example.Spring.repository;

import com.example.Spring.model.Student;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for {@link Student} records in MySQL.
 */
public interface StudentRepository extends JpaRepository<Student, Long> {

	Optional<Student> findByEmailIgnoreCase(String email);

	List<Student> findAllByOrderByCreatedAtDesc();
}
