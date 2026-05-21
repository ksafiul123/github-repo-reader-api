package com.safi.githubreporeader.service;

import com.safi.githubreporeader.util.SlugUtil;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class MarkdownParser {
    private static final Pattern TOPIC_ORDER_PATTERN = Pattern.compile(
            "(?i)###\\s*Topic Orders\\s*(?:\\r?\\n)+\\s*([^\\r\\n]+)"
    );
    private static final Pattern HEADING_PATTERN = Pattern.compile("(?m)^(#{2,4})\\s+(.+?)\\s*$");

    public List<String> extractTopicOrders(String rootReadme) {
        Matcher matcher = TOPIC_ORDER_PATTERN.matcher(rootReadme == null ? "" : rootReadme);
        if (!matcher.find()) return List.of();
        return Arrays.stream(matcher.group(1).split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
    }

    public List<ParsedSubTopic> extractSubTopics(String markdown) {
        if (markdown == null || markdown.isBlank()) return List.of();
        List<Heading> headings = new ArrayList<>();
        Matcher matcher = HEADING_PATTERN.matcher(markdown);
        while (matcher.find()) {
            String title = matcher.group(2).replaceAll("#+$", "").trim();
            if (title.equalsIgnoreCase("README.md")) continue;
            headings.add(new Heading(title, matcher.start(), matcher.end()));
        }
        if (headings.isEmpty()) {
            String firstLine = markdown.lines().findFirst().orElse("Content").replace("#", "").trim();
            return List.of(new ParsedSubTopic(firstLine.isBlank() ? "Content" : firstLine, SlugUtil.slugify(firstLine), markdown.trim(), 1));
        }
        List<ParsedSubTopic> result = new ArrayList<>();
        for (int i = 0; i < headings.size(); i++) {
            Heading current = headings.get(i);
            int contentEnd = i + 1 < headings.size() ? headings.get(i + 1).start : markdown.length();
            String section = markdown.substring(current.start, contentEnd).trim();
            result.add(new ParsedSubTopic(current.title, SlugUtil.slugify(current.title), section, i + 1));
        }
        return result;
    }

    private record Heading(String title, int start, int end) {}
    public record ParsedSubTopic(String name, String slug, String content, int order) {}
}
