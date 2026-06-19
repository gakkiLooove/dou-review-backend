package com.doureview.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@ConfigurationProperties(prefix = "tmdb")
public class TmdbProperties {

    private String readAccessToken;
    private String apiBaseUrl = "https://api.themoviedb.org/3";
    private String imageBaseUrl = "https://image.tmdb.org/t/p";
    private String posterSize = "w500";
    private String backdropSize = "w780";

    public boolean enabled() {
        return StringUtils.hasText(readAccessToken);
    }

    public String posterUrl(String path) {
        return imageUrl(path, posterSize);
    }

    public String backdropUrl(String path) {
        return imageUrl(path, backdropSize);
    }

    public String imageUrl(String path, String size) {
        if (!StringUtils.hasText(path)) {
            return null;
        }
        String trimmed = path.trim();
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }
        String normalizedBase = imageBaseUrl.endsWith("/") ? imageBaseUrl.substring(0, imageBaseUrl.length() - 1) : imageBaseUrl;
        String normalizedSize = StringUtils.hasText(size) ? size.trim() : "original";
        String normalizedPath = trimmed.startsWith("/") ? trimmed : "/" + trimmed;
        return normalizedBase + "/" + normalizedSize + normalizedPath;
    }

    public String getReadAccessToken() {
        return readAccessToken;
    }

    public void setReadAccessToken(String readAccessToken) {
        this.readAccessToken = readAccessToken;
    }

    public String getApiBaseUrl() {
        return apiBaseUrl;
    }

    public void setApiBaseUrl(String apiBaseUrl) {
        this.apiBaseUrl = apiBaseUrl;
    }

    public String getImageBaseUrl() {
        return imageBaseUrl;
    }

    public void setImageBaseUrl(String imageBaseUrl) {
        this.imageBaseUrl = imageBaseUrl;
    }

    public String getPosterSize() {
        return posterSize;
    }

    public void setPosterSize(String posterSize) {
        this.posterSize = posterSize;
    }

    public String getBackdropSize() {
        return backdropSize;
    }

    public void setBackdropSize(String backdropSize) {
        this.backdropSize = backdropSize;
    }
}
