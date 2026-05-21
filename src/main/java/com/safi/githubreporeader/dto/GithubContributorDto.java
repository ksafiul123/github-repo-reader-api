package com.safi.githubreporeader.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GithubContributorDto(
        String login,
        Integer contributions,
        @JsonProperty("avatar_url") String avatarUrl,
        @JsonProperty("html_url") String htmlUrl
) {}
