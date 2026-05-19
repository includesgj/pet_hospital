package com.example.sgj.service;

import com.example.sgj.entity.Vaccine;

import java.util.List;

public interface VaccineService {

    List<Vaccine> listByPetId(Long petId);

    Vaccine getById(Long id);

    Vaccine create(Vaccine vaccine);

    Vaccine update(Vaccine vaccine);

    void delete(Long id);
}
