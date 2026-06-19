package com.doureview.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TmdbPropertiesTest {

    @Test
    void posterUrlBuildsTmdbCdnUrlAndKeepsAbsoluteUrls() {
        TmdbProperties properties = new TmdbProperties();

        assertEquals("https://image.tmdb.org/t/p/w500/abc.jpg", properties.posterUrl("/abc.jpg"));
        assertEquals("https://cdn.example.com/poster.jpg", properties.posterUrl("https://cdn.example.com/poster.jpg"));
        assertNull(properties.posterUrl(" "));
    }
}
