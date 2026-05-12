package com.doureview.modules.review.vo;

public class ReviewDetailVO {

    private Long reviewId;
    private Long movieId;
    private Integer rating;
    private String content;

    public ReviewDetailVO(Long reviewId, Long movieId, Integer rating, String content) {
        this.reviewId = reviewId;
        this.movieId = movieId;
        this.rating = rating;
        this.content = content;
    }

    public Long getReviewId() {
        return reviewId;
    }

    public Long getMovieId() {
        return movieId;
    }

    public Integer getRating() {
        return rating;
    }

    public String getContent() {
        return content;
    }
}
