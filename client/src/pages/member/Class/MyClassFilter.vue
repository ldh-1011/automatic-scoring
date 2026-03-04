<template>
  <div class="filter-card">
    <div class="filter-header">
      <span class="filter-icon">
        <FilterOutlined style="font-size: 20px; color: #22336b;" />
      </span>
      <span class="filter-title">Bộ lọc</span>
    </div>
    <div class="filter-body">
      <input v-model="searchText" type="text" class="filter-input" placeholder="Nhập tên hoặc mã lớp..."
        @keyup.enter="handleSearch" />
      <select v-model="statusFilter" class="filter-select" @change="handleSearch">
        <option value="">Tất cả</option>
        <option value="NOT_STARTED">Chưa bắt đầu</option>
        <option value="IN_PROGRESS">Đang diễn ra</option>
        <option value="FINISHED">Đã kết thúc</option>
        <option value="CLOSED">Đã đóng</option>
      </select>
      <a-tooltip title="Làm mới bộ lọc">
        <button type="button" class="filter-refresh" @click="resetFilters">
          <ReloadOutlined style="font-size: 18px; color: #22336b;" />
        </button>
      </a-tooltip>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { FilterOutlined, ReloadOutlined } from '@ant-design/icons-vue';

const emit = defineEmits(['filter']);

const searchText = ref('');
const statusFilter = ref('');

const handleSearch = () => {
  const filters = {
    search: searchText.value.trim(),
    status: statusFilter.value === '' ? undefined : statusFilter.value
  };
  console.log('Emitting filter event with:', filters);
  emit('filter', filters);
};

const resetFilters = () => {
  searchText.value = '';
  statusFilter.value = '';
  handleSearch();
};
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
  flex: 1 1 300px;
  border: 1px solid #e5e8ef;
  border-radius: 8px;
  padding: 8px 12px;
  font-size: 15px;
}

.filter-select {
  border: 1px solid #e5e8ef;
  border-radius: 8px;
  padding: 8px 12px;
  font-size: 15px;
  min-width: 120px;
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
