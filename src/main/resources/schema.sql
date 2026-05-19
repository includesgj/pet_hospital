-- =============================================
-- 宠物医疗管理系统 - 数据库初始化脚本
-- =============================================

-- 1. 宠物表
CREATE TABLE IF NOT EXISTS pets (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL COMMENT '宠物名称',
    species     VARCHAR(20)  NOT NULL COMMENT '物种: 猫/狗/兔子/其他',
    breed       VARCHAR(50)  COMMENT '品种: 金毛/英短/...',
    age         INT          COMMENT '年龄(月)',
    weight      DECIMAL(5,2) COMMENT '体重(kg)',
    owner_name  VARCHAR(50)  NOT NULL COMMENT '主人姓名',
    owner_phone VARCHAR(20)  COMMENT '主人电话',
    avatar_url  VARCHAR(200) COMMENT '头像文件路径',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. 病历表
CREATE TABLE IF NOT EXISTS records (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    pet_id      BIGINT        NOT NULL COMMENT '宠物ID',
    title       VARCHAR(100)  NOT NULL COMMENT '病历标题',
    diagnosis   VARCHAR(500)  COMMENT '诊断结果',
    treatment   VARCHAR(1000) COMMENT '治疗方案',
    doctor      VARCHAR(50)   COMMENT '主治医生',
    record_date DATE          COMMENT '就诊日期',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (pet_id) REFERENCES pets(id) ON DELETE CASCADE
);

-- 3. 文件表（检查报告 / X光片 / 处方单）
CREATE TABLE IF NOT EXISTS files (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    record_id   BIGINT        NOT NULL COMMENT '关联病历ID',
    file_name   VARCHAR(200)  NOT NULL COMMENT '原始文件名',
    file_path   VARCHAR(300)  NOT NULL COMMENT '服务器存储路径',
    file_type   VARCHAR(20)   COMMENT '文件类型: JPG/PNG/PDF/DOC',
    file_size   BIGINT        COMMENT '文件大小(字节)',
    upload_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (record_id) REFERENCES records(id) ON DELETE CASCADE
);

-- 4. 疫苗表
CREATE TABLE IF NOT EXISTS vaccines (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    pet_id         BIGINT       NOT NULL COMMENT '宠物ID',
    vaccine_name   VARCHAR(100) NOT NULL COMMENT '疫苗名称',
    vaccinate_date DATE         COMMENT '接种日期',
    next_date      DATE         COMMENT '下次接种日期',
    remark         VARCHAR(200) COMMENT '备注',
    FOREIGN KEY (pet_id) REFERENCES pets(id) ON DELETE CASCADE
);

-- 5. 预约表
CREATE TABLE IF NOT EXISTS appointments (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    pet_id           BIGINT       NOT NULL COMMENT '宠物ID',
    appointment_date DATE         NOT NULL COMMENT '预约日期',
    reason           VARCHAR(200) NOT NULL COMMENT '预约原因',
    status           VARCHAR(20)  DEFAULT 'PENDING' COMMENT 'PENDING/CONFIRMED/CANCELLED',
    create_time      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (pet_id) REFERENCES pets(id) ON DELETE CASCADE
);

-- =============================================
-- 测试数据
-- =============================================

INSERT INTO pets (name, species, breed, age, weight, owner_name, owner_phone)
VALUES ('豆豆', '狗', '金毛', 24, 28.5, '张三', '13800138001');

INSERT INTO pets (name, species, breed, age, weight, owner_name, owner_phone)
VALUES ('咪咪', '猫', '英短', 12, 4.2, '李四', '13800138002');

INSERT INTO records (pet_id, title, diagnosis, treatment, doctor, record_date)
VALUES (1, '常规体检', '健康状况良好', '建议每周洗澡,保持运动', '王医生', '2026-05-01');

INSERT INTO records (pet_id, title, diagnosis, treatment, doctor, record_date)
VALUES (2, '皮肤检查', '真菌感染', '外用克霉唑软膏,每日2次,连续2周', '王医生', '2026-05-10');

INSERT INTO vaccines (pet_id, vaccine_name, vaccinate_date, next_date, remark)
VALUES (1, '狂犬疫苗', '2026-01-15', '2027-01-15', '每年一次');

INSERT INTO vaccines (pet_id, vaccine_name, vaccinate_date, next_date, remark)
VALUES (2, '猫三联', '2026-03-20', '2026-06-20', '需加强针');

INSERT INTO appointments (pet_id, appointment_date, reason, status)
VALUES (1, '2026-06-01', '年度体检', 'CONFIRMED');

INSERT INTO appointments (pet_id, appointment_date, reason, status)
VALUES (2, '2026-05-25', '复查皮肤', 'PENDING');
