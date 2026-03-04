<template>
  <a-modal :open="show" :title="editSemester ? 'Chỉnh sửa học kỳ' : 'Thêm học kỳ'" @cancel="$emit('close')"
    :footer="null" centered width="600px">
    <form @submit.prevent="submitForm" class="semester-form">
      <input type="hidden" v-model="form.semesterId" />
      <!-- Thông tin chung -->
      <div class="form-section">
        <h3 class="section-title">Thông tin chung</h3>
        <div class="form-group">
          <label class="form-label">Tên học kỳ</label>
          <a-select v-model:value="form.semesterName" class="form-select" placeholder="Chọn học kỳ">
            <a-select-option value="SPRING">SPRING</a-select-option>
            <a-select-option value="SUMMER">SUMMER</a-select-option>
            <a-select-option value="FALL">FALL</a-select-option>
          </a-select>
          <div class="text-danger">{{ errors.semesterName }}</div>
        </div>
        <div class="form-group">
          <label class="form-label">Thời gian học kỳ</label>
          <a-range-picker v-model:value="form.startEndDate" format="DD/MM/YYYY" class="form-control"
            style="width: 100%" />
          <div class="text-danger">{{ errors.startTime }}</div>
        </div>
      </div>
      <!-- Thời gian các block -->
      <div class="form-section">
        <h3 class="section-title">Thời gian các block</h3>
        <!-- Block 1 -->
        <div class="block-group">
          <h4 class="block-title">Block 1</h4>
          <div class="date-range-group">
            <a-date-picker v-model:value="form.block1[0]" format="DD/MM/YYYY" class="form-control" style="width: 48%"
              :disabled="!!editSemester" placeholder="Start date" />
            <span class="date-arrow">→</span>
            <a-date-picker v-model:value="form.block1[1]" format="DD/MM/YYYY" class="form-control" style="width: 48%"
              placeholder="End date" />
          </div>
          <div class="text-danger">{{ errors.endTimeBlock1 }}</div>
        </div>
        <!-- Block 2 (không gửi lên BE, chỉ để hiển thị) -->
        <div class="block-group">
          <h4 class="block-title">Block 2</h4>
          <div class="date-range-group">
            <a-date-picker v-model:value="form.block2[0]" format="DD/MM/YYYY" class="form-control" style="width: 48%"
              :disabled="!!editSemester" placeholder="Start date" />
            <span class="date-arrow">→</span>
            <a-date-picker v-model:value="form.block2[1]" format="DD/MM/YYYY" class="form-control" style="width: 48%"
              :disabled="!!editSemester" placeholder="End date" />
          </div>
        </div>
      </div>
      <!-- Nút hành động -->
      <div class="form-actions flex-col">
        <div v-if="errorMsg" class="text-danger mb-2">{{ errorMsg }}</div>
        <div class="flex gap-2">
          <a-button @click="$emit('close')" class="cancel-btn"> Đóng </a-button>
          <a-button type="primary" @click="submitForm" class="submit-btn" :loading="loading">
            Lưu
          </a-button>
        </div>
      </div>
    </form>
  </a-modal>
</template>

<script setup>
import { ref, watch, reactive } from 'vue'
import { toast } from 'vue3-toastify'
import {
  Modal as aModal,
  Button as aButton,
  Select as aSelect,
  RangePicker as aRangePicker
} from 'ant-design-vue'
import { createSemester, updateSemester } from '@/services/api/admin/semester/semester.api'
import dayjs from 'dayjs' // Thêm dòng này

// Định nghĩa props và emit
const props = defineProps({
  show: Boolean,
  editSemester: Object
})
const emit = defineEmits(['close', 'refresh'])

// State form và lỗi
const form = reactive({
  semesterId: '',
  semesterName: 'SPRING',
  startEndDate: [],
  block1: [],
  block2: [],
  status: 1 // Mặc định hoạt động
})
const errors = reactive({
  semesterName: '',
  startTime: '',
  endTimeBlock1: ''
})
const loading = ref(false)
const errorMsg = ref('')

// Reset form khi mở modal
// Tự động cập nhật block1[0] và block2[1] khi chọn thời gian học kỳ
watch(
  () => form.startEndDate,
  (val) => {
    if (val && val.length === 2) {
      form.block1[0] = val[0] // start date block 1 = start date học kỳ
      form.block2[1] = val[1] // end date block 2 = end date học kỳ
    }
  }
)

// Khi chọn ngày kết thúc block 1, tự động set ngày bắt đầu block 2 là ngày hôm sau
watch(
  () => form.block1[1],
  (val) => {
    if (val) {
      form.block2[0] = dayjs(val).add(1, 'day')
    }
  }
)

watch(
  () => props.editSemester,
  (val) => {
    if (val) {
      form.semesterId = val.semesterId || ''
      form.semesterName = val.semesterName || 'SPRING'
      // Sửa đoạn này để hiển thị đúng ngày khi chỉnh sửa
      form.startEndDate =
        val.startTime && val.endTime ? [dayjs(val.startTime), dayjs(val.endTime)] : []
      form.block1 =
        val.startTimeBlock1 && val.endTimeBlock1
          ? [dayjs(val.startTimeBlock1), dayjs(val.endTimeBlock1)]
          : []
      form.block2 =
        val.startTimeBlock2 && val.endTimeBlock2
          ? [dayjs(val.startTimeBlock2), dayjs(val.endTimeBlock2)]
          : []
      form.status = typeof val.status === 'number' ? val.status : 1 // Nếu sửa thì lấy status cũ, mặc định là 1
    } else {
      form.semesterId = ''
      form.semesterName = 'SPRING'
      form.startEndDate = []
      form.block1 = []
      form.block2 = []
      form.status = 1 // Reset về hoạt động khi thêm mới (luôn là số 1)
    }
    errorMsg.value = ''
  },
  { immediate: true }
)

// Validate và submit form
async function submitForm() {
  errors.semesterName = !form.semesterName ? 'Vui lòng chọn học kỳ' : ''
  errors.startTime =
    !form.startEndDate || form.startEndDate.length !== 2 ? 'Vui lòng nhập thời gian học kỳ' : ''
  errors.endTimeBlock1 =
    !form.block1 || form.block1.length !== 2 ? 'Vui lòng nhập thời gian block 1' : ''
  if (errors.semesterName || errors.startTime || errors.endTimeBlock1) return

  // Kiểm tra thời gian học kỳ tối thiểu 4 tháng
  if (form.startEndDate && form.startEndDate.length === 2) {
    const start = dayjs(form.startEndDate[0])
    const end = dayjs(form.startEndDate[1])
    const diffMonths = end.diff(start, 'month', true)
    if (diffMonths < 4) {
      toast.error('Học kỳ không được ngắn hơn 4 tháng')
      return
    }
  }

  loading.value = true
  errorMsg.value = ''
  try {
    // Chuẩn hóa dữ liệu gửi lên BE
    const payload = {
      semesterId: form.semesterId || undefined,
      // Đảm bảo chỉ truyền Enum
      semesterName: form.semesterName,
      startTime: form.startEndDate[0]?.valueOf(),
      endTime: form.startEndDate[1]?.valueOf(),
      endTimeBlock1: form.block1[1]?.valueOf(),
      status: 1 // Luôn gửi status = 1 khi tạo mới học kỳ
    }
    if (!form.semesterId) {
      payload.status = 1 // Đảm bảo luôn gửi status = 1 khi tạo mới
      console.log('Payload gửi lên:', payload)
      await createSemester(payload)
      toast.success('Thêm thành công!')
    } else {
      await updateSemester(payload)
      toast.success('Cập nhật thành công!')
    }
    emit('refresh')
    emit('close')
  } catch (e) {
    console.error('Lỗi khi tạo/cập nhật học kỳ:', e?.response || e)
    errorMsg.value = e?.response?.data?.message || 'Có lỗi xảy ra, vui lòng thử lại!'
    toast.error(errorMsg.value)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.semester-form {
  padding: 8px 2px 2px 2px;
}

.form-section {
  margin-bottom: 20px;
  padding: 16px;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
}

.section-title {
  color: #183153;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
}

.form-group {
  margin-bottom: 16px;
}

.form-label {
  font-weight: 600;
  margin-bottom: 6px;
  line-height: 1.6;
  color: #183153;
  display: block;
}

.form-control {
  margin-bottom: 0 !important;
  min-width: 120px;
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
}

.block-group {
  margin-bottom: 16px;
  padding: 12px;
  background-color: #f9f9f9;
  border-radius: 6px;
}

.block-title {
  font-size: 14px;
  font-weight: 500;
  color: #183153;
  margin-bottom: 12px;
}

.date-range-group {
  display: flex;
  align-items: center;
  gap: 12px;
}

.date-input {
  flex: 1;
}

.date-arrow {
  color: #183153;
  font-weight: bold;
  width: 30px;
  text-align: center;
}

.text-danger {
  color: #ff4d4f;
  font-size: 12px;
  margin-top: 4px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.cancel-btn {
  background-color: #e6f4ff !important;
  color: #183153 !important;
  border: none !important;
  font-weight: 500 !important;
  min-width: 90px;
}

.submit-btn {
  background-color: #e6f4ff !important;
  color: #183153 !important;
  border: none !important;
  font-weight: 500 !important;
  min-width: 90px;
}
</style>
