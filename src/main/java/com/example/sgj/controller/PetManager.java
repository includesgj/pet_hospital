package com.example.sgj.controller;

import com.example.sgj.dto.PetDetail;
import com.example.sgj.dto.PetRequest;
import com.example.sgj.dto.Result;
import com.example.sgj.entity.Pet;
import com.example.sgj.service.PetService;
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
@RequestMapping("/pet")
public class PetManager {

    private final PetService petService;

    public PetManager(PetService petService) {
        this.petService = petService;
    }

    @GetMapping("/list")
    public Result<List<Pet>> getPetList(@RequestParam(defaultValue = "1") int page,
                                         @RequestParam(defaultValue = "10") int size) {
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
