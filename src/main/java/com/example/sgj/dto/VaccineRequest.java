package com.example.sgj.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class VaccineRequest {

    @NotNull(message = "宠物ID不能为空")
    private Long petId;

    @NotBlank(message = "疫苗名称不能为空")
    private String vaccineName;

    private LocalDate vaccinateDate;

    private LocalDate nextDate;

    private String remark;

    public Long getPetId() { return petId; }
    public void setPetId(Long petId) { this.petId = petId; }

    public String getVaccineName() { return vaccineName; }
    public void setVaccineName(String vaccineName) { this.vaccineName = vaccineName; }

    public LocalDate getVaccinateDate() { return vaccinateDate; }
    public void setVaccinateDate(LocalDate vaccinateDate) { this.vaccinateDate = vaccinateDate; }

    public LocalDate getNextDate() { return nextDate; }
    public void setNextDate(LocalDate nextDate) { this.nextDate = nextDate; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
