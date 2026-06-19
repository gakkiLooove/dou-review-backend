package com.doureview.modules.content.tmdb;

import java.util.List;

public record TmdbCredits(
        List<TmdbCastMember> cast,
        List<TmdbCrewMember> crew
) {
}
