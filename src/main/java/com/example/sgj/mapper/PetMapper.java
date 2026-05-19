package com.example.sgj.mapper;

import com.example.sgj.entity.Pet;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PetMapper {

    List<Pet> selectAll();

    Pet selectById(Long id);

    int insert(Pet pet);

    int update(Pet pet);

    int deleteById(Long id);

    List<Pet> search(String name, String species);
}
