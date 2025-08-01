package com.enigma.camp.teammate_scoring.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PagingResponse<T> {

    private List<T> data;

    private Paging paging;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Paging{
        private int currentPage;
        private int totalPages;
        private int size;
    }

    public PagingResponse(List<T> data, int currentPage, int totalPage, int size) {
        this.data = data;
        this.paging = new Paging(currentPage, totalPage, size);
    }
}
