package com.example.sgj.controller;

import com.example.sgj.dto.Result;
import com.example.sgj.entity.FileEntity;
import com.example.sgj.service.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;
    private final Path uploadDir;

    public FileController(FileService fileService,
                          @Value("${file.upload-dir}") String uploadDir) {
        this.fileService = fileService;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @PostMapping("/upload")
    public Result<FileEntity> upload(@RequestParam("file") MultipartFile file,
                                      @RequestParam Long recordId) {
        return Result.ok(fileService.upload(file, recordId));
    }

    @GetMapping("/by-record/{recordId}")
    public Result<List<FileEntity>> listByRecordId(@PathVariable Long recordId) {
        return Result.ok(fileService.listByRecordId(recordId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> download(@PathVariable Long id,
                                              @RequestParam(defaultValue = "false") boolean preview,
                                              @RequestParam(required = false) String name) {
        FileEntity fileEntity = fileService.getById(id);
        try {
            Path filePath = uploadDir.resolve(fileEntity.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            String contentType = fileEntity.getFileType();
            if (contentType == null || contentType.isBlank()) {
                contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }
            String downloadName = (name != null && !name.isBlank()) ? name : fileEntity.getFileName();
            String encodedName = URLEncoder.encode(downloadName,
                    StandardCharsets.UTF_8).replace("+", "%20");

            if (preview && isImage(contentType)) {
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "inline; filename*=UTF-8''" + encodedName)
                        .body(resource);
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename*=UTF-8''" + encodedName)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    private boolean isImage(String contentType) {
        return contentType != null && (contentType.startsWith("image/"));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        fileService.delete(id);
        return Result.ok();
    }
}
