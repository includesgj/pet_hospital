package com.example.sgj.service;

import com.example.sgj.dto.PetDetail;
import com.example.sgj.entity.Pet;

import java.util.List;

public interface PetService {

    List<Pet> showPetList(int page, int size);

    Pet showPetById(Long id);

    PetDetail showPetDetail(Long id);

    Pet createPet(Pet pet);

    Pet updatePet(Pet pet);

    void deletePet(Long id);
}
