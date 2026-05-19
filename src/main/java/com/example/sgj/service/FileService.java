package com.example.sgj.service;

import com.example.sgj.entity.FileEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileService {

    FileEntity upload(MultipartFile file, Long recordId);

    FileEntity getById(Long id);

    List<FileEntity> listByRecordId(Long recordId);

    void delete(Long id);
}
