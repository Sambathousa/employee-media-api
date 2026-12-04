package com.example.employee.media.service;

import com.example.employee.media.dto.*;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface MediaService {
    MediaResponse create(MediaRequest request);
    MediaResponse upload(MultipartFile file);
    PageResponse<MediaResponse> findAll(String fileName, String contentType, Pageable pageable);
    MediaResponse findById(Long id);
    MediaResponse update(Long id, MediaRequest request);
    void delete(Long id);
    Download download(String storedName);

    record Download(Resource resource, String fileName) {}
}
