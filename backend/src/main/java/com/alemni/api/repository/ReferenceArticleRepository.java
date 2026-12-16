package com.alemni.api.repository;
import com.alemni.api.model.ReferenceArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
public interface ReferenceArticleRepository extends JpaRepository<ReferenceArticle, UUID> {
 Optional<ReferenceArticle> findBySlug(String slug);
}
