package com.safi.githubreporeader.service;

import com.safi.githubreporeader.dto.*;
import com.safi.githubreporeader.exception.ResourceNotFoundException;
import com.safi.githubreporeader.repository.ContributorRepository;
import com.safi.githubreporeader.repository.SubTopicRepository;
import com.safi.githubreporeader.repository.TopicRepository;
import com.safi.githubreporeader.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RepoReadService {
    private final ContributorRepository contributorRepository;
    private final TopicRepository topicRepository;
    private final SubTopicRepository subTopicRepository;

    @Transactional(readOnly = true)
    public List<ContributorResponse> getContributors() {
        return contributorRepository.findAll().stream()
                .map(c -> ContributorResponse.builder()
                        .username(c.getUsername())
                        .contributions(c.getContributions())
                        .avatarUrl(c.getAvatarUrl())
                        .profileUrl(c.getProfileUrl())
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TopicIndexResponse> getIndices() {
        return topicRepository.findAllByOrderByTopicOrderAsc().stream()
                .map(t -> TopicIndexResponse.builder()
                        .topicName(t.getName())
                        .topicSlug(t.getSlug())
                        .order(t.getTopicOrder())
                        .subTopics(t.getSubTopics().stream()
                                .map(st -> SubTopicIndexResponse.builder()
                                        .subTopicName(st.getName())
                                        .subTopicSlug(st.getSlug())
                                        .order(st.getSubTopicOrder())
                                        .build())
                                .toList())
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public BlogResponse getBlog(String topicName, String subTopicName) {
        String topicSlug = SlugUtil.slugify(topicName);
        String subTopicSlug = SlugUtil.slugify(subTopicName);
        var subTopic = subTopicRepository.findByTopicSlugAndSlug(topicSlug, subTopicSlug)
                .orElseThrow(() -> new ResourceNotFoundException("Blog not found for topic='%s' and subTopic='%s'".formatted(topicName, subTopicName)));
        return BlogResponse.builder()
                .topicName(subTopic.getTopic().getName())
                .topicSlug(subTopic.getTopic().getSlug())
                .subTopicName(subTopic.getName())
                .subTopicSlug(subTopic.getSlug())
                .content(subTopic.getContent())
                .build();
    }
}
