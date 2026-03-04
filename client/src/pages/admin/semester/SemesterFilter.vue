<template>
  <DivCustom label="Bộ lọc ">
    <template #icon>
      <FilterOutlined />
    </template>
    <div class="flex items-center space-x-2 w-full">
      <!-- Tên học kỳ -->
      <div class="flex flex-col flex-1">
        <a-input v-model:value="localName" placeholder="Nhập tên học kỳ..." />
      </div>

      <!-- Range học kỳ -->
      <div class="flex flex-col flex-1">
        <a-range-picker
          v-model:value="localRange"
          format="DD/MM/YYYY"
          style="width: 100%"
        />
      </div>

      <!-- Range Block -->
      <div class="flex flex-col flex-1">
        <a-range-picker
          v-model:value="localBlockRange"
          format="DD/MM/YYYY"
          style="width: 100%"
        />
      </div>

      <!-- Nút reset -->
      <a-tooltip title="Làm mới bộ lọc">
        <a-button
          @click="resetFilters"
          class="p-2 flex items-center justify-center "
          style="
            background-color: #e6f4ff !important;
            color: #183153 !important;
            border: none !important;
            font-weight: 500 !important;
          "
        >
          <ReloadOutlined />
        </a-button>
      </a-tooltip>
    </div>
  </DivCustom>
</template>

<script setup>
import { ref, watch, defineProps, defineEmits } from 'vue'
import DivCustom from '@/components/custom/Div/DivCustom.vue'
import { FilterOutlined, ReloadOutlined } from '@ant-design/icons-vue'
import { RangePicker as aRangePicker } from 'ant-design-vue'

// Props
const props = defineProps({
  name: String,
  range: Array,
  blockRange: Array
})

// Emit
const emit = defineEmits(['update:name', 'update:range', 'update:blockRange'])

// State local
const localName = ref(props.name)
const localRange = ref(props.range || [])
const localBlockRange = ref(props.blockRange || [])

// Watch để emit ra ngoài
watch(localName, (val) => emit('update:name', val))
watch(localRange, (val) => emit('update:range', val))
watch(localBlockRange, (val) => emit('update:blockRange', val))

// Reset filter
const resetFilters = () => {
  localName.value = ''
  localRange.value = []
  localBlockRange.value = []
  emit('update:name', '')
  emit('update:range', [])
  emit('update:blockRange', [])
}
</script>
