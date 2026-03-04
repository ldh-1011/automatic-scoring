<template>
  <BreadcrumbDefault label="Quản lý học kỳ">
    <template #icon>
      <i class="fa-solid fa-calendar-days" style="margin-right: 8px; color: #183153; font-size: 20px" />
    </template>

    <!-- Bộ lọc -->
    <SemesterFilter :name="filters.semesterName" :range="filters.startEndDateSemester" :blockRange="filters.blockRange"
      @update:name="(val) => { filters.semesterName = val; fetchSemesters(1) }"
      @update:range="(val) => { filters.startEndDateSemester = val; fetchSemesters(1) }"
      @update:blockRange="(val) => { filters.blockRange = val; fetchSemesters(1) }" />

    <!-- Bảng -->
    <SemesterTable :semesters="semesters" :pagination="pagination" :totalPages="totalPages" @edit="openEditSemester"
      @add="openModalAddSemester" @page-change="onPageChange" @change-status="handleChangeStatus" />

    <!-- Modal -->
    <SemesterModal :show="showSemesterModal" :editSemester="editSemester" @close="closeSemesterModal"
      @refresh="handleRefresh" />

    <!-- Loading & Error -->
    <div v-if="loading" class="text-center py-4">Đang tải dữ liệu...</div>
    <div v-if="error" class="text-center text-red-500 py-2">{{ error }}</div>
  </BreadcrumbDefault>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import SemesterModal from './SemesterModal.vue'
import SemesterFilter from './SemesterFilter.vue'
import SemesterTable from './SemesterTable.vue'
import BreadcrumbDefault from '@/components/custom/Div/BreadcrumbDefault.vue'
import { getSemesters, changeStatusSemester } from '@/services/api/admin/semester/semester.api'
import { toast } from 'vue3-toastify'

// Bộ lọc
const filters = reactive({
  semesterName: '',
  startEndDateSemester: [],
  blockRange: []
})

// State danh sách
const semesters = ref([])
const pagination = reactive({
  page: 1,
  size: 10
})
const totalPages = ref(1)
const loading = ref(false)
const error = ref('')

// State modal
const showSemesterModal = ref(false)
const editSemester = ref(null)

// Lấy danh sách học kỳ
async function fetchSemesters(page = 1) {
  loading.value = true
  error.value = ''
  try {
    const params = {
      page: page,
      size: pagination.size,
      semesterName: filters.semesterName || ''
    }

    // Range học kỳ
    if (filters.startEndDateSemester?.length === 2) {
      params.startDateSemester = Math.floor(filters.startEndDateSemester[0]?.valueOf())
      params.endDateSemester = Math.floor(filters.startEndDateSemester[1]?.valueOf())
    }

    // Range Block
    if (filters.blockRange?.length === 2) {
      params.startDateBlock = Math.floor(filters.blockRange[0]?.valueOf())
      params.endDateBlock = Math.floor(filters.blockRange[1]?.valueOf())
    }

    const res = await getSemesters(params)
    semesters.value = (res.data?.data?.content || []).map((item) => ({
      ...item,
      year: item.semesterName?.split(' - ')[1] || item.year || '',
      semesterName: item.semesterName?.split(' - ')[0] || item.semesterName || ''
    }))
    totalPages.value = res.data?.data?.totalPages || 1
    pagination.page = page
  } catch (err) {
    error.value = 'Không thể tải danh sách học kỳ'
    semesters.value = []
  } finally {
    loading.value = false
  }
}

// Mở modal sửa
function openEditSemester(semester) {
  editSemester.value = { ...semester }
  showSemesterModal.value = true
}

// Mở modal thêm
function openModalAddSemester() {
  editSemester.value = null
  showSemesterModal.value = true
}

// Đóng modal
function closeSemesterModal() {
  showSemesterModal.value = false
}

// Đổi trang
function onPageChange({ page, pageSize }) {
  pagination.page = page
  pagination.size = pageSize
  fetchSemesters(page)
}

// Làm mới
function handleRefresh() {
  filters.semesterName = ''
  filters.startEndDateSemester = []
  filters.blockRange = []
  fetchSemesters(1)
}

// Đổi trạng thái
async function handleChangeStatus(semesterId) {
  try {
    await changeStatusSemester(semesterId)
    toast.success('Thay đổi trạng thái thành công!')
    fetchSemesters(pagination.page)
  } catch (e) {
    toast.error('Thay đổi trạng thái thất bại!')
  }
}

onMounted(() => {
  fetchSemesters()
})
</script>

<style scoped>
.table-group-divider>tr>td {
  border-top: 1px solid #dee2e6;
}
</style>
