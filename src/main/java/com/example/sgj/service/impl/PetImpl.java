package com.example.sgj.service.impl;

import com.example.sgj.entity.Pet;
import com.example.sgj.mapper.PetMapper;
import com.example.sgj.service.PetService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PetImpl implements PetService {

    private final PetMapper petMapper;

    public PetImpl(PetMapper petMapper) {
        this.petMapper = petMapper;
    }

    @Override
    public List<Pet> ShowPetList() {
        return petMapper.selectAll();
    }
}
