package com.eclespinosa.parkinglotmanagement.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.util.List;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder(value = { "content", "otherDetails", "page", "size", "totalElement", "totalPage" })
public class PageDto<T> {
    private List<T> content;
    private Object otherDetails;
    private Integer page;
    private Integer size;
    private Long totalElements;
    private Integer totalPages;
}
