package com.safi.githubreporeader.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "app.github")
public class GithubProperties {
    private String owner;
    private String repo;
    private String branch;
    private String token;
}
