package com.example.sgj.mapper;

import com.example.sgj.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface AppointmentMapper {

    List<Appointment> selectAll();

    List<Appointment> selectByPetId(Long petId);

    Appointment selectById(Long id);

    List<Appointment> selectByDate(String date);

    List<Appointment> selectReminders(@Param("start") LocalDate start, @Param("end") LocalDate end);

    List<Appointment> selectDueReminders(LocalDateTime now);

    int insert(Appointment appointment);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    int markReminded(Long id);

    int deleteById(Long id);
}
