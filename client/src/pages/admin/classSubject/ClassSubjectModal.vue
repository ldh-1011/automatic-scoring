<template>
  <a-modal :open="open" :title="title" @cancel="closeModal" style="top: 20px" width="700px">
    <template #footer>
      <a-popconfirm title="Bạn có chắc chắn muốn lưu thay đổi?" @confirm="handleSubmit" ok-text="Đồng ý"
        cancel-text="Huỷ">
        <a-button type="primary">Lưu</a-button>
      </a-popconfirm>
      <a-button @click="closeModal">Đóng</a-button>
    </template>

    <a-form :model="form" ref="formRef" layout="vertical">
      <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
        <!-- Kỳ học -->
        <a-form-item label="Kỳ học" name="semester" :rules="rules.semester">
          <a-select v-model:value="form.semester" placeholder="Chọn kỳ học" allow-clear @change="checkConditions">
            <a-select-option v-for="item in semesterOptions" :key="item" :value="item">
              {{ getSemesterName(item) }}
            </a-select-option>
          </a-select>
        </a-form-item>

        <!-- Năm học -->
        <a-form-item label="Năm học" name="year" :rules="rules.year">
          <a-input v-model:value="form.year" placeholder="VD: 2025" @change="checkConditions" />
        </a-form-item>

        <!-- Chỉ hiện nếu hợp lệ -->
        <template v-if="showAdditionalFields">
          <!-- Block -->
          <a-form-item label="Block" name="block" :rules="rules.block">
            <a-select v-model:value="form.block" placeholder="Chọn block" allow-clear>
              <a-select-option v-for="item in blockOptions" :key="item.blockId" :value="item.blockId">
                {{ item.blockName }} ({{ item.year }} - {{ getSemesterName(item.semesterName) }})
              </a-select-option>
            </a-select>
          </a-form-item>

          <!-- Giảng viên -->
          <a-form-item label="Mã giảng viên" name="teacherCode" :rules="rules.teacherCode">
            <a-input v-model:value="form.teacherCode" />
          </a-form-item>

          <!-- Môn học -->
          <a-form-item label="Môn học" name="subjectCode" :rules="rules.subjectCode">
            <a-select v-model:value="form.subjectCode" placeholder="Chọn môn học" allow-clear>
              <a-select-option v-for="item in subjectOptions" :key="item.subjectCode" :value="item.subjectCode">
                {{ item.subjectCode }} - {{ item.name }}
              </a-select-option>
            </a-select>
          </a-form-item>

          <!-- Ca học -->
          <a-form-item label="Ca học" name="shift" :rules="rules.shift">
            <a-select v-model:value="form.shift" placeholder="Chọn ca học" allow-clear>
              <a-select-option v-for="i in 6" :key="'CA' + i" :value="'CA' + i">
                Ca {{ i }}
              </a-select-option>
            </a-select>
          </a-form-item>

          <!-- Ngày học -->
          <a-form-item label="Ngày học" name="day" :rules="rules.day">
            <a-date-picker v-model:value="form.day" style="width: 100%" />
          </a-form-item>

          <!-- Cơ sở -->
          <a-form-item label="Cơ sở" name="facility" :rules="rules.facility">
            <a-select v-model:value="form.facility" placeholder="Chọn cơ sở" allow-clear>
              <a-select-option v-for="item in facilityOptions" :key="item.id" :value="item.id">
                {{ item.name }}
              </a-select-option>
            </a-select>
          </a-form-item>

          <!-- Mã lớp -->
          <a-form-item label="Mã lớp" name="classCode" :rules="rules.classCode">
            <a-input v-model:value="form.classCode" />
          </a-form-item>

          <!-- Ghi chú (danh sách sinh viên) -->
          <a-form-item label="Ghi chú (danh sách sinh viên)" name="note" class="md:col-span-2">
            <a-textarea v-model:value="form.note" :rows="3" placeholder="VD: SV001 - Nguyễn Văn A - email@gmail.com" />
          </a-form-item>
        </template>
      </div>

      <!-- Dòng thông báo lỗi -->
      <a-form-item v-if="errorMessage" validate-status="error" :help="errorMessage" />
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
import { ref, defineProps, defineEmits, watch } from 'vue'
import { toast } from 'vue3-toastify'

import {
  createClassSubject,
  updateClassSubject,
  detailClassSubject,
  getAllBlock,
  getAllSubject,
  getAllFacility,
  getSemesterByNameAndYear
} from '@/services/api/admin/classsubject/ClassSubject.api'
import type { DetailClassSubjectResponse } from '@/services/api/admin/classsubject/ClassSubject.api'
import dayjs from 'dayjs'

const props = defineProps<{ open: boolean; classSubjectId: string | null; title: string }>()
const emit = defineEmits(['close', 'success'])

const semesterOptions = ref<string[]>(['SPRING', 'SUMMER', 'FALL'])
const getSemesterName = (s: string) =>
  ({ SPRING: 'SPRING', SUMMER: 'SUMMER', FALL: 'FALL' }[s] || s)

const formRef = ref()
const form = ref({
  semester: '',
  year: '',
  classCode: '',
  day: dayjs(),
  shift: '',
  subjectCode: '',
  block: '',
  facility: '',
  teacherCode: '',
  note: ''
})

const blockOptions = ref<any[]>([])
const subjectOptions = ref<any[]>([])
const facilityOptions = ref<any[]>([])
const showAdditionalFields = ref(false)
const errorMessage = ref<string>('')

const rules = {
  semester: [{ required: true, message: 'Vui lòng chọn kỳ học' }],
  year: [{ required: true, message: 'Vui lòng nhập năm học' }],
  classCode: [{ required: true, message: 'Vui lòng nhập mã lớp' }],
  day: [{ required: true, message: 'Vui lòng chọn ngày học' }],
  shift: [{ required: true, message: 'Vui lòng chọn ca học' }],
  subjectCode: [{ required: true, message: 'Vui lòng chọn môn học' }],
  block: [{ required: true, message: 'Vui lòng chọn block' }],
  facility: [{ required: true, message: 'Vui lòng chọn cơ sở' }],
  teacherCode: [{ required: true, message: 'Vui lòng nhập mã giảng viên' }]
}

const checkConditions = async () => {
  if (!form.value.semester || !form.value.year) {
    showAdditionalFields.value = false
    return
  }

  try {
    const [semesterRes, blocksRes] = await Promise.all([
      getSemesterByNameAndYear({
        semesterName: form.value.semester,
        year: Number(form.value.year)
      }),
      getAllBlock({})
    ])

    const isValid = semesterRes.success && !!semesterRes.data?.semesterId
    showAdditionalFields.value = isValid

    if (isValid) {
      // Filter blocks by selected semester and year
      blockOptions.value = (blocksRes.data || []).filter(
        (block: any) =>
          block.semesterName === form.value.semester &&
          String(block.year) === form.value.year
      )
    } else {
      toast.error('Kỳ học hoặc năm học không hợp lệ')
    }
  } catch (err) {
    console.error('❌ Lỗi gọi API:', err)
    showAdditionalFields.value = false
    toast.error('Lỗi hệ thống khi tải dữ liệu')
  }
}

const resetForm = () => {
  form.value = {
    semester: '',
    year: '',
    classCode: '',
    day: dayjs(),
    shift: '',
    subjectCode: '',
    block: '',
    facility: '',
    teacherCode: '',
    note: ''
  }
  formRef.value?.resetFields()
  showAdditionalFields.value = false
  errorMessage.value = '' // reset lỗi
}

const closeModal = () => emit('close')

const handleSubmit = async () => {
  if (!showAdditionalFields.value) {
    errorMessage.value = 'Vui lòng chọn kỳ học và năm học hợp lệ'
    toast.error(errorMessage.value)
    return
  }

  try {
    await formRef.value.validate()

    const rawStudentCodes = form.value.note
      .split('\n')
      .map((line) => line.trim().split(' - ')[0]?.trim())
      .filter(Boolean)

    if (rawStudentCodes.length > 40) {
      errorMessage.value = 'Không được thêm quá 40 sinh viên'
      toast.warning(errorMessage.value)
      return
    }

    const payload = {
      classSubjectCode: form.value.classCode,
      day: dayjs(form.value.day).valueOf(),
      study: form.value.shift,
      subjectCode: form.value.subjectCode,
      blockId: form.value.block,
      facility: form.value.facility,
      staffCode: form.value.teacherCode,
      studentCodes: rawStudentCodes
    }

    const res = props.classSubjectId
      ? await updateClassSubject(props.classSubjectId, payload)
      : await createClassSubject(payload)

    if (res.success) {
      toast.success(props.classSubjectId ? 'Cập nhật thành công' : 'Thêm thành công')
      resetForm()
      closeModal()
      emit('success')
    } else {
      throw new Error(res.message)
    }
  } catch (err: any) {
    const msg =
      err?.response?.data?.message ||
      JSON.stringify(err?.response?.data) ||
      err?.message ||
      'Lỗi hệ thống'
    errorMessage.value = msg // 🔴 gán lỗi để hiển thị dưới form
    toast.error(msg)
  }
}

const fetchDropdowns = async () => {
  try {
    const [subjects, facilities] = await Promise.all([
      getAllSubject(),
      getAllFacility()
    ])
    subjectOptions.value = subjects.data || []
    facilityOptions.value = (facilities.data || []).map((item: any) => {
      return { id: item.id, name: item.name }
    })
  } catch {
    toast.error('Không thể tải dữ liệu dropdown')
  }
}

const fetchClassSubjectDetail = async (id: string) => {
  try {
    const res = await detailClassSubject(id)
    const data = res.data as DetailClassSubjectResponse
    const subject = data.classSubject
    form.value = {
      semester: subject.semesterName || '',
      year: String(subject.year) || '',
      classCode: subject.classSubjectCode || '',
      day: dayjs(subject.day),
      shift: subject.shift || '',
      subjectCode: subject.subjectCode || '',
      block: subject.blockId || '',
      facility: subject.facilityId || '',
      teacherCode: subject.staffCode || '',
      note: (data.students || [])
        .map((s) => `${s.studentCode} - ${s.fullName} - ${s.email}`)
        .join('\n')
    }
    await checkConditions()
    errorMessage.value = ''
  } catch (err) {
    console.error(err)
    toast.error('Không thể lấy thông tin lớp môn')
  }
}

watch(
  [() => props.classSubjectId, () => props.open],
  async ([id, open]) => {
    if (!open) return
    await fetchDropdowns()
    if (id) await fetchClassSubjectDetail(id)
    else resetForm()
  },
  { immediate: true }
)
</script>