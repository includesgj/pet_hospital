package com.example.sgj.service;

import com.example.sgj.entity.Record;

import java.util.List;

public interface RecordService {

    List<Record> listByPetId(Long petId);

    Record getById(Long id);

    Record create(Record record);

    Record update(Record record);

    void delete(Long id);
}
