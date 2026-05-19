<template>
  <div>
    <div class="toolbar">
      <h2>{{ isEdit ? '编辑宠物' : '新增宠物' }}</h2>
    </div>

    <div class="card">
      <form @submit.prevent="handleSubmit">
        <div class="form-row">
          <div class="form-group">
            <label>名称 *</label>
            <input v-model="form.name" />
            <div v-if="errors.name" class="error-msg">{{ errors.name }}</div>
          </div>
          <div class="form-group">
            <label>物种 *</label>
            <select v-model="form.species">
              <option value="">请选择</option>
              <option value="狗">狗</option>
              <option value="猫">猫</option>
              <option value="兔子">兔子</option>
              <option value="仓鼠">仓鼠</option>
              <option value="其他">其他</option>
            </select>
            <div v-if="errors.species" class="error-msg">{{ errors.species }}</div>
          </div>
        </div>
        <div class="form-group">
          <label>品种</label>
          <input v-model="form.breed" placeholder="如: 金毛、英短" />
        </div>
        <div class="form-row">
          <div class="form-group">
            <label>年龄</label>
            <input v-model.number="form.age" type="number" min="0" />
            <div v-if="errors.age" class="error-msg">{{ errors.age }}</div>
          </div>
          <div class="form-group">
            <label>体重 (kg)</label>
            <input v-model.number="form.weight" type="number" step="0.1" min="0" />
            <div v-if="errors.weight" class="error-msg">{{ errors.weight }}</div>
          </div>
        </div>
        <div class="form-row">
          <div class="form-group">
            <label>主人姓名 *</label>
            <input v-model="form.ownerName" />
            <div v-if="errors.ownerName" class="error-msg">{{ errors.ownerName }}</div>
          </div>
          <div class="form-group">
            <label>联系电话</label>
            <input v-model="form.ownerPhone" />
          </div>
        </div>
        <div class="modal-actions">
          <router-link to="/pets" class="btn">取消</router-link>
          <button type="submit" class="btn btn-primary" :disabled="submitting">
            {{ submitting ? '提交中...' : '保存' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getPetById, createPet, updatePet } from '../api'

const route = useRoute()
const router = useRouter()
const isEdit = !!route.params.id
const petId = +route.params.id
const submitting = ref(false)
const form = ref({ name:'', species:'', breed:'', age:null, weight:null, ownerName:'', ownerPhone:'', avatarUrl:null })
const errors = ref({})

function validate() {
  errors.value = {}
  if (!form.value.name) errors.value.name = '请输入名称'
  if (!form.value.species) errors.value.species = '请选择物种'
  if (form.value.age != null && form.value.age <= 0) errors.value.age = '年龄必须大于0'
  if (form.value.weight != null && form.value.weight <= 0) errors.value.weight = '体重大于0'
  if (!form.value.ownerName) errors.value.ownerName = '请输入主人姓名'
  return Object.keys(errors.value).length === 0
}

async function handleSubmit() {
  if (!validate()) return
  submitting.value = true
  try {
    isEdit ? await updatePet(petId, form.value) : await createPet(form.value)
    router.push('/pets')
  } catch(e) {
    alert('保存失败: ' + (e.response?.data?.message || '未知错误'))
  } finally { submitting.value = false }
}

onMounted(async () => {
  if (!isEdit) return
  try {
    const res = await getPetById(petId)
    const p = res.data
    form.value = { name:p.name, species:p.species, breed:p.breed||'', age:p.age, weight:p.weight, ownerName:p.ownerName, ownerPhone:p.ownerPhone||'', avatarUrl:p.avatarUrl }
  } catch(e) { router.push('/pets') }
})
</script>
