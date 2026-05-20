package com.example.sgj.scheduler;

import com.example.sgj.entity.Appointment;
import com.example.sgj.entity.Vaccine;
import com.example.sgj.mapper.AppointmentMapper;
import com.example.sgj.mapper.VaccineMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

@Component
public class ScheduledTask {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTask.class);

    private final VaccineMapper vaccineMapper;
    private final AppointmentMapper appointmentMapper;
    private final Path uploadDir;

    public ScheduledTask(VaccineMapper vaccineMapper,
                         AppointmentMapper appointmentMapper,
                         @Value("${file.upload-dir}") String uploadDir) {
        this.vaccineMapper = vaccineMapper;
        this.appointmentMapper = appointmentMapper;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    // @Scheduled — 定时任务
    // fixedRate = 60000     每60秒执行(从上次开始计时)
    // fixedDelay = 60000    每60秒执行(从上次结束计时)
    // cron = "0 0 8 * * *"  每天8:00执行
    // cron格式: 秒 分 时 日 月 周

    @Scheduled(cron = "0 0 9 * * *")
    public void checkVaccineReminders() {
        log.info("[定时任务] 检查疫苗接种提醒...");
        try {
            List<Vaccine> vaccines = vaccineMapper.selectByNextDate(LocalDate.now());
            for (Vaccine v : vaccines) {
                log.info("[疫苗提醒] 宠物ID={} 需要在 {} 接种 {}",
                        v.getPetId(), v.getNextDate(), v.getVaccineName());
            }
            if (vaccines.isEmpty()) {
                log.info("[疫苗提醒] 没有临近的疫苗接种");
            }
        } catch (Exception e) {
            log.error("[定时任务] 疫苗提醒执行失败", e);
        }
    }

    @Scheduled(cron = "0 */30 * * * *")
    public void checkAppointmentReminders() {
        log.info("[定时任务] 检查预约提醒...");
        try {
            List<Appointment> appointments = appointmentMapper.selectDueReminders(LocalDateTime.now());
            for (Appointment a : appointments) {
                log.info("[预约提醒] {} 在 {} 有预约：{}",
                        a.getPetName() == null ? "宠物ID=" + a.getPetId() : a.getPetName(),
                        a.getAppointmentDate(), a.getReason());
                appointmentMapper.markReminded(a.getId());
            }
            if (appointments.isEmpty()) {
                log.info("[预约提醒] 没有到期提醒");
            }
        } catch (Exception e) {
            log.error("[定时任务] 预约提醒执行失败", e);
        }
    }

    // 每天凌晨3:30清理30天前的临时文件
    @Scheduled(cron = "0 30 3 * * *")
    public void cleanTempFiles() {
        log.info("[定时任务] 清理临时文件...");
        try {
            LocalDateTime cutoff = LocalDateTime.now().minusDays(30);
            try (Stream<Path> files = Files.list(uploadDir)) {
                files.filter(Files::isRegularFile)
                        .forEach(file -> {
                            try {
                                if (Files.getLastModifiedTime(file).toInstant()
                                        .isBefore(cutoff.atZone(java.time.ZoneId.systemDefault()).toInstant())) {
                                    Files.deleteIfExists(file);
                                    log.info("[文件清理] 已删除过期文件: {}", file.getFileName());
                                }
                            } catch (IOException e) {
                                log.warn("[文件清理] 删除文件失败: {}", file.getFileName());
                            }
                        });
            }
        } catch (IOException e) {
            log.error("[定时任务] 文件清理执行失败", e);
        }
    }
}
