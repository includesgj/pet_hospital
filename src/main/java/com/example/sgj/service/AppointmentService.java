package com.example.sgj.service;

import com.example.sgj.entity.Appointment;

import java.util.List;

public interface AppointmentService {

    List<Appointment> listByPetId(Long petId);

    Appointment getById(Long id);

    Appointment create(Appointment appointment);

    void cancel(Long id);

    void confirm(Long id);

    void delete(Long id);
}
