<template>
  <DivCustom label="Bộ lọc">
    <template #icon>
      <FilterOutlined />
    </template>
    <div class="flex flex-col md:flex-row items-center gap-4">
      <div class="grid grid-cols-1 md:grid-cols-4 gap-4 w-full">
        <!-- Block -->
        <a-select v-model:value="localBlockName" allow-clear>
          <a-select-option :value="''">Tất cả block</a-select-option>
          <a-select-option v-for="item in blockOptions" :key="item.value" :value="item.value">
            {{ item.label }}
          </a-select-option>
        </a-select>

        <!-- Study -->
        <a-select v-model:value="localStudy" allow-clear>
          <a-select-option :value="''">Tất cả ca học</a-select-option>
          <a-select-option v-for="opt in studyOptions" :key="opt.value" :value="opt.value">
            {{ opt.label }}
          </a-select-option>
        </a-select>

        <!-- Status -->
        <a-select v-model:value="localStatus" allow-clear>
          <a-select-option :value="''">Tất cả trạng thái</a-select-option>
          <a-select-option v-for="opt in statusOptions" :key="opt.value" :value="opt.value">
            {{ opt.label }}
          </a-select-option>
        </a-select>

        <!-- Input search -->
        <a-input v-model:value="localClassSubjectCode" placeholder="Nhập mã lớp môn..." allow-clear />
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

import type { ResultClassSubjectRequest } from '@/services/api/manage/result.api'

const emit = defineEmits<{
  (e: 'filter', value: Partial<ResultClassSubjectRequest>): void
}>()

// block options (enum từ BE)
const blockOptions = [
  { label: 'Block 1', value: 'BLOCK_1' },
  { label: 'Block 2', value: 'BLOCK_2' }
]

// study options (enum từ BE)
const studyOptions = [
  { label: 'Ca 1 (07:00 - 09:15)', value: 'CA1' },
  { label: 'Ca 2 (09:16 - 11:30)', value: 'CA2' },
  { label: 'Ca 3 (11:31 - 14:00)', value: 'CA3' },
  { label: 'Ca 4 (14:01 - 16:10)', value: 'CA4' },
  { label: 'Ca 5 (16:11 - 18:20)', value: 'CA5' },
  { label: 'Ca 6 (18:21 - 20:30)', value: 'CA6' }
]

// status options
const statusOptions = [
  { label: 'Hoạt động', value: 0 },
  { label: 'Ngừng hoạt động', value: 1 }
]

const localBlockName = ref<string>('')
const localStudy = ref<string>('')
const localStatus = ref<number | ''>('')
const localClassSubjectCode = ref<string>('')

watch([localBlockName, localStudy, localStatus, localClassSubjectCode], () => {
  emit('filter', {
    blockName: localBlockName.value || null,
    study: localStudy.value || null,
    status: localStatus.value === '' ? null : localStatus.value,
    classSubjectCode: localClassSubjectCode.value || null
  })
})

const resetFilters = () => {
  localBlockName.value = ''
  localStudy.value = ''
  localStatus.value = ''
  localClassSubjectCode.value = ''
  emit('filter', {})
}
</script>
