package com.example.sgj.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.sgj.dto.Result;
import com.example.sgj.service.PetService;

import org.springframework.web.bind.annotation.GetMapping;



@RestController
@RequestMapping("pet")
public class PetManager {

    private final PetService petService;

    public PetManager(PetService petService) {                                                             
        this.petService = petService;                                                                      
    }



    @GetMapping("/list")
    public Result<?> getPetList() {
        return Result.ok(petService.ShowPetList());
    }
    

}