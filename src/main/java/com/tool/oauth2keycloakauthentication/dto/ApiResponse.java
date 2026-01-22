package com.tool.oauth2keycloakauthentication.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Generic API Response Envelope
 * Wraps all API responses with consistent structure
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiResponse<T> {

        private T data;
        private PageMeta meta;
        private String message;

        /**
         * Success response with data
         */
//        public static <T> ApiResponse<T> success(T data) {
//                return ApiResponse.<T>builder()
//                                .data(data)
//                                .meta(PageMeta.builder()
//                                                .timestamp(LocalDateTime.now())
//                                                .build())
//                                .message("Success")
//                                .build();
//        }
//
//        /**
//         * Success response with data and custom message
//         */
//        public static <T> ApiResponse<T> success(T data, String message) {
//                return ApiResponse.<T>builder()
//                                .data(data)
//                                .meta(PageMeta.builder()
//                                                .timestamp(LocalDateTime.now())
//                                                .build())
//                                .message(message)
//                                .build();
//        }
//
//        /**
//         * Success response with pagination
//         */
//        public static <T> ApiResponse<T> success(T data, PageMeta meta) {
//                return ApiResponse.<T>builder()
//                                .data(data)
//                                .meta(meta)
//                                .message("Success")
//                                .build();
//        }
}
