package com.example.sgj.mapper;

import com.example.sgj.entity.Vaccine;
import org.apache.ibatis.annotations.Mapper;

import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface VaccineMapper {

    List<Vaccine> selectByPetId(Long petId);

    Vaccine selectById(Long id);

    int insert(Vaccine vaccine);

    int update(Vaccine vaccine);

    int deleteById(Long id);

    List<Vaccine> selectByNextDate(@Param("date") LocalDate date);
}
