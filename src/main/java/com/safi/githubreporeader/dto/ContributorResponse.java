package com.safi.githubreporeader.dto;

import lombok.Builder;

@Builder
public record ContributorResponse(
        String username,
        Integer contributions,
        String avatarUrl,
        String profileUrl
) {}
