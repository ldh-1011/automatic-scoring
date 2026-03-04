<template>
  <DivCustom label="Bộ lọc">
    <template #icon>
      <FilterOutlined />
    </template>
    <div class="flex items-center space-x-2">
      <a-input v-model:value="filters.subjectCodeAndName" placeholder="Nhập mã môn học" allowClear class="w-4/12" />

      <a-select v-model:value="filters.departmentId" allowClear placeholder="Chọn bộ môn" class="w-4/12">
        <a-select-option v-for="item in departments" :key="item.departmentId" :value="item.departmentId">
          {{ item.departmentName }}
        </a-select-option>
      </a-select>

      <a-date-picker v-model:value="filters.startDate" format="DD/MM/YYYY" allowClear placeholder="Chọn ngày bắt đầu"
        class="w-4/12" />

      <a-tooltip title="Làm mới bộ lọc">
        <a-button @click="resetFilters" class="p-2 flex items-center justify-center" style="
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
import { reactive, watch } from 'vue'
import type { Dayjs } from 'dayjs'
import DivCustom from '@/components/custom/Div/DivCustom.vue'
import type { DepartmentListResponse, SubjectRequest } from '@/services/api/admin/subject/subject.api'
import { FilterOutlined, ReloadOutlined } from '@ant-design/icons-vue'

const emit = defineEmits<{
  (e: 'onFilter', payload: SubjectRequest): void
}>()

defineProps<{
  departments: DepartmentListResponse[]
}>()

const filters = reactive<SubjectRequest & { startDate?: Dayjs }>({
  subjectCodeAndName: '',
  departmentId: undefined,
  startDate: undefined
})

const resetFilters = () => {
  filters.subjectCodeAndName = ''
  filters.departmentId = undefined
  filters.startDate = undefined
  emit('onFilter', {
    subjectCodeAndName: '',
    departmentId: undefined,
    startDate: undefined,
    page: 1,
    size: 10
  })
}
const emitFilter = () => {
  emit('onFilter', {
    subjectCodeAndName: filters.subjectCodeAndName,
    departmentId: filters.departmentId,
    startDate: filters.startDate ? filters.startDate.valueOf() : undefined,
    page: 1,
    size: 10
  })
}

watch(
  () => [filters.subjectCodeAndName, filters.departmentId, filters.startDate],
  () => {
    emitFilter()
  }
)
</script>
