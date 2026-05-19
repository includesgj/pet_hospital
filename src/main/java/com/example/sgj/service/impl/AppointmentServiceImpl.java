package com.example.sgj.service.impl;

import com.example.sgj.entity.Appointment;
import com.example.sgj.exception.BusinessException;
import com.example.sgj.mapper.AppointmentMapper;
import com.example.sgj.service.AppointmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentMapper appointmentMapper;

    public AppointmentServiceImpl(AppointmentMapper appointmentMapper) {
        this.appointmentMapper = appointmentMapper;
    }

    @Override
    public List<Appointment> listByPetId(Long petId) {
        return appointmentMapper.selectByPetId(petId);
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
        appointmentMapper.insert(appointment);
        return appointment;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        int rows = appointmentMapper.updateStatus(id, "CANCELLED");
        if (rows == 0) {
            throw new BusinessException(404, "预约不存在: " + id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long id) {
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
