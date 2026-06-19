package com.doureview.modules.content.tmdb;

import com.doureview.common.constants.ErrorCode;
import com.doureview.common.exception.BizException;
import com.doureview.config.TmdbProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class TmdbClient {

    private final TmdbProperties properties;

    public TmdbClient(TmdbProperties properties) {
        this.properties = properties;
    }

    public TmdbTopRatedResponse fetchTopRated(int page, String language) {
        return restClient().get()
                .uri(builder -> builder.path("/movie/top_rated")
                        .queryParam("language", language)
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .body(TmdbTopRatedResponse.class);
    }

    public TmdbMovieDetail fetchMovieDetail(long tmdbMovieId, String language) {
        return restClient().get()
                .uri(builder -> builder.path("/movie/{movieId}")
                        .queryParam("language", language)
                        .queryParam("append_to_response", "credits")
                        .build(tmdbMovieId))
                .retrieve()
                .body(TmdbMovieDetail.class);
    }

    private RestClient restClient() {
        if (!properties.enabled()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "TMDb read access token is not configured");
        }
        try {
            return RestClient.builder()
                    .baseUrl(properties.getApiBaseUrl())
                    .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getReadAccessToken())
                    .defaultHeader(HttpHeaders.ACCEPT, "application/json")
                    .build();
        } catch (RestClientException ex) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "TMDb client initialization failed");
        }
    }
}
