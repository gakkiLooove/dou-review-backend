package com.doureview.events;

public final class DomainEventTypes {

    private DomainEventTypes() {
    }

    public static final String MOVIE_CHANGED = "MovieChangedEvent";
    public static final String REVIEW_CREATED = "ReviewCreatedEvent";
    public static final String REVIEW_MODERATED = "ReviewModeratedEvent";
    public static final String INTERACTION_CHANGED = "InteractionChangedEvent";
    public static final String COMMENT_CREATED = "CommentCreatedEvent";
    public static final String REPORT_DECIDED = "ReportDecidedEvent";
}
