package com.example.sgj.entity;

import java.time.LocalDate;

public class Vaccine {

    private Long id;
    private Long petId;
    private String vaccineName;
    private LocalDate vaccinateDate;
    private LocalDate nextDate;
    private String remark;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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
