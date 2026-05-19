package com.example.sgj.mapper;

import com.example.sgj.entity.*;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PetManpper {
    
    public List<Pet> ShowPetList();



}
