<template>
  <div>
    <div v-if="loading" class="loading"><div class="spinner"></div></div>

    <template v-else-if="pet">
      <!-- 基本信息 -->
      <div class="card">
        <div class="card-header">
          <h3>{{ pet.name }} - {{ pet.species }}{{ pet.breed ? ' / ' + pet.breed : '' }}</h3>
          <div class="action-group">
            <router-link :to="`/pets/${pet.id}/edit`" class="btn btn-sm">编辑</router-link>
            <button class="btn btn-sm btn-danger" @click="handleDeletePet">删除</button>
          </div>
        </div>
        <div class="info-grid">
          <div><span>年龄</span>{{ pet.age }} 岁</div>
          <div><span>体重</span>{{ pet.weight }} kg</div>
          <div><span>主人</span>{{ pet.ownerName }}</div>
          <div><span>电话</span>{{ pet.ownerPhone || '-' }}</div>
          <div><span>登记时间</span>{{ formatDate(pet.createTime) }}</div>
        </div>
      </div>

      <!-- 病历记录（含文件上传/下载） -->
      <div class="card">
        <div class="card-header">
          <h3>病历记录</h3>
          <button class="btn btn-primary btn-sm" @click="openRecordForm()">新增病历</button>
        </div>

        <div v-if="records.length === 0" class="empty">暂无病历记录</div>

        <div v-for="r in records" :key="r.id" class="record-item">
          <!-- 病历基本信息 -->
          <div class="record-title-row">
            <div>
              <strong>{{ r.title }}</strong>
              <span class="record-meta">{{ r.doctor || '-' }}</span>
              <span class="record-meta">{{ r.recordDate || '-' }}</span>
            </div>
            <button class="btn btn-sm btn-danger" @click="handleDeleteRecord(r.id)">删除</button>
          </div>
          <div v-if="r.diagnosis" class="record-text">诊断: {{ r.diagnosis }}</div>
          <div v-if="r.treatment" class="record-text">治疗: {{ r.treatment }}</div>

          <!-- 关联文件列表 -->
          <div v-if="recordFiles[r.id] && recordFiles[r.id].length" class="file-block">
            <div class="file-block-title">附件 ({{ recordFiles[r.id].length }})</div>
            <div v-for="f in recordFiles[r.id]" :key="f.id" class="file-item">
              <div>
                <div class="file-name">{{ f.fileName }}</div>
                <div class="file-info">{{ formatSize(f.fileSize) }} · {{ formatDate(f.uploadTime) }}</div>
              </div>
              <div class="action-group">
                <button class="btn btn-sm" @click="downloadFile(f)">下载</button>
                <button class="btn btn-sm btn-danger" @click="handleDeleteFile(f.id, r.id)">删除</button>
              </div>
            </div>
          </div>

          <!-- 上传文件按钮 -->
          <div class="file-actions">
            <input
              type="file"
              :ref="el => fileInputs[r.id] = el"
              style="display:none;"
              @change="(e) => handleFileSelect(e, r.id)"
            />
            <button class="btn btn-sm" @click="fileInputs[r.id]?.click()">上传附件</button>
            <span v-if="uploading[r.id]" class="upload-tip">上传中...</span>
          </div>
        </div>
      </div>

      <!-- 疫苗记录 -->
      <div class="card">
        <div class="card-header">
          <h3>疫苗记录</h3>
          <button class="btn btn-primary btn-sm" @click="openVaccineForm()">新增疫苗</button>
        </div>
        <div v-if="vaccines.length === 0" class="empty">暂无疫苗记录</div>
        <table v-else class="table data-table">
          <thead>
            <tr><th>疫苗名称</th><th>接种日期</th><th>下次接种</th><th>备注</th><th>操作</th></tr>
          </thead>
          <tbody>
            <tr v-for="v in vaccines" :key="v.id">
              <td>{{ v.vaccineName }}</td>
              <td>{{ v.vaccinateDate || '-' }}</td>
              <td>{{ v.nextDate || '-' }}</td>
              <td>{{ v.remark || '-' }}</td>
              <td><button class="btn btn-sm btn-danger" @click="handleDeleteVaccine(v.id)">删除</button></td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 预约记录 -->
      <div class="card">
        <div class="card-header">
          <h3>预约记录</h3>
          <button class="btn btn-primary btn-sm" @click="openAppointmentForm()">新增预约</button>
        </div>
        <div v-if="latestAppointment" class="latest-appointment">
          <div>
            <strong>最近预约</strong>
            <span>{{ latestAppointment.reason }}</span>
          </div>
          <div class="reminder-meta">
            <span>{{ latestAppointment.appointmentDate }}</span>
            <span :class="statusClass(latestAppointment.status)">{{ statusLabel(latestAppointment.status) }}</span>
          </div>
        </div>
        <div v-if="appointments.length === 0" class="empty">暂无预约记录</div>
        <table v-else class="table data-table">
          <thead>
            <tr><th>原因</th><th>日期</th><th>状态</th><th>操作</th></tr>
          </thead>
          <tbody>
            <tr v-for="a in appointments" :key="a.id">
              <td>{{ a.reason }}</td>
              <td>{{ a.appointmentDate }}</td>
              <td><span :class="statusClass(a.status)">{{ statusLabel(a.status) }}</span></td>
              <td>
                <div class="action-group">
                  <button v-if="a.status==='PENDING'" class="btn btn-sm btn-success" @click="handleConfirm(a.id)">确认</button>
                  <button v-if="a.status==='PENDING'" class="btn btn-sm" @click="handleCancel(a.id)">取消</button>
                  <button class="btn btn-sm btn-danger" @click="handleDeleteAppointment(a.id)">删除</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </template>

    <!-- ======= 病历弹窗 ======= -->
    <div v-if="showRecordForm" class="modal-overlay" @click.self="showRecordForm=false">
      <div class="modal">
        <h3>新增病历</h3>
        <div class="form-group"><label>标题 *</label><input v-model="recordForm.title" /></div>
        <div class="form-group"><label>诊断</label><input v-model="recordForm.diagnosis" /></div>
        <div class="form-group"><label>治疗方案</label><textarea v-model="recordForm.treatment"></textarea></div>
        <div class="form-row">
          <div class="form-group"><label>医生</label><input v-model="recordForm.doctor" /></div>
          <div class="form-group"><label>就诊日期</label><input v-model="recordForm.recordDate" type="date" /></div>
        </div>
        <div class="form-group">
          <label>附件</label>
          <input type="file" @change="onRecordFormFileChange" />
        </div>
        <div class="modal-actions">
          <button class="btn" @click="showRecordForm=false">取消</button>
          <button class="btn btn-primary" @click="handleCreateRecord" :disabled="!recordForm.title">保存</button>
        </div>
      </div>
    </div>

    <!-- ======= 疫苗弹窗 ======= -->
    <div v-if="showVaccineForm" class="modal-overlay" @click.self="showVaccineForm=false">
      <div class="modal">
        <h3>新增疫苗</h3>
        <div class="form-group"><label>疫苗名称 *</label><input v-model="vaccineForm.vaccineName" /></div>
        <div class="form-row">
          <div class="form-group"><label>接种日期</label><input v-model="vaccineForm.vaccinateDate" type="date" /></div>
          <div class="form-group"><label>下次接种</label><input v-model="vaccineForm.nextDate" type="date" /></div>
        </div>
        <div class="form-group"><label>备注</label><input v-model="vaccineForm.remark" /></div>
        <div class="modal-actions">
          <button class="btn" @click="showVaccineForm=false">取消</button>
          <button class="btn btn-primary" @click="handleCreateVaccine" :disabled="!vaccineForm.vaccineName">保存</button>
        </div>
      </div>
    </div>

    <!-- ======= 预约弹窗 ======= -->
    <div v-if="showAppointmentForm" class="modal-overlay" @click.self="showAppointmentForm=false">
      <div class="modal">
        <h3>新增预约</h3>
        <div class="form-group"><label>预约原因 *</label><input v-model="appointmentForm.reason" /></div>
        <div class="form-row">
          <div class="form-group"><label>预约日期 *</label><input v-model="appointmentForm.appointmentDate" type="date" /></div>
          <div class="form-group"><label>提醒时间</label><input v-model="appointmentForm.remindTime" type="datetime-local" /></div>
        </div>
        <div class="modal-actions">
          <button class="btn" @click="showAppointmentForm=false">取消</button>
          <button class="btn btn-primary" @click="handleCreateAppointment" :disabled="!appointmentForm.reason || !appointmentForm.appointmentDate">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  getPetDetail, deletePet,
  createRecord, deleteRecord,
  createVaccine, deleteVaccine,
  createAppointment, cancelAppointment, confirmAppointment, deleteAppointment,
  uploadFile, getFilesByRecord, getFileDownloadUrl, deleteFile
} from '../api'

const route = useRoute()
const router = useRouter()
const petId = +route.params.id

const pet = ref(null)
const records = ref([])
const vaccines = ref([])
const appointments = ref([])
const loading = ref(true)

const recordFiles = reactive({})  // recordId -> FileEntity[]
const fileInputs = reactive({})   // hidden file input refs
const uploading = reactive({})    // recordId -> boolean

const showRecordForm = ref(false)
const showVaccineForm = ref(false)
const showAppointmentForm = ref(false)
const recordFormFile = ref(null)  // file selected in record create modal

const recordForm = ref({ title:'', diagnosis:'', treatment:'', doctor:'', recordDate:'' })
const vaccineForm = ref({ vaccineName:'', vaccinateDate:'', nextDate:'', remark:'' })
const appointmentForm = ref({ reason:'', appointmentDate:'', remindTime:'' })

const latestAppointment = computed(() => appointments.value.find(a => a.status !== 'CANCELLED') || null)

function formatDate(d) { return d ? d.split('T')[0] : '' }
function formatSize(bytes) {
  if (!bytes) return ''
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024*1024) return (bytes/1024).toFixed(1) + ' KB'
  return (bytes/(1024*1024)).toFixed(1) + ' MB'
}
function statusClass(s) { return 'tag tag-' + (s==='PENDING'?'pending':s==='CONFIRMED'?'confirmed':'cancelled') }
function statusLabel(s) { return s==='PENDING'?'待确认':s==='CONFIRMED'?'已确认':'已取消' }

async function fetchData() {
  loading.value = true
  try {
    const res = await getPetDetail(petId)
    pet.value = res.data.pet
    records.value = res.data.records || []
    vaccines.value = res.data.vaccines || []
    appointments.value = res.data.appointments || []
    // 加载每个病历的文件列表
    for (const r of records.value) {
      await fetchFilesForRecord(r.id)
    }
  } catch(e) { console.error(e) }
  finally { loading.value = false }
}

async function fetchFilesForRecord(recordId) {
  try {
    const res = await getFilesByRecord(recordId)
    recordFiles[recordId] = res.data || []
  } catch(e) { recordFiles[recordId] = [] }
}

function onRecordFormFileChange(e) {
  recordFormFile.value = e.target.files[0] || null
}

function openRecordForm() { recordForm.value = { title:'', diagnosis:'', treatment:'', doctor:'', recordDate:'' }; recordFormFile.value = null; showRecordForm.value = true }
function openVaccineForm() { vaccineForm.value = { vaccineName:'', vaccinateDate:'', nextDate:'', remark:'' }; showVaccineForm.value = true }
function openAppointmentForm() { appointmentForm.value = { reason:'', appointmentDate:'', remindTime:'' }; showAppointmentForm.value = true }

// ---- 病历 ----
async function handleCreateRecord() {
  try {
    const res = await createRecord({ ...recordForm.value, petId })
    const recordId = res.data.id
    // 如果有附件,上传
    if (recordFormFile.value) {
      await uploadFile(recordFormFile.value, recordId)
    }
    showRecordForm.value = false
    fetchData()
  } catch(e) { alert('创建病历失败'); console.error(e) }
}

async function handleDeleteRecord(id) {
  if (!confirm('确认删除该病历？')) return
  try { await deleteRecord(id); fetchData() } catch(e) { alert('删除失败') }
}

// ---- 文件上传/下载 ----
async function handleFileSelect(e, recordId) {
  const file = e.target.files[0]
  if (!file) return
  uploading[recordId] = true
  try {
    await uploadFile(file, recordId)
    await fetchFilesForRecord(recordId)
  } catch(e) { alert('上传失败') }
  finally { uploading[recordId] = false; e.target.value = '' }
}

function downloadFile(f) {
  // 构造下载文件名: 日期_宠物名_病历标题.扩展名
  const record = records.value.find(r => r.id === f.recordId)
  const recordTitle = record ? record.title : '文件'
  const petName = pet.value.name
  const date = (f.uploadTime || '').split('T')[0].replace(/-/g, '')
  const ext = (f.fileName || '').includes('.') ? f.fileName.split('.').pop() : ''
  const downloadName = `${date}_${petName}_${recordTitle}${ext ? '.' + ext : ''}`
  window.open(getFileDownloadUrl(f.id, downloadName), '_blank')
}

async function handleDeleteFile(fileId, recordId) {
  if (!confirm('确认删除该文件？')) return
  try { await deleteFile(fileId); await fetchFilesForRecord(recordId) } catch(e) { alert('删除失败') }
}

// ---- 疫苗 ----
async function handleCreateVaccine() {
  try { await createVaccine({ ...vaccineForm.value, petId }); showVaccineForm.value = false; fetchData() } catch(e) { alert('创建失败') }
}
async function handleDeleteVaccine(id) {
  if (!confirm('确认删除？')) return
  try { await deleteVaccine(id); fetchData() } catch(e) {}
}

// ---- 预约 ----
async function handleCreateAppointment() {
  try {
    await createAppointment({
      ...appointmentForm.value,
      petId,
      remindTime: appointmentForm.value.remindTime ? `${appointmentForm.value.remindTime}:00` : null
    })
    showAppointmentForm.value = false
    fetchData()
  } catch(e) { alert('创建失败') }
}
async function handleCancel(id) { try { await cancelAppointment(id); fetchData() } catch(e) {} }
async function handleConfirm(id) { try { await confirmAppointment(id); fetchData() } catch(e) {} }
async function handleDeleteAppointment(id) { if (!confirm('确认删除？')) return; try { await deleteAppointment(id); fetchData() } catch(e) {} }

// ---- 宠物 ----
async function handleDeletePet() {
  if (!confirm('确认删除该宠物及其所有关联数据？')) return
  try { await deletePet(petId); router.push('/pets') } catch(e) { alert('删除失败') }
}

onMounted(fetchData)
</script>
