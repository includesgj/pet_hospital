package com.example.sgj.mapper;

import com.example.sgj.entity.Record;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface RecordMapper {

    List<Record> selectByPetId(Long petId);

    Record selectById(Long id);

    int insert(Record record);

    int update(Record record);

    int deleteById(Long id);
}
