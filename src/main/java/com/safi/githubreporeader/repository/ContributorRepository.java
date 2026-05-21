package com.safi.githubreporeader.repository;

import com.safi.githubreporeader.entity.Contributor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ContributorRepository extends JpaRepository<Contributor, Long> {
    Optional<Contributor> findByUsername(String username);
}
