<template>
  <DivCustom label="Bộ lọc">
    <template #icon>
      <FilterOutlined />
    </template>
    <div class="flex flex-col md:flex-row items-center gap-4">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-4 w-full">
        <!-- Mã học sinh -->
        <a-input v-model:value="localStudentCode" placeholder="Nhập mã học sinh/sinh viên..." allow-clear />

        <!-- Tên học sinh -->
        <a-input v-model:value="localStudentName" placeholder="Nhập tên học sinh/sinh viên..." allow-clear />

        <!-- Trạng thái -->
        <a-select v-model:value="localSearchStatus" placeholder="Chọn trạng thái" allow-clear>
          <a-select-option v-for="opt in options" :key="opt.value" :value="opt.value">
            {{ opt.label }}
          </a-select-option>
        </a-select>
      </div>

      <!-- Nút làm mới -->
      <a-tooltip title="Làm mới bộ lọc">
        <a-button @click="resetFilters" class="p-3 flex items-center justify-center min-w-0" style="
            background-color: #e6f4ff !important;
            color: #183153 !important;
            border: none !important;
            font-weight: 500 !important;
          ">
          <ReloadOutlined />
        </a-button>
      </a-tooltip>
    </div>
  </DivCustom>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import DivCustom from '@/components/custom/Div/DivCustom.vue'
import { FilterOutlined, ReloadOutlined } from '@ant-design/icons-vue'

const emit = defineEmits<{
  (e: 'filter', params: { studentCode?: string; studentName?: string; status?: number | null }): void
}>()

const localStudentCode = ref<string>('')
const localStudentName = ref<string>('')
const localSearchStatus = ref<number | null>(null)

const options = [
  { label: 'Còn hiệu lực', value: 0 },
  { label: 'Đã xóa mềm', value: 1 }
]


// mỗi khi thay đổi filter thì emit ra ngoài
watch([localStudentCode, localStudentName, localSearchStatus], () => {
  emit('filter', {
    studentCode: localStudentCode.value || null,
    studentName: localStudentName.value || null,
    status: localSearchStatus.value !== null ? localSearchStatus.value : null
  })
})

// reset filters
const resetFilters = () => {
  localStudentCode.value = ''
  localStudentName.value = ''
  localSearchStatus.value = null
  emit('filter', {
    studentCode: null,
    studentName: null,
    status: null
  })
}
</script>
