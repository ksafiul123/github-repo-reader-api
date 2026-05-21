package com.safi.githubreporeader.dto;

import lombok.Builder;

@Builder
public record SubTopicIndexResponse(
        String subTopicName,
        String subTopicSlug,
        Integer order
) {}
