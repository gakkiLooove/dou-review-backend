package com.doureview.modules.content.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TmdbCrewMember(
        Long id,
        String name,
        @JsonProperty("original_name")
        String originalName,
        String job,
        String department
) {
}
