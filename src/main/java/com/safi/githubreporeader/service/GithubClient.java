package com.safi.githubreporeader.service;

import com.safi.githubreporeader.config.GithubProperties;
import com.safi.githubreporeader.dto.GithubContentDto;
import com.safi.githubreporeader.dto.GithubContributorDto;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GithubClient {
    private final RestClient restClient;
    private final GithubProperties properties;

    public List<GithubContributorDto> getContributors() {
        String url = "https://api.github.com/repos/%s/%s/contributors".formatted(properties.getOwner(), properties.getRepo());
        return restClient.get().uri(url).headers(this::auth).retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public List<GithubContentDto> getRootContents() {
        String url = "https://api.github.com/repos/%s/%s/contents?ref=%s".formatted(
                properties.getOwner(), properties.getRepo(), properties.getBranch());
        return restClient.get().uri(url).headers(this::auth).retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public String getRawFile(String path) {
        String url = "https://raw.githubusercontent.com/%s/%s/%s/%s".formatted(
                properties.getOwner(), properties.getRepo(), properties.getBranch(), path);
        return restClient.get().uri(url).headers(this::auth).retrieve().body(String.class);
    }

    private void auth(HttpHeaders headers) {
        if (properties.getToken() != null && !properties.getToken().isBlank()) {
            headers.setBearerAuth(properties.getToken());
        }
    }
}
