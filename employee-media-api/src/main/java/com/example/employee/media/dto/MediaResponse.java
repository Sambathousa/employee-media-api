package com.example.employee.media.dto;

import com.example.employee.media.entity.Media;
import java.time.LocalDateTime;

public record MediaResponse(
        Long id,
        String fileName,
        String contentType,
        Long size,
        String url,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static MediaResponse from(Media m) {
        return new MediaResponse(m.getId(), m.getFileName(), m.getContentType(), m.getSize(),
                m.getUrl(), m.getCreatedAt(), m.getUpdatedAt());
    }
}
