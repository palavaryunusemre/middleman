package com.middleman.dto;

public final class PageInfoDto {

    private PageInfoDto() {}

    public record PageInfoResponse(
            int currentPage,
            int totalPage,
            long totalElements,
            boolean hasNext
    ) {}
}
