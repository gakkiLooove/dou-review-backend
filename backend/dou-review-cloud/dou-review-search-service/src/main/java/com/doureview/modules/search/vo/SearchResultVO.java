package com.doureview.modules.search.vo;

public class SearchResultVO {

    private String type;
    private Long refId;
    private String title;

    public SearchResultVO() {
    }

    public SearchResultVO(String type, Long refId, String title) {
        this.type = type;
        this.refId = refId;
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public Long getRefId() {
        return refId;
    }

    public String getTitle() {
        return title;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setRefId(Long refId) {
        this.refId = refId;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
