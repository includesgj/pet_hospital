package com.example.sgj.service.impl;

import com.example.sgj.entity.FileEntity;
import com.example.sgj.exception.BusinessException;
import com.example.sgj.mapper.FileMapper;
import com.example.sgj.service.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp",
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "text/plain"
    );

    private final FileMapper fileMapper;
    private final Path uploadDir;

    public FileServiceImpl(FileMapper fileMapper,
                           @Value("${file.upload-dir}") String uploadDir) {
        this.fileMapper = fileMapper;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("无法创建上传目录: " + this.uploadDir, e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileEntity upload(MultipartFile file, Long recordId) {
        if (file.isEmpty()) {
            throw new BusinessException(400, "文件不能为空");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException(400, "文件大小不能超过 10MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new BusinessException(400, "不支持的文件类型: " + contentType);
        }

        String originalName = file.getOriginalFilename();
        String storedName = UUID.randomUUID() + "_" + (originalName != null ? originalName : "file");

        try {
            Path targetPath = uploadDir.resolve(storedName);
            file.transferTo(targetPath.toFile());
        } catch (IOException e) {
            throw new BusinessException(500, "文件上传失败: " + e.getMessage());
        }

        FileEntity entity = new FileEntity();
        entity.setRecordId(recordId);
        entity.setFileName(originalName);
        entity.setFilePath(storedName);
        entity.setFileType(contentType);
        entity.setFileSize(file.getSize());
        entity.setUploadTime(LocalDateTime.now());

        fileMapper.insert(entity);
        return entity;
    }

    @Override
    public FileEntity getById(Long id) {
        FileEntity file = fileMapper.selectById(id);
        if (file == null) {
            throw new BusinessException(404, "文件不存在: " + id);
        }
        return file;
    }

    @Override
    public List<FileEntity> listByRecordId(Long recordId) {
        return fileMapper.selectByRecordId(recordId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        FileEntity file = getById(id);
        try {
            Path targetPath = uploadDir.resolve(file.getFilePath());
            Files.deleteIfExists(targetPath);
        } catch (IOException e) {
            throw new BusinessException(500, "文件删除失败: " + e.getMessage());
        }
        fileMapper.deleteById(id);
    }
}
