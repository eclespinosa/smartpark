package com.eclespinosa.parkinglotmanagement.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.util.List;

@Data
@Builder
@JsonPropertyOrder(value = { "content", "page", "size", "totalElement", "totalPage" })
public class PageDto<T> {
    private List<T> content;
    private Integer page;
    private Integer size;
    private Long totalElements;
    private Integer totalPages;

}
