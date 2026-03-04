<template>
  <DivCustom label="Bộ lọc">
    <template #icon>
      <FilterOutlined />
    </template>

    <div class="flex flex-col gap-4">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-4 w-full">
        <!-- Cơ sở -->
        <div class="flex flex-col">
          <a-select v-model:value="localFacilityName" placeholder="Chọn cơ sở" allow-clear>
            <a-select-option v-for="item in facilities" :key="item.id" :value="item.name">
              {{ item.name }}
            </a-select-option>
          </a-select>
        </div>

        <!-- Môn học -->
        <div class="flex flex-col">
          <a-select v-model:value="localSubjectName" placeholder="Chọn môn học" allow-clear>
            <a-select-option v-for="item in subjects" :key="item.subjectCode" :value="item.subjectName">
              {{ item.subjectName }}
            </a-select-option>
          </a-select>
        </div>

        <!-- Từ khóa -->
        <div class="flex flex-col">
          <a-input v-model:value="localKeyword" placeholder="Nhập từ khóa" allow-clear />
        </div>

        <!-- Block -->
        <div class="flex flex-col">
          <a-select v-model:value="localBlockName" placeholder="Chọn block" allow-clear>
            <a-select-option v-for="item in blocks" :key="item.id" :value="item.name">
              {{ item.name }}
            </a-select-option>
          </a-select>
        </div>

        <!-- Bộ môn -->
        <div class="flex flex-col">
          <a-select v-model:value="localDepartmentName" placeholder="Chọn bộ môn" allow-clear>
            <a-select-option v-for="item in departments" :key="item.id" :value="item.name">
              {{ item.name }}
            </a-select-option>
          </a-select>
        </div>

        <!-- Ca học -->
        <div class="flex flex-col">
          <a-select v-model:value="localStudy" placeholder="Chọn ca học" allow-clear>
            <a-select-option v-for="item in sessions" :key="item" :value="item">
              {{ item }}
            </a-select-option>
          </a-select>
        </div>

        <!-- Nút làm mới -->
        <div class="flex flex-col md:flex-row justify-start items-end gap-2 mt-6">
          <a-tooltip title="Làm mới bộ lọc">
            <a-button type="default" @click="resetFilters" class="flex items-center gap-2 h-[32px]" style="
            background-color: #e6f4ff !important;
            color: #183153 !important;
            border: none !important;
            font-weight: 500 !important;
          ">
              <ReloadOutlined />
            </a-button>
          </a-tooltip>
        </div>
        <div></div>
      </div>
    </div>
  </DivCustom>
</template>

<script setup lang="ts">
import { ref, watch, defineProps, defineEmits, onMounted, watchEffect } from 'vue'
import DivCustom from '@/components/custom/Div/DivCustom.vue'
import { FilterOutlined, ReloadOutlined } from '@ant-design/icons-vue'
import {
  getAllFacility,
  getAllSubject,
  getAllDepartment,
  getAllBlock
} from '@/services/api/admin/classsubject/ClassSubject.api'

// ✅ Props từ cha
const props = defineProps<{
  keyword: string
  facilityName: string
  status: string
  subjectName: string
  blockName: string
  departmentName: string
  study: string
  classSubjectCode: string
}>()

// ✅ Emit sự kiện ra cha
const emit = defineEmits<{
  (e: 'update:keyword', value: string): void
  (e: 'update:facilityName', value: string): void
  (e: 'update:status', value: string): void
  (e: 'update:subjectName', value: string): void
  (e: 'update:blockName', value: string): void
  (e: 'update:departmentName', value: string): void
  (e: 'update:study', value: string): void
  (e: 'update:classSubjectCode', value: string): void
  (e: 'reset'): void
}>()

// Dropdown values
const facilities = ref<{ id: string; name: string }[]>([])
const subjects = ref<{ subjectCode: string; subjectName: string }[]>([])
const departments = ref<{ id: string; name: string }[]>([])
const blocks = ref<{ id: string; name: string }[]>([])
const sessions = ref<string[]>(['CA1', 'CA2', 'CA3', 'CA4', 'CA5', 'CA6'])

// Local refs
const localKeyword = ref('')
const localFacilityName = ref<string | null>(null)
const localSearchStatus = ref<string | null>(null)
const localSubjectName = ref<string | null>(null)
const localBlockName = ref<string | null>(null)
const localDepartmentName = ref<string | null>(null)
const localStudy = ref<string | null>(null)
const localClassSubjectCode = ref<string | null>(null)

// Đồng bộ props -> local
watchEffect(() => {
  localKeyword.value = props.keyword
  localFacilityName.value = props.facilityName || null
  localSearchStatus.value = props.status || null
  localSubjectName.value = props.subjectName || null
  localBlockName.value = props.blockName || null
  localDepartmentName.value = props.departmentName || null
  localStudy.value = props.study || null
  localClassSubjectCode.value = props.classSubjectCode || ''
})

// Emit local -> cha
watch(localKeyword, (val) => emit('update:keyword', val))
watch(localFacilityName, (val) => emit('update:facilityName', val || ''))
watch(localSearchStatus, (val) => emit('update:status', val || ''))
watch(localSubjectName, (val) => emit('update:subjectName', val || ''))
watch(localBlockName, (val) => emit('update:blockName', val || ''))
watch(localDepartmentName, (val) => emit('update:departmentName', val || ''))
watch(localStudy, (val) => emit('update:study', val || ''))
watch(localClassSubjectCode, (val) => emit('update:classSubjectCode', val || ''))

// Fetch dropdown data
onMounted(async () => {
  try {
    const [facilityRes, subjectRes, deptRes, blockRes] = await Promise.all([
      getAllFacility(),
      getAllSubject(),
      getAllDepartment(),
      getAllBlock({})
    ])

    // Process facilities (map sang {id, name})
    facilities.value = Array.isArray(facilityRes.data)
      ? facilityRes.data.map((f: string, idx: number) => {
        if (typeof f === 'string') {
          const parts = f.split(',')
          return {
            id: parts[0]?.trim() || String(idx),   // uuid
            name: parts[5]?.trim() || parts[4] || '' // "Hà nam" (tiếng Việt), nếu không có thì lấy code (HA_NAM)
          }
        }
        return { id: String(idx), name: '' }
      })
      : []


    // Process subjects
    subjects.value = Array.isArray(subjectRes.data)
      ? subjectRes.data.map((s: any) => ({
        subjectCode: s.subjectCode,
        subjectName: s.name || s.subjectName
      }))
      : []

    // Process departments
    departments.value = Array.isArray(deptRes.data)
      ? deptRes.data.map((d: any, idx: number) => ({
        id: d.id || String(idx),
        name: d.name || d.departmentName
      }))
      : []

    // Process blocks
    blocks.value = Array.isArray(blockRes.data)
      ? blockRes.data.map((b: any) => ({
        id: b.id || b.blockId,
        name: b.name || b.blockName
      }))
      : []
  } catch (error) {
    console.error('Lỗi tải dữ liệu filter:', error)
  }
})

// Reset filters
const resetFilters = () => {
  localKeyword.value = ''
  localFacilityName.value = null
  localSearchStatus.value = null
  localSubjectName.value = null
  localBlockName.value = null
  localDepartmentName.value = null
  localStudy.value = null
  localClassSubjectCode.value = ''

  emit('update:keyword', '')
  emit('update:facilityName', '')
  emit('update:status', '')
  emit('update:subjectName', '')
  emit('update:blockName', '')
  emit('update:departmentName', '')
  emit('update:study', '')
  emit('update:classSubjectCode', '')

  emit('reset')
}
</script>