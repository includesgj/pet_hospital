<template>
  <div>
    <div class="toolbar">
      <h2>疫苗管理</h2>
      <button class="btn btn-primary" @click="openForm()">新增疫苗</button>
    </div>

    <div class="card" style="padding:12px 20px;">
      <div class="form-group" style="margin-bottom:0;">
        <label>选择宠物</label>
        <select v-model="selectedPetId" @change="fetchVaccines">
          <option value="">-- 请选择宠物 --</option>
          <option v-for="p in pets" :key="p.id" :value="p.id">{{ p.name }} ({{ p.species }})</option>
        </select>
      </div>
    </div>

    <div v-if="!selectedPetId" class="card empty">请先选择宠物</div>
    <div v-else-if="loading" class="loading"><div class="spinner"></div></div>
    <div v-else-if="vaccines.length === 0" class="card empty">该宠物暂无疫苗记录</div>

    <table v-else class="table card">
      <thead>
        <tr><th>疫苗名称</th><th>接种日期</th><th>下次接种</th><th>备注</th><th>操作</th></tr>
      </thead>
      <tbody>
        <tr v-for="v in vaccines" :key="v.id">
          <td>{{ v.vaccineName }}</td>
          <td>{{ v.vaccinateDate || '-' }}</td>
          <td>{{ v.nextDate || '-' }}</td>
          <td>{{ v.remark || '-' }}</td>
          <td><button class="btn btn-sm btn-danger" @click="handleDelete(v.id)">删除</button></td>
        </tr>
      </tbody>
    </table>

    <!-- 弹窗 -->
    <div v-if="showForm" class="modal-overlay" @click.self="showForm=false">
      <div class="modal">
        <h3>新增疫苗记录</h3>
        <div class="form-group">
          <label>选择宠物 *</label>
          <select v-model="form.petId">
            <option value="">-- 请选择 --</option>
            <option v-for="p in pets" :key="p.id" :value="p.id">{{ p.name }}</option>
          </select>
        </div>
        <div class="form-group"><label>疫苗名称 *</label><input v-model="form.vaccineName" /></div>
        <div class="form-row">
          <div class="form-group"><label>接种日期</label><input v-model="form.vaccinateDate" type="date" /></div>
          <div class="form-group"><label>下次接种</label><input v-model="form.nextDate" type="date" /></div>
        </div>
        <div class="form-group"><label>备注</label><input v-model="form.remark" /></div>
        <div class="modal-actions">
          <button class="btn" @click="showForm=false">取消</button>
          <button class="btn btn-primary" @click="handleCreate" :disabled="!form.petId||!form.vaccineName">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPetList, getVaccinesByPet, createVaccine, deleteVaccine } from '../api'

const pets = ref([])
const vaccines = ref([])
const selectedPetId = ref('')
const loading = ref(false)
const showForm = ref(false)
const form = ref({ petId:'', vaccineName:'', vaccinateDate:'', nextDate:'', remark:'' })

async function fetchPets() {
  try { const res = await getPetList({page:1,size:100}); pets.value = res.data || [] } catch(e) {}
}

async function fetchVaccines() {
  if (!selectedPetId.value) return
  loading.value = true
  try { const res = await getVaccinesByPet(selectedPetId.value); vaccines.value = res.data || [] } catch(e) {}
  finally { loading.value = false }
}

function openForm() { form.value = { petId:'', vaccineName:'', vaccinateDate:'', nextDate:'', remark:'' }; showForm.value = true }

async function handleCreate() {
  try {
    await createVaccine(form.value)
    showForm.value = false
    if (form.value.petId) { selectedPetId.value = form.value.petId; fetchVaccines() }
  } catch(e) { alert('创建失败') }
}

async function handleDelete(id) {
  if (!confirm('确认删除？')) return
  try { await deleteVaccine(id); fetchVaccines() } catch(e) {}
}

onMounted(fetchPets)
</script>
