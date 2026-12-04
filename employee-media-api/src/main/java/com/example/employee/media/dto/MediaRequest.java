package com.example.employee.media.dto;

import jakarta.validation.constraints.*;

/** Data the client sends. id and timestamps are set by the server. */
public record MediaRequest(
        @NotBlank(message = "fileName is required")
        @Size(max = 255, message = "fileName must be at most 255 characters")
        String fileName,

        @NotBlank(message = "contentType is required")
        @Size(max = 100, message = "contentType must be at most 100 characters")
        @Pattern(regexp = "^[\\w.+-]+/[\\w.+-]+$", message = "contentType must look like image/png")
        String contentType,

        @NotNull(message = "size is required")
        @PositiveOrZero(message = "size cannot be negative")
        Long size,

        @NotBlank(message = "url is required")
        @Size(max = 500, message = "url must be at most 500 characters")
        String url
) {}
