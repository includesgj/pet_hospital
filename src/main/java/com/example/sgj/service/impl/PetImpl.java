package com.example.sgj.service.impl;

import com.example.sgj.dto.PetDetail;
import com.example.sgj.entity.Pet;
import com.example.sgj.exception.BusinessException;
import com.example.sgj.mapper.AppointmentMapper;
import com.example.sgj.mapper.PetMapper;
import com.example.sgj.mapper.RecordMapper;
import com.example.sgj.mapper.VaccineMapper;
import com.example.sgj.service.PetService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PetImpl implements PetService {

    private final PetMapper petMapper;
    private final RecordMapper recordMapper;
    private final VaccineMapper vaccineMapper;
    private final AppointmentMapper appointmentMapper;

    public PetImpl(PetMapper petMapper, RecordMapper recordMapper,
                   VaccineMapper vaccineMapper, AppointmentMapper appointmentMapper) {
        this.petMapper = petMapper;
        this.recordMapper = recordMapper;
        this.vaccineMapper = vaccineMapper;
        this.appointmentMapper = appointmentMapper;
    }

    @Override
    public List<Pet> showPetList(int page, int size) {
        int offset = (page - 1) * size;
        return petMapper.selectAllByPage(offset, size);
    }

    @Override
    public Pet showPetById(Long id) {
        Pet pet = petMapper.selectById(id);
        if (pet == null) {
            throw new BusinessException(404, "宠物不存在: " + id);
        }
        return pet;
    }

    @Override
    public PetDetail showPetDetail(Long id) {
        Pet pet = showPetById(id);
        PetDetail detail = new PetDetail();
        detail.setPet(pet);
        detail.setRecords(recordMapper.selectByPetId(id));
        detail.setVaccines(vaccineMapper.selectByPetId(id));
        detail.setAppointments(appointmentMapper.selectByPetId(id));
        return detail;
    }

    @Override
    public List<Pet> searchPets(String name, String species) {
        return petMapper.search(name, species);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Pet createPet(Pet pet) {
        petMapper.insert(pet);
        return pet;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Pet updatePet(Pet pet) {
        int rows = petMapper.update(pet);
        if (rows == 0) {
            throw new BusinessException(404, "宠物不存在: " + pet.getId());
        }
        return pet;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePet(Long id) {
        int rows = petMapper.deleteById(id);
        if (rows == 0) {
            throw new BusinessException(404, "宠物不存在: " + id);
        }
    }
}
