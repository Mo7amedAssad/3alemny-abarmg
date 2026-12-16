package com.alemni.api.repository;
import com.alemni.api.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {
 boolean existsByLearnerIdAndCourseId(UUID learnerId, UUID courseId);
 long countByCourseId(UUID courseId);
 List<Enrollment> findByLearnerIdOrderByEnrolledAtDesc(UUID learnerId);
}
