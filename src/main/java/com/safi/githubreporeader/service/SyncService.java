package com.safi.githubreporeader.service;

import com.safi.githubreporeader.dto.GithubContentDto;
import com.safi.githubreporeader.entity.Contributor;
import com.safi.githubreporeader.entity.SubTopic;
import com.safi.githubreporeader.entity.Topic;
import com.safi.githubreporeader.repository.ContributorRepository;
import com.safi.githubreporeader.repository.TopicRepository;
import com.safi.githubreporeader.util.SlugUtil;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SyncService {
    private final GithubClient githubClient;
    private final MarkdownParser markdownParser;
    private final ContributorRepository contributorRepository;
    private final TopicRepository topicRepository;

    @PostConstruct
    public void syncAtStartup() {
        syncAllSafely();
    }

    @Scheduled(cron = "${app.sync.cron}")
    public void scheduledSync() {
        syncAllSafely();
    }

    public void syncAllSafely() {
        try {
            syncAll();
        } catch (Exception ex) {
            log.error("Repository sync failed: {}", ex.getMessage(), ex);
        }
    }

    @Transactional
    public void syncAll() {
        syncContributors();
        syncTopicsAndBlogs();
        log.info("Repository sync completed");
    }

    private void syncContributors() {
        var contributors = Optional.ofNullable(githubClient.getContributors()).orElse(List.of());
        contributorRepository.deleteAll();
        contributorRepository.saveAll(contributors.stream()
                .map(c -> Contributor.builder()
                        .username(c.login())
                        .contributions(c.contributions())
                        .avatarUrl(c.avatarUrl())
                        .profileUrl(c.htmlUrl())
                        .build())
                .toList());
    }

    private void syncTopicsAndBlogs() {
        String rootReadme = githubClient.getRawFile("README.md");
        List<String> orderedSlugs = markdownParser.extractTopicOrders(rootReadme);
        Map<String, Integer> orderMap = new HashMap<>();
        for (int i = 0; i < orderedSlugs.size(); i++) orderMap.put(orderedSlugs.get(i), i + 1);

        List<GithubContentDto> rootContents = Optional.ofNullable(githubClient.getRootContents()).orElse(List.of());
        Map<String, GithubContentDto> directories = rootContents.stream()
                .filter(item -> "dir".equalsIgnoreCase(item.type()))
                .collect(Collectors.toMap(GithubContentDto::name, Function.identity(), (a, b) -> a));

        topicRepository.deleteAll();
        List<Topic> topics = new ArrayList<>();
        int fallbackOrder = orderedSlugs.size() + 1;
        for (String dirName : directories.keySet()) {
            int topicOrder = orderMap.getOrDefault(dirName, fallbackOrder++);
            String topicMarkdown = githubClient.getRawFile(dirName + "/README.md");
            Topic topic = Topic.builder()
                    .slug(dirName)
                    .name(SlugUtil.titleFromSlug(dirName))
                    .topicOrder(topicOrder)
                    .subTopics(new ArrayList<>())
                    .build();
            for (MarkdownParser.ParsedSubTopic parsed : markdownParser.extractSubTopics(topicMarkdown)) {
                topic.getSubTopics().add(SubTopic.builder()
                        .name(parsed.name())
                        .slug(parsed.slug())
                        .subTopicOrder(parsed.order())
                        .content(parsed.content())
                        .topic(topic)
                        .build());
            }
            topics.add(topic);
        }
        topics.sort(Comparator.comparing(Topic::getTopicOrder));
        topicRepository.saveAll(topics);
    }
}
