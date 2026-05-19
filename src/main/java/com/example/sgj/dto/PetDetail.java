package com.example.sgj.dto;

import com.example.sgj.entity.Appointment;
import com.example.sgj.entity.Pet;
import com.example.sgj.entity.Record;
import com.example.sgj.entity.Vaccine;

import java.util.List;

public class PetDetail {

    private Pet pet;
    private List<Record> records;
    private List<Vaccine> vaccines;
    private List<Appointment> appointments;

    public Pet getPet() { return pet; }
    public void setPet(Pet pet) { this.pet = pet; }

    public List<Record> getRecords() { return records; }
    public void setRecords(List<Record> records) { this.records = records; }

    public List<Vaccine> getVaccines() { return vaccines; }
    public void setVaccines(List<Vaccine> vaccines) { this.vaccines = vaccines; }

    public List<Appointment> getAppointments() { return appointments; }
    public void setAppointments(List<Appointment> appointments) { this.appointments = appointments; }
}
