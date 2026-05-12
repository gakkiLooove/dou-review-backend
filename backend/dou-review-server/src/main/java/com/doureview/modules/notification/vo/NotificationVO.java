package com.doureview.modules.notification.vo;

public class NotificationVO {

    private Long id;
    private String type;
    private String content;

    public NotificationVO(Long id, String type, String content) {
        this.id = id;
        this.type = type;
        this.content = content;
    }

    public Long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getContent() {
        return content;
    }
}
