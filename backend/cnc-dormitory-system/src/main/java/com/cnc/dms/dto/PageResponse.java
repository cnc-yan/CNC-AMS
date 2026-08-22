package com.cnc.dms.dto;

import java.util.List;

/**
 * ページング応答
 */
public class PageResponse<T> {

    private int pageNum;
    private int pageSize;
    private long total;
    private int totalPage;
    private List<T> list;

    public PageResponse() {}

    public static <T> Builder<T> builder() { return new Builder<>(); }

    public int getPageNum() { return pageNum; }
    public void setPageNum(int pageNum) { this.pageNum = pageNum; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public int getTotalPage() { return totalPage; }
    public void setTotalPage(int totalPage) { this.totalPage = totalPage; }
    public List<T> getList() { return list; }
    public void setList(List<T> list) { this.list = list; }

    public static class Builder<T> {
        private int pageNum;
        private int pageSize;
        private long total;
        private int totalPage;
        private List<T> list;

        public Builder<T> pageNum(int pageNum) { this.pageNum = pageNum; return this; }
        public Builder<T> pageSize(int pageSize) { this.pageSize = pageSize; return this; }
        public Builder<T> total(long total) { this.total = total; return this; }
        public Builder<T> totalPage(int totalPage) { this.totalPage = totalPage; return this; }
        public Builder<T> list(List<T> list) { this.list = list; return this; }

        public PageResponse<T> build() {
            PageResponse<T> r = new PageResponse<>();
            r.pageNum = this.pageNum;
            r.pageSize = this.pageSize;
            r.total = this.total;
            r.totalPage = this.totalPage;
            r.list = this.list;
            return r;
        }
    }
}
