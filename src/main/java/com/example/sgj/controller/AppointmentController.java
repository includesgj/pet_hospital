package com.example.sgj.controller;

import com.example.sgj.dto.AppointmentRequest;
import com.example.sgj.dto.Result;
import com.example.sgj.entity.Appointment;
import com.example.sgj.mapper.AppointmentMapper;
import com.example.sgj.service.AppointmentService;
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
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final AppointmentMapper appointmentMapper;

    public AppointmentController(AppointmentService appointmentService,
                                  AppointmentMapper appointmentMapper) {
        this.appointmentService = appointmentService;
        this.appointmentMapper = appointmentMapper;
    }

    @GetMapping
    public Result<List<Appointment>> list(@RequestParam(required = false) Long petId,
                                           @RequestParam(required = false) String date) {
        if (date != null) {
            return Result.ok(appointmentMapper.selectByDate(date));
        }
        if (petId != null) {
            return Result.ok(appointmentService.listByPetId(petId));
        }
        return Result.ok(appointmentService.listAll());
    }

    @GetMapping("/all")
    public Result<List<Appointment>> listAll() {
        return Result.ok(appointmentService.listAll());
    }

    @GetMapping("/reminders")
    public Result<List<Appointment>> reminders(@RequestParam(required = false) Integer days) {
        return Result.ok(appointmentService.listReminders(days));
    }

    @GetMapping("/{id}")
    public Result<Appointment> getById(@PathVariable Long id) {
        return Result.ok(appointmentService.getById(id));
    }

    @PostMapping
    public Result<Appointment> create(@Valid @RequestBody AppointmentRequest request) {
        Appointment appointment = new Appointment();
        appointment.setPetId(request.getPetId());
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setReason(request.getReason());
        appointment.setRemindTime(request.getRemindTime());
        return Result.ok(appointmentService.create(appointment));
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        appointmentService.cancel(id);
        return Result.ok();
    }

    @PutMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        appointmentService.confirm(id);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        appointmentService.delete(id);
        return Result.ok();
    }
}
