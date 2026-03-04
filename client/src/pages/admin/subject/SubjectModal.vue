<template>
  <a-modal :open="open" :title="isUpdate ? 'Cập nhật môn học' : 'Thêm môn học'" @ok="handleOk" @cancel="$emit('close')"
    ok-text="Lưu" cancel-text="Hủy">
    <a-form layout="vertical" :model="form" :rules="rules" ref="formRef">
      <a-form-item label="Mã môn học" name="subjectCode">
        <a-input v-model:value="form.subjectCode" placeholder="Nhập mã môn học" />
        <a-typography-text type="danger" v-if="errorMessage">{{ errorMessage }}</a-typography-text>
      </a-form-item>

      <a-form-item label="Tên môn học" name="subjectName">
        <a-input v-model:value="form.subjectName" placeholder="Nhập tên môn học" />
      </a-form-item>

      <a-form-item label="Bộ môn" name="departmentId">
        <a-select v-model:value="form.departmentId" placeholder="Chọn bộ môn" allowClear>
          <a-select-option v-for="dept in departments" :key="dept.departmentId" :value="dept.departmentId">
            {{ dept.departmentName }}
          </a-select-option>
        </a-select>
      </a-form-item>

      <a-form-item label="Ngày bắt đầu" name="startDate">
        <a-date-picker v-model:value="form.startDate" placeholder="Chọn ngày bắt đầu" format="YYYY-MM-DD"
          style="width: 100%" />
      </a-form-item>
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import dayjs from 'dayjs'
import type {
  CreateUpdateSubjectRequest,
  DepartmentListResponse,
  SubjectResponse
} from '@/services/api/admin/subject/subject.api'

const emit = defineEmits<{
  (e: 'submit', payload: CreateUpdateSubjectRequest): void
  (e: 'close'): void
}>()

const props = defineProps<{
  open: boolean
  isUpdate: boolean
  dataUpdate: SubjectResponse | null
  departments: DepartmentListResponse[]
  errorMessage?: string | null
}>()

interface SubjectFormData {
  subjectCode: string
  subjectName: string
  departmentId: string | undefined
  startDate: dayjs.Dayjs | null
}

const form = ref<SubjectFormData>({
  subjectCode: '',
  subjectName: '',
  departmentId: undefined,
  startDate: null
})

const formRef = ref()
const rules = {
  subjectCode: [
    { required: true, message: 'Vui lòng nhập mã môn học', trigger: ['blur', 'change'] },
    { min: 3, max: 50, message: 'Mã môn học phải từ 3 - 50 ký tự!', trigger: ['blur', 'change'] },
    { pattern: /^[a-zA-Z0-9]+$/, message: 'Mã môn học không được chứa ký tự đặc biệt!', trigger: ['blur', 'change'] }
  ],
  subjectName: [
    { required: true, message: 'Vui lòng nhập tên môn học', trigger: ['blur', 'change'] },
    { min: 3, max: 50, message: 'Tên môn học phải từ 3 - 50 ký tự!', trigger: ['blur', 'change'] },
    {
      pattern: /^[a-zA-ZÀ-Ỹà-ỹ0-9\s\u00C0-\u1EF9]+$/,
      message: 'Tên môn học không được chứa ký tự đặc biệt!', trigger: ['blur', 'change']
    }
  ],
  departmentId: [{ required: true, message: 'Vui lòng chọn bộ môn', trigger: ['blur', 'change'] }],
  startDate: [{ required: true, message: 'Vui lòng chọn ngày bắt đầu', trigger: ['blur', 'change'] }]
}

const resetForm = () => {
  form.value = {
    subjectCode: '',
    subjectName: '',
    departmentId: undefined,
    startDate: null
  }
  formRef.value?.resetFields()
}

// watch dataUpdate để load form khi chỉnh sửa
watch(
  () => props.open,
  (newVal) => {
    if (newVal && props.isUpdate && props.dataUpdate) {
      form.value.subjectCode = props.dataUpdate.subjectCode
      form.value.subjectName = props.dataUpdate.subjectName
      form.value.departmentId = props.dataUpdate.departmentCode
      form.value.startDate = dayjs(props.dataUpdate.createdTime)
    } else {
      resetForm()
    }
  },
  { immediate: true }
)

const handleOk = () => {
  formRef.value
    ?.validate()
    .then(() => {
      emit('submit', {
        ...form.value,
        startDate: form.value.startDate ? form.value.startDate.valueOf() : null
      })
    })
    .catch(() => { })
}
</script>
