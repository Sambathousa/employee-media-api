package com.example.employee.media.service;

import com.example.employee.media.dto.*;
import com.example.employee.media.entity.Media;
import com.example.employee.media.exception.NotFoundException;
import com.example.employee.media.repository.MediaRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class MediaServiceImpl implements MediaService {

    private static final String FILE_URL = "/api/v1/media/files/";

    private final MediaRepository repository;
    private final FileStorage storage;

    public MediaServiceImpl(MediaRepository repository, FileStorage storage) {
        this.repository = repository;
        this.storage = storage;
    }

    @Override
    public MediaResponse create(MediaRequest request) {
        Media media = new Media();
        apply(media, request);
        return MediaResponse.from(repository.save(media));
    }

    @Override
    public MediaResponse upload(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        String original = file.getOriginalFilename();
        String fileName = StringUtils.hasText(original) ? StringUtils.getFilename(original.replace('\\', '/')) : "file";
        if (fileName.length() > 255) {
            throw new IllegalArgumentException("File name is too long");
        }
        String type = file.getContentType();
        if (type == null || type.length() > 100) {
            type = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        String storedName = storage.save(file);
        try {
            Media media = new Media();
            media.setFileName(fileName);
            media.setContentType(type);
            media.setSize(file.getSize());
            media.setStoredName(storedName);
            media.setUrl(FILE_URL + storedName);
            return MediaResponse.from(repository.save(media));
        } catch (RuntimeException e) {
            storage.delete(storedName); // do not leave an orphan file
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MediaResponse> findAll(String fileName, String contentType, Pageable pageable) {
        Specification<Media> filter = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(fileName)) {
                predicates.add(cb.like(cb.lower(root.get("fileName")),
                        "%" + fileName.toLowerCase(Locale.ROOT) + "%"));
            }
            if (StringUtils.hasText(contentType)) {
                predicates.add(cb.equal(root.get("contentType"), contentType));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return PageResponse.from(repository.findAll(filter, pageable).map(MediaResponse::from));
    }

    @Override
    @Transactional(readOnly = true)
    public MediaResponse findById(Long id) {
        return MediaResponse.from(get(id));
    }

    @Override
    @Transactional
    public MediaResponse update(Long id, MediaRequest request) {
        Media media = get(id);
        if (media.getStoredName() == null) {
            apply(media, request);
        } else {
            // For uploaded files, type, size and url describe the real file, so only rename.
            media.setFileName(request.fileName());
        }
        return MediaResponse.from(repository.saveAndFlush(media));
    }

    @Override
    public void delete(Long id) {
        Media media = get(id);
        repository.delete(media);
        if (media.getStoredName() != null) {
            storage.delete(media.getStoredName());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Download download(String storedName) {
        Media media = repository.findByStoredName(storedName)
                .orElseThrow(() -> new NotFoundException("File not found"));
        return new Download(storage.load(media.getStoredName()), media.getFileName());
    }

    private Media get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Media not found with id " + id));
    }

    private void apply(Media media, MediaRequest request) {
        media.setFileName(request.fileName());
        media.setContentType(request.contentType());
        media.setSize(request.size());
        media.setUrl(request.url());
    }
}
