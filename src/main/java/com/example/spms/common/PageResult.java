package com.example.spms.common;

import java.util.List;
import java.util.Map;

public class PageResult {
    private long total;
    private int current;
    private int size;
    private List<Map<String, Object>> records;

    public PageResult(long total, int current, int size, List<Map<String, Object>> records) {
        this.total = total;
        this.current = current;
        this.size = size;
        this.records = records;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public int getCurrent() {
        return current;
    }

    public void setCurrent(int current) {
        this.current = current;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public List<Map<String, Object>> getRecords() {
        return records;
    }

    public void setRecords(List<Map<String, Object>> records) {
        this.records = records;
    }
}
