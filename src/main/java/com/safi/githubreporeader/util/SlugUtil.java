package com.safi.githubreporeader.util;

public final class SlugUtil {
    private SlugUtil() {}

    public static String slugify(String value) {
        if (value == null) return "";
        return value.trim().toLowerCase()
                .replace("&", "and")
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }

    public static String titleFromSlug(String slug) {
        if (slug == null || slug.isBlank()) return "";
        String[] parts = slug.replace('-', ' ').split("\\s+");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isBlank()) continue;
            builder.append(Character.toUpperCase(part.charAt(0)))
                    .append(part.substring(1))
                    .append(' ');
        }
        return builder.toString().trim();
    }
}
