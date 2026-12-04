package com.example.employee.media.controller;

import com.example.employee.media.dto.*;
import com.example.employee.media.service.MediaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/media")
public class MediaController {

    private final MediaService service;

    public MediaController(MediaService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MediaResponse> create(@Valid @RequestBody MediaRequest request) {
        return created(service.create(request));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MediaResponse> upload(@RequestPart("file") MultipartFile file) {
        return created(service.upload(file));
    }

    @GetMapping
    public PageResponse<MediaResponse> findAll(
            @RequestParam(required = false) String fileName,
            @RequestParam(required = false) String contentType,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.findAll(fileName, contentType, pageable);
    }

    @GetMapping("/{id}")
    public MediaResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public MediaResponse update(@PathVariable Long id, @Valid @RequestBody MediaRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/files/{storedName}")
    public ResponseEntity<Resource> download(@PathVariable String storedName) {
        MediaService.Download file = service.download(storedName);
        // Always download as an attachment so an uploaded HTML file cannot run in the browser.
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(file.fileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(file.resource());
    }

    private ResponseEntity<MediaResponse> created(MediaResponse body) {
        return ResponseEntity.created(URI.create("/api/v1/media/" + body.id())).body(body);
    }
}
