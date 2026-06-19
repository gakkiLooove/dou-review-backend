package com.doureview.modules.search.vo;

public class SearchResultVO {

    private String type;
    private Long refId;
    private String title;
    private String posterUrl;

    public SearchResultVO() {
    }

    public SearchResultVO(String type, Long refId, String title) {
        this.type = type;
        this.refId = refId;
        this.title = title;
    }

    public SearchResultVO(String type, Long refId, String title, String posterUrl) {
        this.type = type;
        this.refId = refId;
        this.title = title;
        this.posterUrl = posterUrl;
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

    public String getPosterUrl() {
        return posterUrl;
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

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }
}
