package com.example.sgj.mapper;

import com.example.sgj.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AppointmentMapper {

    List<Appointment> selectByPetId(Long petId);

    Appointment selectById(Long id);

    List<Appointment> selectByDate(String date);

    int insert(Appointment appointment);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    int deleteById(Long id);
}
