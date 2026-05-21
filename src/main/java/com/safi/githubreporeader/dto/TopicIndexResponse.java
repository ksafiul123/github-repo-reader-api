package com.safi.githubreporeader.dto;

import lombok.Builder;
import java.util.List;

@Builder
public record TopicIndexResponse(
        String topicName,
        String topicSlug,
        Integer order,
        List<SubTopicIndexResponse> subTopics
) {}
