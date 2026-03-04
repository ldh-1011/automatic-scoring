<template>
  <ModalCustom :open="props.open" @close="handleCloseModal" :title="props.title" @submit="handleUpload">
    <div class="clearfix">
      <a-upload :file-list="fileList" :before-upload="beforeUpload" @remove="handleRemove" accept=".xls,.xlsx">
        <a-button>
          <UploadOutlined /> Chọn tệp Excel
        </a-button>
      </a-upload>
    </div>
  </ModalCustom>
</template>

<script setup lang="ts">
import ModalCustom from '@/components/custom/Modal/ModalCustom.vue'
import { ref } from 'vue'
import { UploadOutlined } from '@ant-design/icons-vue'
import type { UploadFile, UploadProps } from 'ant-design-vue'
import { toast } from 'vue3-toastify'
import { importClassSubject } from '@/services/api/admin/classsubject/ClassSubject.api'

// Props & Emits
const props = defineProps<{ open: boolean; title: string }>()
const emit = defineEmits(['close', 'fetchAll'])

const fileList = ref<UploadFile[]>([])

const handleCloseModal = () => {
  fileList.value = []
  emit('close')
}

const handleRemove: UploadProps['onRemove'] = (file) => {
  fileList.value = fileList.value.filter((f) => f.uid !== file.uid)
}

const beforeUpload: UploadProps['beforeUpload'] = (file) => {
  fileList.value = [file]
  return false // Ngăn upload tự động
}

const handleUpload = async () => {
  if (!fileList.value.length) {
    toast.warning('Vui lòng chọn tệp Excel để import')
    return
  }

  const formData = new FormData()
  formData.append('file', fileList.value[0] as any)

  try {
    const response = await importClassSubject(formData)

    if (typeof response === 'string') {
      if (response.includes('✅')) {
        toast.success(response)
        handleCloseModal()
        emit('fetchAll')
      } else {
        toast.error(response || 'Import thất bại hoặc không có dữ liệu mới')
      }
    } else {
      toast.error('Phản hồi không hợp lệ từ máy chủ.')
    }
  } catch (error) {
    console.error(error)
    toast.error('Import thất bại. Vui lòng kiểm tra lại tệp Excel hoặc kết nối mạng.')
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