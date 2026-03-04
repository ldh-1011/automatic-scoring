<template>
  <DivCustom label="Bộ lọc">
    <template #icon>
      <FilterOutlined />
    </template>
    <div class="flex flex-col md:flex-row items-center gap-4">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-4 w-full">
         <!-- Block Selection -->
        <a-select
          v-model:value="localBlockId"
          placeholder="Chọn block - học kỳ"
          allow-clear
          show-search
          :filter-option="filterOption"
          @change="handleSearch"
        >
          <a-select-option v-for="block in blocks" :key="block.blockId" :value="block.blockId">
            {{ block.blockName }} - {{ block.semesterName }} {{ block.year }}
          </a-select-option>
        </a-select>

        <!-- Search by subject name -->
        <a-input v-model:value="localSubjectName" placeholder="Tìm theo tên môn học..." allow-clear
          @change="handleSearch" />

        <!-- Search by class code -->
        <a-input v-model:value="localClassCode" placeholder="Tìm theo mã lớp..." allow-clear @change="handleSearch" @input="validateClassCode" />
      </div>

      <!-- Refresh button -->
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
import { ref, watch, defineProps, defineEmits, onMounted } from 'vue'
import DivCustom from '@/components/custom/Div/DivCustom.vue'
import { FilterOutlined, ReloadOutlined } from '@ant-design/icons-vue'
import { classApi, BlockListResponse } from '@/services/api/manage/class.api'
import { message } from 'ant-design-vue';

const props = defineProps<{
  subjectName?: string
  classCode?: string
  blockId?: string
}>()

const emit = defineEmits<{
  (e: 'update:subjectName', value: string): void
  (e: 'update:classCode', value: string): void
  (e: 'update:blockId', value: string): void
  (e: 'search'): void
}>()

// Local refs for v-model
const localSubjectName = ref(props.subjectName || '')
const localClassCode = ref(props.classCode || '')
const localBlockId = ref(props.blockId || undefined)
const blocks = ref<BlockListResponse[]>([])

const fetchBlocks = async () => {
    try {
        const res = await classApi.getBlocks()
        if(res.data) {
             blocks.value = res.data
        }
    } catch (e) {
        console.error(e)
    }
}

onMounted(() => {
    fetchBlocks()
})


// Watch for changes and emit updates
watch(localSubjectName, (newValue) => {
  emit('update:subjectName', newValue || '')
})

watch(localClassCode, (newValue) => {
  emit('update:classCode', newValue || '')
})

watch(localBlockId, (newValue) => {
  emit('update:blockId', newValue || '')
})

const validateClassCode = (e: any) => {
  const value = e.target.value;
  const emojiRegex = /(\u00a9|\u00ae|[\u2000-\u3300]|\ud83c[\ud000-\udfff]|\ud83d[\ud000-\udfff]|\ud83e[\ud000-\udfff])/gi;
  if(emojiRegex.test(value)) {
     localClassCode.value = value.replace(emojiRegex, '');
     message.warning('Mã lớp không được chứa ký tự đặc biệt (emoji)');
  }
}

const handleSearch = () => {
  emit('search')
}

const resetFilters = () => {
  localSubjectName.value = ''
  localClassCode.value = ''
  localBlockId.value = undefined
  emit('update:subjectName', '')
  emit('update:classCode', '')
  emit('update:blockId', '')
  emit('search')
}

const filterOption = (input: string, option: any) => {
  return option.children[0].children.toLowerCase().indexOf(input.toLowerCase()) >= 0;
};
</script>