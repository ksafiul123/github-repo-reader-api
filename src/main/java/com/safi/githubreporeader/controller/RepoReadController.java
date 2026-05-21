package com.safi.githubreporeader.controller;

import com.safi.githubreporeader.dto.BlogResponse;
import com.safi.githubreporeader.dto.ContributorResponse;
import com.safi.githubreporeader.dto.TopicIndexResponse;
import com.safi.githubreporeader.service.RepoReadService;
import com.safi.githubreporeader.service.SyncService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class RepoReadController {
    private final RepoReadService repoReadService;
    private final SyncService syncService;

    @GetMapping("/read_contributions")
    public List<ContributorResponse> readContributions() {
        return repoReadService.getContributors();
    }

    @GetMapping("/read_indices")
    public List<TopicIndexResponse> readIndices() {
        return repoReadService.getIndices();
    }

    @GetMapping("/read_blog")
    public BlogResponse readBlog(@RequestParam @NotBlank String topic_name,
                                 @RequestParam @NotBlank String sub_topic_name) {
        return repoReadService.getBlog(topic_name, sub_topic_name);
    }

    @PostMapping("/sync-now")
    public String syncNow() {
        syncService.syncAllSafely();
        return "Sync requested";
    }
}
