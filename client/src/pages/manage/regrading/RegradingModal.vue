<template>
  <a-modal :open="open" :title="title" @cancel="closeModal" @after-close="resetForm" style="top: 20px">
    <template #footer>
      <a-popconfirm title="Bạn có chắc chắn muốn lưu thay đổi?" @confirm="handleSubmit" ok-text="Đồng ý"
        cancel-text="Huỷ">
        <a-button type="primary">Xác nhận</a-button>
      </a-popconfirm>
      <a-button @click="closeModal">Huỷ</a-button>
    </template>

    <a-form :model="feedback" ref="feedbackForm" name="feedbackForm" autocomplete="off" layout="vertical">
      <!-- Câu hỏi cụ thể -->
      <a-form-item label="Câu hỏi cụ thể" name="specificQuestions" :rules="rules.specificQuestions">
        <a-input v-model:value="feedback.specificQuestions" placeholder="Câu 1 , câu 2 ,..." />
      </a-form-item>

      <!-- Điểm mới -->
      <a-form-item label="Điểm mới" name="newScore" :rules="rules.newScore">
        <a-input v-model:value="feedback.newScore" />
      </a-form-item>

      <!-- Ghi chú của giáo viên -->
      <a-form-item label="Ghi chú của giáo viên" name="staffResponse" :rules="rules.staffResponse">
        <a-textarea v-model:value="feedback.staffResponse" :rows="4" style="resize: none;"
          placeholder="Nhập phản hồi..." />
      </a-form-item>
    </a-form>

  </a-modal>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { updateFeedback } from '@/services/api/manage/regrading.api'
import { toast } from 'vue3-toastify'

const props = defineProps<{ open: boolean; feedbackId: string | null; title: string }>()
const emit = defineEmits(['close', 'success'])

const feedback = ref({
  specificQuestions: '',
  newScore: '',
  staffResponse: ''
})
const feedbackForm = ref()

// ⚡ Thêm biến lỗi hiển thị dưới input
const codeError = ref('')
const nameError = ref('')

const rules = {
  specificQuestions: [
    { required: true, message: 'Câu hỏi cụ thể không được để trống!' },
    {
      validator: (_: any, value: string) => {
        if (value && value.trim() === '') {
          return Promise.reject('Câu hỏi không được chỉ chứa khoảng trắng!')
        }
        return Promise.resolve()
      }
    },
    {
      pattern: /^[a-zA-ZÀ-Ỹà-ỹ0-9\s\u00C0-\u1EF9,]*$/,
      message: 'Câu hỏi cụ thể không được chứa ký tự đặc biệt!'
    }
  ],
  newScore: [
    { required: true, message: 'Điểm cập nhật không được để trống!' },
    {
      pattern: /^\d+(\.\d+)?$/,
      message: 'Điểm chỉ được chứa số hoặc số thập phân!'
    },
    {
      validator: (_: any, value: string) => {
        const score = parseFloat(value)
        if (isNaN(score)) {
          return Promise.reject('Điểm phải là số hợp lệ!')
        }
        if (score < 0 || score > 10) {
          return Promise.reject('Điểm phải nằm trong khoảng từ 0 đến 10!')
        }
        return Promise.resolve()
      }
    }
  ],

  staffResponse: [

    {
      pattern: /^[a-zA-ZÀ-Ỹà-ỹ0-9\s\u00C0-\u1EF9]*$/,
      message: 'Phản hồi không được chứa ký tự đặc biệt!'
    }
  ]
}

watch(
  [() => props.open, () => props.feedbackId],
  async ([isOpen, newId]) => {
    if (isOpen && newId) {
    } else if (!newId) {
      resetForm()
    }
  },
  { immediate: true }
)

const closeModal = () => emit('close')

const resetForm = () => {
  feedback.value = {
    specificQuestions: '',
    newScore: '',
    staffResponse: ''
  }
  codeError.value = ''
  nameError.value = ''
  feedbackForm.value?.resetFields()
}

const handleSubmit = async () => {
  try {
    codeError.value = ''
    nameError.value = ''

    await feedbackForm.value.validate()

    const formData = {
      feedbackId: props.feedbackId || '',
      specificQuestions: feedback.value.specificQuestions,
      newScore: Number(feedback.value.newScore),
      staffResponse: feedback.value.staffResponse
    }

    if (props.feedbackId) {
      await updateFeedback(formData, props.feedbackId)
      toast.success('Cập nhật thành công!')
    }
    resetForm()
    closeModal()
    emit('success')
  } catch (error: any) {
    toast.error(props.feedbackId ? 'Cập nhật thất bại' : 'Thêm thất bại')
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
