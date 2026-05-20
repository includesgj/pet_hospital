<template>
  <div>
    <div class="toolbar page-title">
      <div>
        <h2>宠物管理</h2>
        <p>维护宠物资料和主人联系方式</p>
      </div>
      <router-link to="/pets/new" class="btn btn-primary">新增宠物</router-link>
    </div>

    <div class="card filter-card">
      <div class="form-row compact-row">
        <div class="form-group">
          <label>宠物名称</label>
          <input v-model="searchName" placeholder="搜索宠物名称" @keyup.enter="doSearch" />
        </div>
        <div class="form-group">
          <label>物种</label>
          <select v-model="searchSpecies" @change="doSearch">
            <option value="">全部物种</option>
            <option value="狗">狗</option>
            <option value="猫">猫</option>
            <option value="兔子">兔子</option>
            <option value="仓鼠">仓鼠</option>
            <option value="其他">其他</option>
          </select>
        </div>
      </div>
    </div>

    <div v-if="loading" class="loading"><div class="spinner"></div></div>

    <div v-else-if="pets.length === 0" class="card empty">暂无宠物数据</div>

    <table v-else class="table card data-table">
      <thead>
        <tr>
          <th>名称</th>
          <th>物种</th>
          <th>品种</th>
          <th>年龄</th>
          <th>体重</th>
          <th>主人</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="pet in pets" :key="pet.id">
          <td>
            <router-link :to="`/pets/${pet.id}`" class="pet-name-link">
              {{ pet.name }}
            </router-link>
          </td>
          <td>{{ pet.species }}</td>
          <td>{{ pet.breed || '-' }}</td>
          <td>{{ pet.age }} 岁</td>
          <td>{{ pet.weight }} kg</td>
          <td>{{ pet.ownerName }}</td>
          <td>
            <div class="action-group">
              <router-link :to="`/pets/${pet.id}/edit`" class="btn btn-sm">编辑</router-link>
              <button class="btn btn-sm btn-danger" @click="handleDelete(pet.id)">删除</button>
            </div>
          </td>
        </tr>
      </tbody>
    </table>

    <div v-if="!isSearching && totalPages > 1" class="pagination">
      <button :disabled="page <= 1" @click="changePage(page-1)">上一页</button>
      <button v-for="p in displayPages" :key="p" :class="{active:p===page}" @click="changePage(p)">{{ p }}</button>
      <button :disabled="page >= totalPages" @click="changePage(page+1)">下一页</button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getPetList, deletePet } from '../api'

const pets = ref([])
const loading = ref(true)
const page = ref(1)
const size = 10
const total = ref(0)
const searchName = ref('')
const searchSpecies = ref('')
const isSearching = ref(false)

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / size)))
const displayPages = computed(() => {
  const p = []
  const max = totalPages.value
  if (max <= 7) { for (let i=1;i<=max;i++) p.push(i) }
  else {
    let s = Math.max(1, page.value - 3)
    let e = Math.min(max, s + 6)
    if (e - s < 6) s = Math.max(1, e - 6)
    for (let i=s;i<=e;i++) p.push(i)
  }
  return p
})

async function fetchData() {
  loading.value = true
  try {
    const params = isSearching.value
      ? { name: searchName.value || undefined, species: searchSpecies.value || undefined }
      : { page: page.value, size }
    const res = await getPetList(params)
    const list = res.data || []
    pets.value = list
    if (!isSearching.value && list.length === size) total.value = (page.value + 1) * size
    else if (!isSearching.value && list.length < size) total.value = (page.value - 1) * size + list.length
  } catch(e) { console.error(e) }
  finally { loading.value = false }
}

function doSearch() {
  isSearching.value = !!(searchName.value || searchSpecies.value)
  page.value = 1
  fetchData()
}

function changePage(p) { page.value = p; isSearching.value = false; fetchData() }

async function handleDelete(id) {
  if (!confirm('确认删除该宠物？')) return
  try { await deletePet(id); fetchData() } catch(e) { alert('删除失败') }
}

onMounted(fetchData)
</script>
