package com.example.sgj.controller;

import com.example.sgj.dto.RecordRequest;
import com.example.sgj.dto.Result;
import com.example.sgj.entity.Record;
import com.example.sgj.service.RecordService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/record")
public class RecordController {

    private final RecordService recordService;

    public RecordController(RecordService recordService) {
        this.recordService = recordService;
    }

    @GetMapping("/list/{petId}")
    public Result<List<Record>> listByPetId(@PathVariable Long petId) {
        return Result.ok(recordService.listByPetId(petId));
    }

    @GetMapping("/{id}")
    public Result<Record> getById(@PathVariable Long id) {
        return Result.ok(recordService.getById(id));
    }

    @PostMapping
    public Result<Record> create(@Valid @RequestBody RecordRequest request) {
        Record record = new Record();
        record.setPetId(request.getPetId());
        record.setTitle(request.getTitle());
        record.setDiagnosis(request.getDiagnosis());
        record.setTreatment(request.getTreatment());
        record.setDoctor(request.getDoctor());
        record.setRecordDate(request.getRecordDate());
        return Result.ok(recordService.create(record));
    }

    @PutMapping("/{id}")
    public Result<Record> update(@PathVariable Long id, @Valid @RequestBody RecordRequest request) {
        Record record = new Record();
        record.setId(id);
        record.setPetId(request.getPetId());
        record.setTitle(request.getTitle());
        record.setDiagnosis(request.getDiagnosis());
        record.setTreatment(request.getTreatment());
        record.setDoctor(request.getDoctor());
        record.setRecordDate(request.getRecordDate());
        return Result.ok(recordService.update(record));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        recordService.delete(id);
        return Result.ok();
    }
}
