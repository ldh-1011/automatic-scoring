<template>
  <ModalCustom :open="props.open" @close="handleCloseModal" :title="props.title" @submit="handleUpload">
    <!-- Upload căn trái -->
    <div class="clearfix text-left">
      <a-upload :file-list="fileList" :before-upload="beforeUpload" @remove="handleRemove" accept=".xls,.xlsx">
        <a-button>
          <upload-outlined></upload-outlined>
          Chọn tệp Excel
        </a-button>
      </a-upload>
    </div>

    <!-- Footer custom -->
    <!-- <template #footer>
      <div class="text-left">
        <a-popconfirm
          title="Bạn có chắc chắn muốn import lớp môn?"
          @confirm="handleUpload"
        >
          <a-button type="primary">Xác nhận</a-button>
        </a-popconfirm>
        <a-button class="ml-2" @click="handleCloseModal">Hủy</a-button>
      </div>
    </template> -->
  </ModalCustom>
</template>

<script setup lang="ts">
import ModalCustom from '@/components/custom/Modal/ModalCustom.vue'
import { ref } from 'vue'
import { UploadOutlined } from '@ant-design/icons-vue'
import type { UploadProps } from 'ant-design-vue'
import { toast } from 'vue3-toastify'
import { localStorageAction } from '@/utils/storage'
import { USER_INFO_STORAGE_KEY } from '@/constants/storagekey'
import {
  fillAllStudent,
  importLog,
  ParamsGetStudent,
  importStudent
} from '@/services/api/admin/student/student.api'

const props = defineProps<{ open: boolean; title: string }>()
const emit = defineEmits(['close', 'fetchAll', 'updateLog', 'fetchHistory'])

const fileList = ref<UploadProps['fileList']>([] as UploadProps['fileList'])

const handleCloseModal = () => {
  fileList.value = []
  emit('close')
}

const handleRemove: UploadProps['onRemove'] = (file) => {
  const index = fileList?.value?.indexOf(file)
  if (index !== undefined && index > -1) {
    const newFileList = fileList?.value?.slice()
    newFileList?.splice(index, 1)
    fileList.value = newFileList
  }
}

const beforeUpload: UploadProps['beforeUpload'] = (file) => {
  fileList.value = [file]
  return false
}

const getFormattedDate = () => {
  return new Date().toLocaleString('vi-VN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const user = localStorageAction.get(USER_INFO_STORAGE_KEY)
const dataImportLog = async () => {
  const res = await importLog()
}

const handleUpload = async () => {
  const formData = new FormData()
  if (Array.isArray(fileList.value)) {
    fileList.value.forEach((file: UploadProps['fileList'][number]) => {
      formData.append('filePath', file as any)
    })
  }

  try {
    const initialData = await fillAllStudent()
    const response = await importStudent(formData)
    const importTime = getFormattedDate()
    const oldLogs = JSON.parse(localStorage.getItem('IMPORT_LOGS') || '[]')
    const updatedData = await fillAllStudent()

    const getLength = (obj: any) =>
      obj && obj.data && Array.isArray(obj.data) ? obj.data.length : 0

    if (response !== 'import thành công') {
      toast.error('Import thất bại')
      const newLogEntry = {
        email: user?.email || 'Chưa xác định',
        date: importTime,
        rolesCodes: user?.rolesNames ? user.rolesNames.join(', ') : 'Chưa xác định'
      }
      const updatedLogs = [newLogEntry, ...oldLogs]
      localStorage.setItem('IMPORT_LOGS', JSON.stringify(updatedLogs))
      emit('updateLog', newLogEntry)
      emit('fetchHistory')
      handleCloseModal()
    } else {
      toast.success('Import thành công')
    }

    await dataImportLog()
    emit('fetchAll')
    handleCloseModal()
  } catch (error) {
    console.error('❌ Lỗi khi Import:', error)
  }
}
</script>

<style scoped>
.ant-btn {
  background-color: var(--selected-header) !important;
  color: var(--selected-text) !important;
  border-color: var(--selected-header) !important;
}

.ant-btn:hover,
.ant-btn:focus {
  background-color: var(--selected-header-hover) !important;
  border-color: var(--selected-header-hover) !important;
}
</style>
