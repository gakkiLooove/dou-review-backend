package com.doureview.common.api;

import java.util.List;

public class PageVO<T> {

    private long total;
    private List<T> records;

    public PageVO(long total, List<T> records) {
        this.total = total;
        this.records = records;
    }

    public long getTotal() {
        return total;
    }

    public List<T> getRecords() {
        return records;
    }
}
