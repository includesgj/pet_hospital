package com.example.sgj.service.impl;

import com.example.sgj.entity.Appointment;
import com.example.sgj.exception.BusinessException;
import com.example.sgj.mapper.AppointmentMapper;
import com.example.sgj.service.AppointmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentMapper appointmentMapper;

    public AppointmentServiceImpl(AppointmentMapper appointmentMapper) {
        this.appointmentMapper = appointmentMapper;
    }

    @Override
    public List<Appointment> listAll() {
        return appointmentMapper.selectAll();
    }

    @Override
    public List<Appointment> listByPetId(Long petId) {
        return appointmentMapper.selectByPetId(petId);
    }

    @Override
    public List<Appointment> listReminders(Integer days) {
        int range = days == null || days < 1 ? 7 : Math.min(days, 30);
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(range);
        return appointmentMapper.selectReminders(start, end);
    }

    @Override
    public Appointment getById(Long id) {
        Appointment a = appointmentMapper.selectById(id);
        if (a == null) {
            throw new BusinessException(404, "预约不存在: " + id);
        }
        return a;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Appointment create(Appointment appointment) {
        if (appointment.getRemindTime() == null && appointment.getAppointmentDate() != null) {
            appointment.setRemindTime(appointment.getAppointmentDate().minusDays(1).atTime(LocalTime.of(9, 0)));
        }
        appointmentMapper.insert(appointment);
        return appointment;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        Appointment appointment = getById(id);
        if ("CANCELLED".equals(appointment.getStatus())) {
            return;
        }
        int rows = appointmentMapper.updateStatus(id, "CANCELLED");
        if (rows == 0) {
            throw new BusinessException(404, "预约不存在: " + id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long id) {
        Appointment appointment = getById(id);
        if ("CANCELLED".equals(appointment.getStatus())) {
            throw new BusinessException(400, "已取消的预约不能确认");
        }
        if ("CONFIRMED".equals(appointment.getStatus())) {
            return;
        }
        int rows = appointmentMapper.updateStatus(id, "CONFIRMED");
        if (rows == 0) {
            throw new BusinessException(404, "预约不存在: " + id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        int rows = appointmentMapper.deleteById(id);
        if (rows == 0) {
            throw new BusinessException(404, "预约不存在: " + id);
        }
    }
}
