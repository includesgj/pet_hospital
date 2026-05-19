package com.example.sgj.service.impl;

import com.example.sgj.entity.Vaccine;
import com.example.sgj.exception.BusinessException;
import com.example.sgj.mapper.VaccineMapper;
import com.example.sgj.service.VaccineService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VaccineServiceImpl implements VaccineService {

    private final VaccineMapper vaccineMapper;

    public VaccineServiceImpl(VaccineMapper vaccineMapper) {
        this.vaccineMapper = vaccineMapper;
    }

    @Override
    public List<Vaccine> listByPetId(Long petId) {
        return vaccineMapper.selectByPetId(petId);
    }

    @Override
    public Vaccine getById(Long id) {
        Vaccine vaccine = vaccineMapper.selectById(id);
        if (vaccine == null) {
            throw new BusinessException(404, "疫苗记录不存在: " + id);
        }
        return vaccine;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Vaccine create(Vaccine vaccine) {
        vaccineMapper.insert(vaccine);
        return vaccine;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Vaccine update(Vaccine vaccine) {
        int rows = vaccineMapper.update(vaccine);
        if (rows == 0) {
            throw new BusinessException(404, "疫苗记录不存在: " + vaccine.getId());
        }
        return vaccine;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        int rows = vaccineMapper.deleteById(id);
        if (rows == 0) {
            throw new BusinessException(404, "疫苗记录不存在: " + id);
        }
    }
}
