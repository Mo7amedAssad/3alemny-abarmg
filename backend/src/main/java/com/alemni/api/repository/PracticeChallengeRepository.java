package com.alemni.api.repository;
import com.alemni.api.model.PracticeChallenge;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface PracticeChallengeRepository extends JpaRepository<PracticeChallenge, UUID> {
 List<PracticeChallenge> findByCourseSlugOrderByPosition(String courseSlug);
}
