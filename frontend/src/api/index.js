import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 15000
})

api.interceptors.response.use(
  res => res.data,
  err => Promise.reject(err)
)

// ---- 宠物 ----
export const getPetList = (params) => api.get('/pets', { params })
export const getPetById = (id) => api.get(`/pets/${id}`)
export const getPetDetail = (id) => api.get(`/pets/${id}/detail`)
export const createPet = (data) => api.post('/pets', data)
export const updatePet = (id, data) => api.put(`/pets/${id}`, data)
export const deletePet = (id) => api.delete(`/pets/${id}`)
export const getRecordsByPet = (petId) => api.get(`/pets/${petId}/records`)
export const getVaccinesByPet = (petId) => api.get(`/pets/${petId}/vaccines`)
export const getAppointmentsByPet = (petId) => api.get(`/pets/${petId}/appointments`)

// ---- 病历 ----
export const getRecordById = (id) => api.get(`/records/${id}`)
export const createRecord = (data) => api.post('/records', data)
export const updateRecord = (id, data) => api.put(`/records/${id}`, data)
export const deleteRecord = (id) => api.delete(`/records/${id}`)

// ---- 疫苗 ----
export const getVaccineById = (id) => api.get(`/vaccines/${id}`)
export const createVaccine = (data) => api.post('/vaccines', data)
export const updateVaccine = (id, data) => api.put(`/vaccines/${id}`, data)
export const deleteVaccine = (id) => api.delete(`/vaccines/${id}`)

// ---- 预约 ----
export const getAppointmentList = (params) => api.get('/appointments', { params })
export const getAllAppointments = () => api.get('/appointments/all')
export const getAppointmentReminders = (params) => api.get('/appointments/reminders', { params })
export const getAppointmentById = (id) => api.get(`/appointments/${id}`)
export const createAppointment = (data) => api.post('/appointments', data)
export const cancelAppointment = (id) => api.put(`/appointments/${id}/cancel`)
export const confirmAppointment = (id) => api.put(`/appointments/${id}/confirm`)
export const deleteAppointment = (id) => api.delete(`/appointments/${id}`)

// ---- 文件 ----
export const uploadFile = (file, recordId, onProgress) => {
  const fd = new FormData()
  fd.append('file', file)
  fd.append('recordId', recordId)
  return api.post('/files/upload', fd, {
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress: onProgress
  })
}
export const getFilesByRecord = (recordId) => api.get(`/files/by-record/${recordId}`)
export const getFileDownloadUrl = (id, name) => `/api/files/${id}?name=${encodeURIComponent(name || '')}`
export const getFilePreviewUrl = (id) => `/api/files/${id}?preview=true`
export const deleteFile = (id) => api.delete(`/files/${id}`)
