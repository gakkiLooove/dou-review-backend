package com.doureview.modules.content.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TmdbCastMember(
        Long id,
        String name,
        @JsonProperty("original_name")
        String originalName,
        @JsonProperty("known_for_department")
        String knownForDepartment,
        Integer order
) {
}
