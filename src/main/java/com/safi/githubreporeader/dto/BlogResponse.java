package com.safi.githubreporeader.dto;

import lombok.Builder;

@Builder
public record BlogResponse(
        String topicName,
        String topicSlug,
        String subTopicName,
        String subTopicSlug,
        String content
) {}
