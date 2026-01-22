package com.tool.oauth2keycloakauthentication.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for bulk operations (import, enroll, create, update)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkOperationResponse {

    private Integer totalRows;
    private Integer successCount;
    private Integer failureCount;
    private List<BulkError> errors;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BulkError {
        private Integer row;
        private String identifier; // student code, grade id, etc.
        private String reason;
    }

    /**
     * Create success response with no errors
     */
    // public static BulkOperationResponse success(int successCount) {
    // return BulkOperationResponse.builder()
    // .totalRows(successCount)
    // .successCount(successCount)
    // .failureCount(0)
    // .errors(List.of())
    // .build();
    // }
}
