package com.example.sgj.mapper;

import com.example.sgj.entity.Pet;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PetMapper {

    // offset = (page-1) * size
    List<Pet> selectAllByPage(@Param("offset") int offset, @Param("size") int size);

    Pet selectById(Long id);

    int insert(Pet pet);

    int update(Pet pet);

    int deleteById(Long id);

    List<Pet> search(String name, String species);
}
