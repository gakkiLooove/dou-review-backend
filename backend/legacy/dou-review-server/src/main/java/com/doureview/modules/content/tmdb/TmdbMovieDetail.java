package com.doureview.modules.content.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record TmdbMovieDetail(
        Long id,
        String title,
        @JsonProperty("original_title")
        String originalTitle,
        @JsonProperty("original_language")
        String originalLanguage,
        String overview,
        @JsonProperty("release_date")
        String releaseDate,
        Integer runtime,
        @JsonProperty("poster_path")
        String posterPath,
        @JsonProperty("backdrop_path")
        String backdropPath,
        @JsonProperty("vote_average")
        Double voteAverage,
        @JsonProperty("vote_count")
        Long voteCount,
        Double popularity,
        List<TmdbGenre> genres,
        TmdbCredits credits
) {
}
