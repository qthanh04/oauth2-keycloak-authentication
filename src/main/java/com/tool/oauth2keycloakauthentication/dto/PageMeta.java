package com.tool.oauth2keycloakauthentication.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Metadata for paginated responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageMeta {

    private LocalDateTime timestamp;
    private Integer page;
    private Integer limit;
    private Long total;
    private Integer totalPages;
    private Boolean cached;
    private LocalDateTime cacheExpiry;

    /**
     * Calculate total pages
     */
    public static PageMeta of(int page, int limit, long total) {
        int totalPages = (int) Math.ceil((double) total / limit);
        return PageMeta.builder()
                .timestamp(LocalDateTime.now())
                .page(page)
                .limit(limit)
                .total(total)
                .totalPages(totalPages)
                .build();
    }

    /**
     * Non-paginated response metadata
     */
//    public static PageMeta simple() {
//        return PageMeta.builder()
//                .timestamp(LocalDateTime.now())
//                .build();
//    }

    /**
     * Create PageMeta from Spring Data Page
     */
    public static <T> PageMeta fromPage(org.springframework.data.domain.Page<T> page) {
        return PageMeta.of(page.getNumber(), page.getSize(), page.getTotalElements());
    }
}
