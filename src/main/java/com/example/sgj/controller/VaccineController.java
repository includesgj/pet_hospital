package com.example.sgj.controller;

import com.example.sgj.dto.Result;
import com.example.sgj.dto.VaccineRequest;
import com.example.sgj.entity.Vaccine;
import com.example.sgj.service.VaccineService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/vaccine")
public class VaccineController {

    private final VaccineService vaccineService;

    public VaccineController(VaccineService vaccineService) {
        this.vaccineService = vaccineService;
    }

    @GetMapping("/list/{petId}")
    public Result<List<Vaccine>> listByPetId(@PathVariable Long petId) {
        return Result.ok(vaccineService.listByPetId(petId));
    }

    @GetMapping("/{id}")
    public Result<Vaccine> getById(@PathVariable Long id) {
        return Result.ok(vaccineService.getById(id));
    }

    @PostMapping
    public Result<Vaccine> create(@Valid @RequestBody VaccineRequest request) {
        Vaccine vaccine = new Vaccine();
        vaccine.setPetId(request.getPetId());
        vaccine.setVaccineName(request.getVaccineName());
        vaccine.setVaccinateDate(request.getVaccinateDate());
        vaccine.setNextDate(request.getNextDate());
        vaccine.setRemark(request.getRemark());
        return Result.ok(vaccineService.create(vaccine));
    }

    @PutMapping("/{id}")
    public Result<Vaccine> update(@PathVariable Long id, @Valid @RequestBody VaccineRequest request) {
        Vaccine vaccine = new Vaccine();
        vaccine.setId(id);
        vaccine.setPetId(request.getPetId());
        vaccine.setVaccineName(request.getVaccineName());
        vaccine.setVaccinateDate(request.getVaccinateDate());
        vaccine.setNextDate(request.getNextDate());
        vaccine.setRemark(request.getRemark());
        return Result.ok(vaccineService.update(vaccine));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        vaccineService.delete(id);
        return Result.ok();
    }
}
