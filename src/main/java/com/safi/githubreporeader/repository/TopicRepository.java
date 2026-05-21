package com.safi.githubreporeader.repository;

import com.safi.githubreporeader.entity.Topic;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TopicRepository extends JpaRepository<Topic, Long> {
    Optional<Topic> findBySlug(String slug);
    @EntityGraph(attributePaths = "subTopics")
    List<Topic> findAllByOrderByTopicOrderAsc();
}
