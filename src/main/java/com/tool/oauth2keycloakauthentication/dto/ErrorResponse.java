package com.tool.oauth2keycloakauthentication.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Error Response wrapper
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {

        private ErrorDetail error;
        private PageMeta meta;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        @Builder
        public static class ErrorDetail {
                private String code;
                private String message;
                private List<FieldError> details;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        @Builder
        public static class FieldError {
                private String field;
                private String message;
                private Object rejectedValue;
        }

        /**
         * Create error response
         */
        public static ErrorResponse of(String code, String message) {
                return ErrorResponse.builder()
                                .error(ErrorDetail.builder()
                                                .code(code)
                                                .message(message)
                                                .build())
                                .meta(PageMeta.builder()
                                                .timestamp(LocalDateTime.now())
                                                .build())
                                .build();
        }

        /**
         * Create error response with field details
         */
        public static ErrorResponse of(String code, String message, List<FieldError> details) {
                return ErrorResponse.builder()
                                .error(ErrorDetail.builder()
                                                .code(code)
                                                .message(message)
                                                .details(details)
                                                .build())
                                .meta(PageMeta.builder()
                                                .timestamp(LocalDateTime.now())
                                                .build())
                                .build();
        }
}
