package com.example.accountbook.vo;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;

public class PageVO<T> {

    private List<T> records;
    private long total;
    private long size;
    private long current;
    private long pages;

    public PageVO() {
    }

    public PageVO(List<T> records, long total, long size, long current, long pages) {
        this.records = records;
        this.total = total;
        this.size = size;
        this.current = current;
        this.pages = pages;
    }

    public static <T> PageVO<T> from(Page<?> page, List<T> records) {
        return new PageVO<>(records, page.getTotal(), page.getSize(), page.getCurrent(), page.getPages());
    }

    public List<T> getRecords() {
        return records;
    }

    public void setRecords(List<T> records) {
        this.records = records;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public long getCurrent() {
        return current;
    }

    public void setCurrent(long current) {
        this.current = current;
    }

    public long getPages() {
        return pages;
    }

    public void setPages(long pages) {
        this.pages = pages;
    }
}
