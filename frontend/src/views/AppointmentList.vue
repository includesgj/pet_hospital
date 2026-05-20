<template>
  <div>
    <div class="toolbar page-title">
      <div>
        <h2>预约管理</h2>
        <p>查看近期安排，及时处理待确认预约</p>
      </div>
      <button class="btn btn-primary" @click="openForm()">新增预约</button>
    </div>

    <div class="reminder-card card">
      <div class="card-header soft-header">
        <div>
          <h3>近 7 天预约提醒</h3>
          <p>不包含已取消预约</p>
        </div>
        <span class="tag tag-info">{{ reminders.length }} 条</span>
      </div>
      <div v-if="reminders.length === 0" class="empty compact-empty">暂无临近预约</div>
      <div v-else class="reminder-list">
        <div v-for="item in reminders" :key="item.id" class="reminder-item">
          <div>
            <strong>{{ petLabel(item) }}</strong>
            <span>{{ item.reason }}</span>
          </div>
          <div class="reminder-meta">
            <span>{{ item.appointmentDate }}</span>
            <span :class="statusClass(item.status)">{{ statusLabel(item.status) }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="card filter-card">
      <div class="form-row compact-row">
        <div class="form-group">
          <label>按宠物筛选</label>
          <select v-model="filterPetId" @change="fetchAppointments">
            <option value="">全部宠物</option>
            <option v-for="p in pets" :key="p.id" :value="p.id">{{ p.name }}</option>
          </select>
        </div>
        <div class="form-group">
          <label>按日期筛选</label>
          <input v-model="filterDate" type="date" @change="fetchAppointments" />
        </div>
        <div class="form-group">
          <label>预约状态</label>
          <select v-model="filterStatus">
            <option value="">全部状态</option>
            <option value="PENDING">待确认</option>
            <option value="CONFIRMED">已确认</option>
            <option value="CANCELLED">已取消</option>
          </select>
        </div>
      </div>
    </div>

    <div v-if="loading" class="loading"><div class="spinner"></div></div>
    <div v-else-if="filteredAppointments.length === 0" class="card empty">暂无预约记录</div>

    <table v-else class="table card data-table">
      <thead>
        <tr><th>宠物</th><th>原因</th><th>预约日期</th><th>提醒时间</th><th>状态</th><th>操作</th></tr>
      </thead>
      <tbody>
        <tr v-for="a in filteredAppointments" :key="a.id">
          <td>{{ petLabel(a) }}</td>
          <td>{{ a.reason }}</td>
          <td>{{ a.appointmentDate }}</td>
          <td>{{ formatDateTime(a.remindTime) || '-' }}</td>
          <td><span :class="statusClass(a.status)">{{ statusLabel(a.status) }}</span></td>
          <td>
            <div class="action-group">
              <button v-if="a.status==='PENDING'" class="btn btn-sm btn-success" @click="handleConfirm(a.id)">确认</button>
              <button v-if="a.status==='PENDING'" class="btn btn-sm" @click="handleCancel(a.id)">取消</button>
              <button class="btn btn-sm btn-danger" @click="handleDelete(a.id)">删除</button>
            </div>
          </td>
        </tr>
      </tbody>
    </table>

    <div v-if="showForm" class="modal-overlay" @click.self="showForm=false">
      <div class="modal">
        <h3>新增预约</h3>
        <div class="form-group">
          <label>选择宠物 *</label>
          <select v-model="form.petId">
            <option value="">-- 请选择 --</option>
            <option v-for="p in pets" :key="p.id" :value="p.id">{{ p.name }}</option>
          </select>
        </div>
        <div class="form-group"><label>预约原因 *</label><input v-model="form.reason" placeholder="例如：复查、体检、疫苗接种" /></div>
        <div class="form-row">
          <div class="form-group"><label>预约日期 *</label><input v-model="form.appointmentDate" type="date" /></div>
          <div class="form-group"><label>提醒时间</label><input v-model="form.remindTime" type="datetime-local" /></div>
        </div>
        <div class="modal-actions">
          <button class="btn" @click="showForm=false">取消</button>
          <button class="btn btn-primary" @click="handleCreate" :disabled="!form.petId||!form.reason||!form.appointmentDate">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { getPetList, getAppointmentList, getAppointmentReminders, createAppointment, cancelAppointment, confirmAppointment, deleteAppointment } from '../api'

const pets = ref([])
const appointments = ref([])
const reminders = ref([])
const loading = ref(false)
const showForm = ref(false)
const filterPetId = ref('')
const filterDate = ref('')
const filterStatus = ref('')
const form = ref({ petId:'', reason:'', appointmentDate:'', remindTime:'' })

const filteredAppointments = computed(() => {
  if (!filterStatus.value) return appointments.value
  return appointments.value.filter(a => a.status === filterStatus.value)
})

function statusClass(s) { return 'tag tag-'+(s==='PENDING'?'pending':s==='CONFIRMED'?'confirmed':'cancelled') }
function statusLabel(s) { return s==='PENDING'?'待确认':s==='CONFIRMED'?'已确认':'已取消' }
function petLabel(a) { return a.petName || pets.value.find(p => p.id === Number(a.petId))?.name || `#${a.petId}` }
function formatDateTime(v) { return v ? v.replace('T', ' ').slice(0, 16) : '' }

function toRequestTime(v) {
  return v ? `${v}:00` : null
}

async function fetchPets() {
  try { const res = await getPetList({page:1,size:100}); pets.value = res.data || [] } catch(e) {}
}

async function fetchReminders() {
  try {
    const res = await getAppointmentReminders({ days: 7 })
    reminders.value = res.data || []
  } catch(e) { reminders.value = [] }
}

async function fetchAppointments() {
  loading.value = true
  try {
    const params = {}
    if (filterDate.value) params.date = filterDate.value
    if (filterPetId.value) params.petId = filterPetId.value
    const res = await getAppointmentList(params)
    appointments.value = res.data || []
  } catch(e) { console.error(e) }
  finally { loading.value = false }
}

function openForm() { form.value = { petId:'', reason:'', appointmentDate:'', remindTime:'' }; showForm.value = true }

async function handleCreate() {
  try {
    await createAppointment({ ...form.value, remindTime: toRequestTime(form.value.remindTime) })
    showForm.value = false
    await fetchAppointments()
    await fetchReminders()
  } catch(e) { alert('创建失败') }
}
async function handleCancel(id) { try { await cancelAppointment(id); await fetchAppointments(); await fetchReminders() } catch(e) {} }
async function handleConfirm(id) { try { await confirmAppointment(id); await fetchAppointments(); await fetchReminders() } catch(e) { alert(e.response?.data?.message || '确认失败') } }
async function handleDelete(id) { if (!confirm('确认删除？')) return; try { await deleteAppointment(id); await fetchAppointments(); await fetchReminders() } catch(e) {} }

onMounted(async () => {
  await fetchPets()
  await Promise.all([fetchAppointments(), fetchReminders()])
})
</script>
