# 宠物医疗管理系统 API 文档

> 基础地址: `http://localhost:8080`

---

## 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

| code | 说明 |
|------|------|
| 200  | 成功 |
| 400  | 请求参数错误 / 校验失败 |
| 404  | 资源不存在 |
| 500  | 服务器内部错误 |

---

## 1. 宠物管理

### 1.1 分页查询宠物列表

```
GET /api/pets?page=1&size=10
```

**Query 参数**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int  | 否   | 1      | 页码 |
| size | int  | 否   | 10     | 每页条数 |

### 1.2 条件搜索宠物

```
GET /api/pets?name=小黄&species=狗
```

| 参数    | 类型   | 必填 | 说明     |
|---------|--------|------|----------|
| name    | string | 否   | 宠物名字(模糊) |
| species | string | 否   | 物种(精确) |

> 至少传一个搜索参数,否则返回分页列表

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "小黄",
      "species": "狗",
      "breed": "金毛",
      "age": 3,
      "weight": 25.5,
      "ownerName": "张三",
      "ownerPhone": "13800138000",
      "avatarUrl": null,
      "createTime": "2025-01-01T10:00:00"
    }
  ]
}
```

### 1.3 宠物详情

```
GET /api/pets/{id}
```

### 1.4 宠物完整详情(含病历/疫苗/预约)

```
GET /api/pets/{id}/detail
```

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "pet": { "id": 1, "name": "小黄", ... },
    "records": [ ... ],
    "vaccines": [ ... ],
    "appointments": [ ... ]
  }
}
```

### 1.5 某宠物的病历列表

```
GET /api/pets/{petId}/records
```

### 1.6 某宠物的疫苗记录

```
GET /api/pets/{petId}/vaccines
```

### 1.7 某宠物的预约记录

```
GET /api/pets/{petId}/appointments
```

### 1.8 新增宠物

```
POST /api/pets
Content-Type: application/json
```

**请求体**

```json
{
  "name": "小黄",
  "species": "狗",
  "breed": "金毛",
  "age": 3,
  "weight": 25.5,
  "ownerName": "张三",
  "ownerPhone": "13800138000",
  "avatarUrl": null
}
```

| 字段 | 类型 | 必填 | 校验 |
|------|------|------|------|
| name | string | 是 | @NotBlank |
| species | string | 是 | @NotBlank |
| breed | string | 否 | - |
| age | int | 否 | @Positive |
| weight | BigDecimal | 否 | @Positive |
| ownerName | string | 是 | @NotBlank |
| ownerPhone | string | 否 | - |
| avatarUrl | string | 否 | - |

### 1.9 更新宠物

```
PUT /api/pets/{id}
Content-Type: application/json
```
> 请求体同新增

### 1.10 删除宠物

```
DELETE /api/pets/{id}
```
> 级联删除关联的病历、疫苗、预约、文件

---

## 2. 病历管理

### 2.1 病历详情

```
GET /api/records/{id}
```

### 2.2 新增病历

```
POST /api/records
Content-Type: application/json
```

**请求体**

```json
{
  "petId": 1,
  "title": "常规检查",
  "diagnosis": "健康",
  "treatment": "无需治疗",
  "doctor": "李医生",
  "recordDate": "2025-03-15"
}
```

| 字段 | 类型 | 必填 | 校验 |
|------|------|------|------|
| petId | Long | 是 | @NotNull |
| title | string | 是 | @NotBlank |
| diagnosis | string | 否 | - |
| treatment | string | 否 | - |
| doctor | string | 否 | - |
| recordDate | LocalDate | 否 | - |

### 2.3 更新病历

```
PUT /api/records/{id}
```
> 请求体同新增

### 2.4 删除病历

```
DELETE /api/records/{id}
```
> 级联删除关联文件

---

## 3. 文件管理

### 3.1 上传文件

```
POST /api/files/upload
Content-Type: multipart/form-data
```

**表单参数**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| file | file | 是 | 文件,最大 10MB |
| recordId | long | 是 | 关联病历ID |

**允许的文件类型**

| 类型 | 扩展名 |
|------|--------|
| image/jpeg | .jpg .jpeg |
| image/png | .png |
| image/gif | .gif |
| image/webp | .webp |
| application/pdf | .pdf |
| application/msword | .doc |
| application/vnd.openxmlformats-officedocument.wordprocessingml.document | .docx |
| text/plain | .txt |

### 3.2 查询病历的文件列表

```
GET /api/files/by-record/{recordId}
```

### 3.3 下载/预览文件

```
GET /api/files/{id}?preview=false
```

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| preview | boolean | 否 | false | true=浏览器内预览(仅图片), false=下载 |

### 3.4 删除文件

```
DELETE /api/files/{id}
```

---

## 4. 疫苗管理

### 4.1 疫苗记录详情

```
GET /api/vaccines/{id}
```

### 4.2 新增疫苗记录

```
POST /api/vaccines
Content-Type: application/json
```

**请求体**

```json
{
  "petId": 1,
  "vaccineName": "狂犬疫苗",
  "vaccinateDate": "2025-01-15",
  "nextDate": "2026-01-15",
  "remark": "已接种,无不良反应"
}
```

| 字段 | 类型 | 必填 | 校验 |
|------|------|------|------|
| petId | Long | 是 | @NotNull |
| vaccineName | string | 是 | @NotBlank |
| vaccinateDate | LocalDate | 否 | - |
| nextDate | LocalDate | 否 | - |
| remark | string | 否 | - |

### 4.3 更新疫苗记录

```
PUT /api/vaccines/{id}
```
> 请求体同新增

### 4.4 删除疫苗记录

```
DELETE /api/vaccines/{id}
```

---

## 5. 预约管理

### 5.1 查询预约列表

```
GET /api/appointments?petId=1        # 按宠物查询
GET /api/appointments?date=2025-06-01 # 按日期查询
```
> petId 和 date 至少传一个

### 5.2 预约详情

```
GET /api/appointments/{id}
```

### 5.3 创建预约

```
POST /api/appointments
Content-Type: application/json
```

**请求体**

```json
{
  "petId": 1,
  "appointmentDate": "2025-06-01",
  "reason": "常规体检"
}
```

| 字段 | 类型 | 必填 | 校验 |
|------|------|------|------|
| petId | Long | 是 | @NotNull |
| appointmentDate | LocalDate | 是 | @NotNull |
| reason | string | 是 | @NotBlank |

> 创建后状态默认为 `PENDING`

### 5.4 取消预约

```
PUT /api/appointments/{id}/cancel
```

### 5.5 确认预约

```
PUT /api/appointments/{id}/confirm
```

### 5.6 删除预约

```
DELETE /api/appointments/{id}
```

---

## 附录

### 定时任务

| 任务 | Cron | 说明 |
|------|------|------|
| 疫苗提醒 | `0 0 9 * * *` | 每天早上 9:00 检查今天到期的疫苗 |
| 文件清理 | `0 30 3 * * *` | 每天凌晨 3:30 清理 30 天前的上传文件 |

### 常见错误码

| code | 说明 |
|------|------|
| 400 | 参数校验失败 / 文件大小超限 / 文件类型不支持 |
| 404 | 资源不存在 (宠物/病历/文件/疫苗/预约) |
| 500 | 服务器错误 / 文件上传失败 |
