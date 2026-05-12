package com.doureview.modules.content.vo;

public class MovieDetailVO {

    private Long id;
    private String title;
    private String summary;
    private Double score;

    public MovieDetailVO(Long id, String title, String summary, Double score) {
        this.id = id;
        this.title = title;
        this.summary = summary;
        this.score = score;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSummary() {
        return summary;
    }

    public Double getScore() {
        return score;
    }
}
