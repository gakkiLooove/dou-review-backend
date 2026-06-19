package com.doureview.modules.interaction.dto;

import jakarta.validation.constraints.NotNull;

public class FollowDTO {

    @NotNull
    private Long followingId;

    public Long getFollowingId() {
        return followingId;
    }

    public void setFollowingId(Long followingId) {
        this.followingId = followingId;
    }
}
