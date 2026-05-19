package com.example.sgj.service.impl;

import com.example.sgj.entity.Record;
import com.example.sgj.exception.BusinessException;
import com.example.sgj.mapper.RecordMapper;
import com.example.sgj.service.RecordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RecordServiceImpl implements RecordService {

    private final RecordMapper recordMapper;

    public RecordServiceImpl(RecordMapper recordMapper) {
        this.recordMapper = recordMapper;
    }

    @Override
    public List<Record> listByPetId(Long petId) {
        return recordMapper.selectByPetId(petId);
    }

    @Override
    public Record getById(Long id) {
        Record record = recordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(404, "病历不存在: " + id);
        }
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Record create(Record record) {
        recordMapper.insert(record);
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Record update(Record record) {
        int rows = recordMapper.update(record);
        if (rows == 0) {
            throw new BusinessException(404, "病历不存在: " + record.getId());
        }
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        int rows = recordMapper.deleteById(id);
        if (rows == 0) {
            throw new BusinessException(404, "病历不存在: " + id);
        }
    }
}
