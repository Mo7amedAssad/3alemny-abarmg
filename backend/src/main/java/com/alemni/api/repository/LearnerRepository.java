package com.alemni.api.repository;
import com.alemni.api.model.Learner;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
public interface LearnerRepository extends JpaRepository<Learner, UUID> {
 Optional<Learner> findByEmailIgnoreCase(String email);
}
