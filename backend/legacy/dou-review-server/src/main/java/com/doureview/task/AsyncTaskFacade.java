package com.doureview.task;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AsyncTaskFacade {

    @Scheduled(cron = "0 */10 * * * ?")
    public void refreshRecommendCandidates() {
        // Reserved for recommendation candidate refresh and index sync orchestration.
    }
}
