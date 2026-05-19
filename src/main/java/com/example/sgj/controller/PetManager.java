package com.example.sgj.controller;

import com.example.sgj.dto.PetDetail;
import com.example.sgj.dto.PetRequest;
import com.example.sgj.dto.Result;
import com.example.sgj.entity.Appointment;
import com.example.sgj.entity.Pet;
import com.example.sgj.entity.Record;
import com.example.sgj.entity.Vaccine;
import com.example.sgj.service.AppointmentService;
import com.example.sgj.service.PetService;
import com.example.sgj.service.RecordService;
import com.example.sgj.service.VaccineService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pets")
public class PetManager {

    private final PetService petService;
    private final RecordService recordService;
    private final VaccineService vaccineService;
    private final AppointmentService appointmentService;

    public PetManager(PetService petService, RecordService recordService,
                      VaccineService vaccineService, AppointmentService appointmentService) {
        this.petService = petService;
        this.recordService = recordService;
        this.vaccineService = vaccineService;
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public Result<?> getPetList(@RequestParam(defaultValue = "1") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 @RequestParam(required = false) String name,
                                 @RequestParam(required = false) String species) {
        if (name != null || species != null) {
            return Result.ok(petService.searchPets(name, species));
        }
        return Result.ok(petService.showPetList(page, size));
    }

    @GetMapping("/{id}")
    public Result<Pet> getPetById(@PathVariable Long id) {
        return Result.ok(petService.showPetById(id));
    }

    @GetMapping("/{id}/detail")
    public Result<PetDetail> getPetDetail(@PathVariable Long id) {
        return Result.ok(petService.showPetDetail(id));
    }

    @GetMapping("/{petId}/records")
    public Result<List<Record>> getRecordsByPet(@PathVariable Long petId) {
        return Result.ok(recordService.listByPetId(petId));
    }

    @GetMapping("/{petId}/vaccines")
    public Result<List<Vaccine>> getVaccinesByPet(@PathVariable Long petId) {
        return Result.ok(vaccineService.listByPetId(petId));
    }

    @GetMapping("/{petId}/appointments")
    public Result<List<Appointment>> getAppointmentsByPet(@PathVariable Long petId) {
        return Result.ok(appointmentService.listByPetId(petId));
    }

    @PostMapping
    public Result<Pet> createPet(@Valid @RequestBody PetRequest request) {
        Pet pet = new Pet();
        pet.setName(request.getName());
        pet.setSpecies(request.getSpecies());
        pet.setBreed(request.getBreed());
        pet.setAge(request.getAge());
        pet.setWeight(request.getWeight());
        pet.setOwnerName(request.getOwnerName());
        pet.setOwnerPhone(request.getOwnerPhone());
        pet.setAvatarUrl(request.getAvatarUrl());
        return Result.ok(petService.createPet(pet));
    }

    @PutMapping("/{id}")
    public Result<Pet> updatePet(@PathVariable Long id, @Valid @RequestBody PetRequest request) {
        Pet pet = new Pet();
        pet.setId(id);
        pet.setName(request.getName());
        pet.setSpecies(request.getSpecies());
        pet.setBreed(request.getBreed());
        pet.setAge(request.getAge());
        pet.setWeight(request.getWeight());
        pet.setOwnerName(request.getOwnerName());
        pet.setOwnerPhone(request.getOwnerPhone());
        pet.setAvatarUrl(request.getAvatarUrl());
        return Result.ok(petService.updatePet(pet));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deletePet(@PathVariable Long id) {
        petService.deletePet(id);
        return Result.ok();
    }
}
