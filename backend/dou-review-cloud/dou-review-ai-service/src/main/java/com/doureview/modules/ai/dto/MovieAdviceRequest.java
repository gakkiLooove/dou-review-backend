package com.doureview.modules.ai.dto;

import jakarta.validation.constraints.Size;

import java.util.List;

public class MovieAdviceRequest {

    @Size(max = 80)
    private String mood;

    @Size(max = 8)
    private List<String> genres;

    @Size(max = 120)
    private String keywords;

    @Size(max = 80)
    private String durationPreference;

    @Size(max = 80)
    private String audience;

    public String getMood() {
        return mood;
    }

    public void setMood(String mood) {
        this.mood = mood;
    }

    public List<String> getGenres() {
        return genres;
    }

    public void setGenres(List<String> genres) {
        this.genres = genres;
    }

    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public String getDurationPreference() {
        return durationPreference;
    }

    public void setDurationPreference(String durationPreference) {
        this.durationPreference = durationPreference;
    }

    public String getAudience() {
        return audience;
    }

    public void setAudience(String audience) {
        this.audience = audience;
    }
}
