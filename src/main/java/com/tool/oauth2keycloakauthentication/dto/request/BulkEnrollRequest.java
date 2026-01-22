package com.tool.oauth2keycloakauthentication.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Request DTO for bulk enrolling students to a class
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkEnrollRequest {

    @NotEmpty(message = "Student IDs list cannot be empty")
    private List<@NotNull(message = "Student ID cannot be null") UUID> studentIds;
}
