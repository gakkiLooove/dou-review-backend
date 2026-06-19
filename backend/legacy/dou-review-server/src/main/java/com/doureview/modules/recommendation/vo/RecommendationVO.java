package com.doureview.modules.recommendation.vo;

public class RecommendationVO {

    private Long movieId;
    private String reason;

    public RecommendationVO() {
    }

    public RecommendationVO(Long movieId, String reason) {
        this.movieId = movieId;
        this.reason = reason;
    }

    public Long getMovieId() {
        return movieId;
    }

    public String getReason() {
        return reason;
    }

    public void setMovieId(Long movieId) {
        this.movieId = movieId;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
