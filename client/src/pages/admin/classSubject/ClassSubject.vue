<template>
  <BreadcrumbDefault label="Quản lý lớp môn">
    <ClassSubjectFilter v-model:keyword="data.keyword" v-model:facilityName="data.facilityName"
      v-model:status="data.searchStatus" v-model:subjectName="data.subjectName" v-model:subjectCode="data.subjectCode"
      v-model:blockName="data.blockName" v-model:departmentName="data.departmentName" v-model:study="data.study"
      v-model:classSubjectCode="data.classSubjectCode" @reset="getAllDataClassSubjects" />

    <ClassSubjectTable :page="data.page" :size="data.size" :data="data.dataClassSubjects" :totalItems="data.totalItems"
      @page-change="handlePageChange" @add="openAddModal" @view="openViewModal" @delete="deleteClassSubjectById"
      @open-modal-import-class-subject="handleOpenModalImport"
      @download-template-import="handleDownloadClassSubjectExcel" @history="handleOpenModalImportHistory"
      @download="downloadClassSubjectCsv" />

    <ClassSubjectModal :open="data.isModalOpen" :classSubjectId="data.selectedClassSubjectId" :title="modalTitle"
      @close="closeModal" @success="getAllDataClassSubjects" />

    <ImportClassSubjectModal :open="data.isOpenModalImport" title="Import lớp môn" @close="handleCloseModalImport"
      @fetch-all="getAllDataClassSubjects" />

    <a-modal v-model:visible="data.isOpenModalImportHistory" :width="1300" :footer="null" :z-index="9999"
      :wrap-style="{ display: 'flex', alignItems: 'center', justifyContent: 'center' }" :style="{ top: '10px' }"
      @cancel="handleCloseModalImportHistory">
      <HistoryImportModalTable :history="data.history" :paginationParams="{
        page: data.paginationParamsHistory.page,
        size: data.paginationParamsHistory.size
      }" :totalItems="data.totalItemsHistory" @page-change="handlePageChangelog"
        @close="handleCloseModalImportHistory" />
    </a-modal>
  </BreadcrumbDefault>
</template>

<script setup lang="ts">
import {
  deleteClassSubject,
  getAllClassSubject,
  handleDownloadExcel,
  downloadClassSubjectCSV,
  getAllClassSubjectHistory,
  type ClassSubjectResponse,
  type HistoryImport,
  type ParamGetClassSubject
} from '@/services/api/admin/classsubject/ClassSubject.api'
import { debounce } from 'lodash'
import { toast } from 'vue3-toastify'
import { Modal } from 'ant-design-vue'
import { computed, reactive, watch, onMounted } from 'vue'

import BreadcrumbDefault from '@/components/custom/Div/BreadcrumbDefault.vue'
import ClassSubjectFilter from './ClassSubjectFilter.vue'
import ClassSubjectTable from './ClassSubjectTable.vue'
import ClassSubjectModal from './ClassSubjectModal.vue'
import ImportClassSubjectModal from './ImpostClassSubject.vue'
import HistoryImportModalTable from '../HistoryImportModalTable.vue'

const data = reactive<{
  page: number
  size: number
  totalItems: number
  dataClassSubjects: ClassSubjectResponse[]
  isModalOpen: boolean
  isOpenModalImport: boolean
  isOpenModalImportHistory: boolean
  selectedClassSubjectId: string | null
  history: HistoryImport[]
  paginationParamsHistory: { page: number; size: number }
  totalItemsHistory: number

  // Filter fields
  keyword: string
  facilityName: string
  searchStatus: string
  subjectName: string
  subjectCode: string
  blockName: string
  departmentName: string
  study: string
  classSubjectCode: string
}>({
  page: 1,
  size: 10,
  totalItems: 0,
  dataClassSubjects: [],
  isModalOpen: false,
  isOpenModalImport: false,
  isOpenModalImportHistory: false,
  selectedClassSubjectId: null,
  history: [],
  paginationParamsHistory: { page: 1, size: 10 },
  totalItemsHistory: 0,

  // Filters
  keyword: '',
  facilityName: '',
  searchStatus: '',
  subjectName: '',
  subjectCode: '',
  blockName: '',
  departmentName: '',
  study: '',
  classSubjectCode: ''
})

const modalTitle = computed(() =>
  data.selectedClassSubjectId ? 'Cập nhật lớp môn' : 'Thêm lớp môn học'
)

const openAddModal = () => {
  data.selectedClassSubjectId = null
  data.isModalOpen = true
}

const openViewModal = (id: string) => {
  data.selectedClassSubjectId = id
  data.isModalOpen = true
}

const closeModal = () => {
  data.isModalOpen = false
}

const handleOpenModalImport = () => {
  data.isOpenModalImport = true
}

const handleCloseModalImport = () => {
  data.isOpenModalImport = false
}

const handleOpenModalImportHistory = () => {
  data.isOpenModalImportHistory = true
}

const handleCloseModalImportHistory = () => {
  data.isOpenModalImportHistory = false
}

const getAllDataClassSubjects = async () => {
  try {
    const params: ParamGetClassSubject = {
      page: data.page,
      size: data.size
    }

    if (data.keyword) params.keyword = data.keyword
    if (data.facilityName) params.facilityName = data.facilityName
    if (data.subjectCode) params.subjectCode = data.subjectCode
    if (data.blockName) params.blockName = data.blockName
    if (data.departmentName) params.departmentName = data.departmentName
    if (data.study) params.study = data.study
    if (data.classSubjectCode) params.classSubjectCode = data.classSubjectCode

    const res = await getAllClassSubject(params)
    data.dataClassSubjects = res.data.data || []
    data.totalItems = res.data.totalElements
  } catch (error) {
    console.error('Lỗi tải lớp môn:', error)
  }
}

const debouncedFetchClassSubjects = debounce(getAllDataClassSubjects, 300)

const handlePageChange = ({ page, pageSize }: { page: number; pageSize?: number }) => {
  data.page = page
  if (pageSize) data.size = pageSize
  getAllDataClassSubjects()
}

const deleteClassSubjectById = (id: string) => {
  Modal.confirm({
    title: 'Xác nhận xóa lớp môn',
    content: 'Bạn có chắc chắn muốn xóa lớp môn này không?',
    okText: 'Xóa',
    cancelText: 'Hủy',
    okType: 'danger',
    async onOk() {
      try {
        const res = await deleteClassSubject(id)
        toast.success(res.message)
        getAllDataClassSubjects()
      } catch (err) {
        toast.error('Xóa thất bại')
      }
    }
  })
}

const fetchHistory = async () => {
  try {
    const res = (await getAllClassSubjectHistory(
      data.paginationParamsHistory.page,
      data.paginationParamsHistory.size
    )) as any
    console.log('===> HISTORY RESPONSE', res) // ⬅️ Thêm dòng này

    data.history = res.data || []
    data.totalItemsHistory = res.totalElements || 0
  } catch (error) {
    console.error('Lỗi tải lịch sử import:', error)
  }
}

const handleDownloadClassSubjectExcel = async () => {
  try {
    const res = await handleDownloadExcel()
    const blob = new Blob([res], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = 'template_import_class_subject.xlsx'
    link.click()
    URL.revokeObjectURL(url)
    toast.success('Tải thành công')
  } catch (err) {
    toast.error('Tải thất bại')
  }
}

const downloadClassSubjectCsv = async () => {
  try {
    const res = await downloadClassSubjectCSV()
    const blob = new Blob([res], { type: 'text/csv' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = 'class_subjects.csv'
    link.click()
    URL.revokeObjectURL(url)
    toast.success('Export CSV thành công')
  } catch (err) {
    toast.error('Export CSV thất bại')
  }
}

const handlePageChangelog = ({ page, pageSize }: { page: number; pageSize: number }) => {
  data.paginationParamsHistory.page = page
  data.paginationParamsHistory.size = pageSize
  fetchHistory()
}

onMounted(() => {
  getAllDataClassSubjects()
  fetchHistory()
})

watch(
  () => [
    data.keyword,
    data.searchStatus,
    data.facilityName,
    data.subjectCode,
    data.blockName,
    data.departmentName,
    data.study,
    data.classSubjectCode
  ],
  () => {
    data.page = 1
    debouncedFetchClassSubjects()
  }
)
</script>