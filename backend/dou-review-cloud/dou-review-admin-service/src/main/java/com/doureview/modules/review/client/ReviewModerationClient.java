package com.doureview.modules.review.client;

import com.doureview.modules.moderation.dto.ModerateReviewDTO;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "dou-review-review-service")
public interface ReviewModerationClient {

    @PutMapping("/api/v1/admin/reviews/{reviewId}/moderate")
    void moderate(@PathVariable("reviewId") Long reviewId, @Valid @RequestBody ModerateReviewDTO dto);
}
