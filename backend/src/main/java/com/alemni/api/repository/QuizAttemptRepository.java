package com.alemni.api.repository;
import com.alemni.api.model.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, UUID> {
 List<QuizAttempt> findTop20ByLearnerIdOrderByAttemptedAtDesc(UUID learnerId);
}
