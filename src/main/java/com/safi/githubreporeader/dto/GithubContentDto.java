package com.safi.githubreporeader.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GithubContentDto(
        String name,
        String path,
        String type,
        @JsonProperty("download_url") String downloadUrl
) {}
