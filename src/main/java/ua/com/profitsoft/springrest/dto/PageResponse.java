package ua.com.profitsoft.springrest.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class PageResponse<T> {
    private List<T> list;
    private long totalPages;
    private long totalElements;
}