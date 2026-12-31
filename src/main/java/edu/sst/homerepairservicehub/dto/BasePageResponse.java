package edu.sst.homerepairservicehub.dto;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

public abstract class BasePageResponse<T> {

    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;

    protected BasePageResponse() {
    }

    protected BasePageResponse(
            List<T> content,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean first,
            boolean last) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.first = first;
        this.last = last;
    }

    protected static <E, D, P extends BasePageResponse<D>> P mapPage(
            Page<E> pageResult,
            Function<E, D> mapper,
            PageFactory<D, P> factory) {
        List<D> items = pageResult.getContent().stream().map(mapper).toList();
        boolean noMatches = pageResult.getTotalElements() == 0;
        boolean first = noMatches || pageResult.isFirst();
        boolean last = noMatches || pageResult.isLast();
        return factory.create(
                items,
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                first,
                last
        );
    }

    @FunctionalInterface
    protected interface PageFactory<D, P> {
        P create(List<D> content, int page, int size, long totalElements, int totalPages, boolean first, boolean last);
    }

    public List<T> getContent() {
        return content;
    }

    public void setContent(List<T> content) {
        this.content = content;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public boolean isFirst() {
        return first;
    }

    public void setFirst(boolean first) {
        this.first = first;
    }

    public boolean isLast() {
        return last;
    }

    public void setLast(boolean last) {
        this.last = last;
    }
}
