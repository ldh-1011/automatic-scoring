<template>
  <BreadcrumbDefault label="Quản lý môn học">
    <subject-filter :departments="departments" @onFilter="handleFilter" />
    <subject-table :paginationParams="{ page, size }" :data="subjects" :total-items="totalItems"
      @page-change="handlePageChange" @add="handleAdd" @edit="handleEdit" />
  </BreadcrumbDefault>

  <subject-modal :open="modalVisible" :is-update="isUpdate" :data-update="dataUpdate" :departments="departments"
    :error-message="errorMessage" @submit="handleSubmit" @close="modalVisible = false" />
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import SubjectFilter from './SubjectFilter.vue'
import SubjectTable from './SubjectTable.vue'
import SubjectModal from './SubjectModal.vue'
import BreadcrumbDefault from '@/components/custom/Div/BreadcrumbDefault.vue'
import type {
  SubjectRequest,
  SubjectResponse,
  DepartmentListResponse,
  CreateUpdateSubjectRequest
} from '@/services/api/admin/subject/subject.api'

import { getAllDepartments, getAllSubjects, createSubject, updateSubject } from '@/services/api/admin/subject/subject.api'

const subjects = ref<SubjectResponse[]>([])
const departments = ref<DepartmentListResponse[]>([])
const page = ref(1)
const size = ref(10)
const totalItems = ref(0)
const filters = ref<SubjectRequest>({ subjectCode: '', subjectName: '', departmentId: null })

const modalVisible = ref(false)
const isUpdate = ref(false)
const dataUpdate = ref<SubjectResponse | null>(null)
const errorMessage = ref<string | null>(null)

// API fetch
const fetchDepartments = async () => {
  try {
    const res = await getAllDepartments()
    departments.value = res.data
  } catch (err) {
    console.error('Lỗi khi load danh sách bộ môn:', err)
  }
}

const fetchSubjects = async () => {
  try {
    const requestPayload: SubjectRequest = {
      ...filters.value,
      page: page.value,
      size: size.value
    }
    const res = await getAllSubjects(requestPayload)
    subjects.value = res.data.data
    totalItems.value = res.data.totalElements
  } catch (err) {
    console.error('Lỗi khi load danh sách môn học:', err)
  }
}

// Filter & pagination
const handleFilter = (payload: SubjectRequest) => {
  filters.value = payload
  page.value = 1
  fetchSubjects()
}

const handlePageChange = ({ page: newPage, pageSize }: { page: number; pageSize: number }) => {
  page.value = newPage
  size.value = pageSize
  fetchSubjects()
}

// Modal actions
const handleAdd = () => {
  dataUpdate.value = null
  isUpdate.value = false
  errorMessage.value = null
  modalVisible.value = true
}

const handleEdit = (record: SubjectResponse) => {
  dataUpdate.value = record
  isUpdate.value = true
  errorMessage.value = null
  modalVisible.value = true
}

// Submit handler
const handleSubmit = async (form: CreateUpdateSubjectRequest) => {
  try {
    errorMessage.value = null
    if (isUpdate.value && dataUpdate.value) {
      await updateSubject(dataUpdate.value.idSj, form)
    } else {
      await createSubject(form)
    }
    modalVisible.value = false
    fetchSubjects()
  } catch (err: any) {
    if (err.response?.status === 400) {
      errorMessage.value = err.response.data?.message || 'Mã môn học đã tồn tại'
    } else {
      console.error(err)
    }
  }
}

onMounted(() => {
  fetchDepartments()
  fetchSubjects()
})
</script>
