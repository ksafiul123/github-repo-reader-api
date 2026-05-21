package com.safi.githubreporeader.repository;

import com.safi.githubreporeader.entity.SubTopic;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SubTopicRepository extends JpaRepository<SubTopic, Long> {
    Optional<SubTopic> findByTopicSlugAndSlug(String topicSlug, String slug);
}
