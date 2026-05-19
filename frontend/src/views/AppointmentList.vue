<template>
  <div>
    <div class="toolbar">
      <h2>预约管理</h2>
      <button class="btn btn-primary" @click="openForm()">新增预约</button>
    </div>

    <div class="card" style="padding:12px 20px;">
      <div class="form-row" style="margin-bottom:0;">
        <div class="form-group" style="margin-bottom:0;">
          <label>按宠物筛选</label>
          <select v-model="filterPetId" @change="fetchAppointments">
            <option value="">全部</option>
            <option v-for="p in pets" :key="p.id" :value="p.id">{{ p.name }}</option>
          </select>
        </div>
        <div class="form-group" style="margin-bottom:0;">
          <label>按日期筛选</label>
          <input v-model="filterDate" type="date" @change="fetchAppointments" />
        </div>
      </div>
    </div>

    <div v-if="loading" class="loading"><div class="spinner"></div></div>
    <div v-else-if="appointments.length === 0" class="card empty">暂无预约记录</div>

    <table v-else class="table card">
      <thead>
        <tr><th>宠物ID</th><th>原因</th><th>日期</th><th>状态</th><th>操作</th></tr>
      </thead>
      <tbody>
        <tr v-for="a in appointments" :key="a.id">
          <td>{{ a.petId }}</td>
          <td>{{ a.reason }}</td>
          <td>{{ a.appointmentDate }}</td>
          <td><span :class="statusClass(a.status)">{{ statusLabel(a.status) }}</span></td>
          <td style="display:flex;gap:4px;">
            <button v-if="a.status==='PENDING'" class="btn btn-sm btn-success" @click="handleConfirm(a.id)">确认</button>
            <button v-if="a.status==='PENDING'" class="btn btn-sm" @click="handleCancel(a.id)">取消</button>
            <button class="btn btn-sm btn-danger" @click="handleDelete(a.id)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 弹窗 -->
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
        <div class="form-group"><label>预约原因 *</label><input v-model="form.reason" /></div>
        <div class="form-group"><label>预约日期 *</label><input v-model="form.appointmentDate" type="date" /></div>
        <div class="modal-actions">
          <button class="btn" @click="showForm=false">取消</button>
          <button class="btn btn-primary" @click="handleCreate" :disabled="!form.petId||!form.reason||!form.appointmentDate">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPetList, getAppointmentList, createAppointment, cancelAppointment, confirmAppointment, deleteAppointment } from '../api'

const pets = ref([])
const appointments = ref([])
const loading = ref(false)
const showForm = ref(false)
const filterPetId = ref('')
const filterDate = ref('')
const form = ref({ petId:'', reason:'', appointmentDate:'' })

function statusClass(s) { return 'tag tag-'+(s==='PENDING'?'pending':s==='CONFIRMED'?'confirmed':'cancelled') }
function statusLabel(s) { return s==='PENDING'?'待确认':s==='CONFIRMED'?'已确认':'已取消' }

async function fetchPets() {
  try { const res = await getPetList({page:1,size:100}); pets.value = res.data || [] } catch(e) {}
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

function openForm() { form.value = { petId:'', reason:'', appointmentDate:'' }; showForm.value = true }

async function handleCreate() {
  try { await createAppointment(form.value); showForm.value = false; fetchAppointments() } catch(e) { alert('创建失败') }
}
async function handleCancel(id) { try { await cancelAppointment(id); fetchAppointments() } catch(e) {} }
async function handleConfirm(id) { try { await confirmAppointment(id); fetchAppointments() } catch(e) {} }
async function handleDelete(id) { if (!confirm('确认删除？')) return; try { await deleteAppointment(id); fetchAppointments() } catch(e) {} }

onMounted(fetchPets)
</script>
