package com.example.sgj.mapper;

import com.example.sgj.entity.FileEntity;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FileMapper {

    FileEntity selectById(Long id);

    List<FileEntity> selectByRecordId(Long recordId);

    int insert(FileEntity file);

    int deleteById(Long id);
}
