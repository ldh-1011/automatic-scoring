<template>
  <div class="filter-card">
    <div class="filter-header">
      <span class="filter-icon">
        <FilterOutlined style="font-size: 20px; color: #22336b;" />
      </span>
      <span class="filter-title">Bộ lọc</span>
    </div>
    <div class="filter-body">
      <input 
        v-model="localModel.subjectCode" 
        type="text" 
        placeholder="Mã môn học" 
        class="filter-input"
        @input="$emit('filter')" 
      />
      <input 
        v-model="localModel.classSubjectCode" 
        type="text" 
        placeholder="Mã lớp môn" 
        class="filter-input"
        @input="$emit('filter')" 
      />
      <select 
        v-model="localModel.status"
        class="filter-select" 
        @change="$emit('filter')"
      >
        <option value="">Tất cả trạng thái</option>
        <option value="submitted">Đã nộp</option>
        <option value="not_submitted">Chưa nộp</option>
      </select>
      <a-tooltip title="Làm mới bộ lọc">
        <button 
          type="button" 
          class="filter-refresh" 
          @click="handleRefresh"
        >
          <ReloadOutlined style="font-size: 18px; color: #22336b;" />
        </button>
      </a-tooltip>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { FilterOutlined, ReloadOutlined } from '@ant-design/icons-vue'

const props = defineProps<{
  modelValue: {
    subjectCode?: string
    classSubjectCode?: string
    status?: string
  }
}>()


const emit = defineEmits(['update:modelValue', 'filter'])

const localModel = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val),
})

onMounted(() => {
  emit('filter')
})

const handleRefresh = () => {
  emit('update:modelValue', {
    subjectCode: '',
    classSubjectCode: '',
    status: '',
  })
  emit('filter')
}
</script>

<style scoped>
.filter-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px #e5e8ef;
  padding: 0;
  margin-bottom: 24px;
  border: 1px solid #f0f0f0;
}

.filter-header {
  display: flex;
  align-items: center;
  padding: 16px 20px 10px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.filter-icon {
  margin-right: 8px;
  display: flex;
  align-items: center;
}

.filter-title {
  font-size: 18px;
  font-weight: 600;
  color: #22336b;
}

.filter-body {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 18px 20px;
}

.filter-input {
  flex: 1 1 200px;
  border: 1px solid #e5e8ef;
  border-radius: 8px;
  padding: 8px 12px;
  font-size: 15px;
}

.filter-input:focus {
  outline: none;
  border-color: #1890ff;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.1);
}

.filter-select {
  border: 1px solid #e5e8ef;
  border-radius: 8px;
  padding: 8px 12px;
  font-size: 15px;
  min-width: 150px;
}

.filter-select:focus {
  outline: none;
  border-color: #1890ff;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.1);
}

.filter-refresh {
  background: #f5f6fa;
  border: none;
  border-radius: 8px;
  padding: 8px 10px;
  cursor: pointer;
  display: flex;
  align-items: center;
  transition: background 0.2s;
}

.filter-refresh:hover {
  background: #e5e8ef;
}
</style>