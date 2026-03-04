<template>
  <div class="filter-card">
    <div class="filter-header">
      <span class="filter-icon">
        <svg width="20" height="20" fill="none" viewBox="0 0 24 24">
          <path stroke="#22336b" stroke-width="2" d="M4 6h16M6 12h12M10 18h4" />
        </svg>
      </span>
      <span class="filter-title">Bộ lọc</span>
    </div>
    <div class="filter-body">
      <a-input v-model:value="searchText" placeholder="Nhập tên hoặc mã lớp..." class="filter-input"
        @press-enter="handleSearch" allow-clear>
        <template #prefix>
          <SearchOutlined style="color: rgba(0, 0, 0, 0.25)" />
        </template>
      </a-input>

      <!-- <a-select v-model:value="statusFilter" class="filter-select" placeholder="Trạng thái" @change="handleSearch"
        allow-clear>
        <a-select-option value="">Tất cả</a-select-option>
        <a-select-option value="NOT_STARTED">Chưa bắt đầu</a-select-option>
        <a-select-option value="IN_PROGRESS">Đang diễn ra</a-select-option>
        <a-select-option value="FINISHED">Đã kết thúc</a-select-option>
        <a-select-option value="CLOSED">Đã đóng</a-select-option>
      </a-select> -->

      <!-- <a-select v-model:value="semesterFilter" class="filter-select" placeholder="Học kỳ" @change="handleSearch"
        allow-clear :loading="loadingSemesters">
        <a-select-option v-for="sem in semesters" :key="sem" :value="sem">{{ sem }}</a-select-option>
      </a-select> -->


      <a-button type="primary" @click="handleSearch" class="search-button">
        <template #icon>
          <SearchOutlined />
        </template>
        Tìm kiếm
      </a-button>

      <a-button @click="resetFilters" class="reset-button">
        <template #icon>
          <ReloadOutlined />
        </template>
        Làm mới
      </a-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { SearchOutlined, ReloadOutlined } from '@ant-design/icons-vue';
import request from '@/services/request';

const emit = defineEmits(['filter']);

// Danh sách học kỳ
const semesters = ref<string[]>([]);
const loadingSemesters = ref(false);

// Giá trị filter
const searchText = ref('');
const statusFilter = ref('');
const semesterFilter = ref('');

// Lấy danh sách học kỳ
const fetchSemesters = async () => {
  try {
    loadingSemesters.value = true;
    const response = await request.get('/member/dashboard/classes/semesters');
    // Sort semesters by year descending (assuming format "NAME YEAR")
    const data = response.data?.data || [];
    semesters.value = data.sort((a, b) => {
      const yearA = parseInt(a.split(' ').pop() || '0');
      const yearB = parseInt(b.split(' ').pop() || '0');
      if (yearA !== yearB) return yearB - yearA;
      return 0;
    });
  } catch (error) {
    console.error('Lỗi khi tải danh sách học kỳ:', error);
  } finally {
    loadingSemesters.value = false;
  }
};

// Xử lý tìm kiếm
const handleSearch = () => {
  emit('filter', {
    search: searchText.value.trim(),
    status: statusFilter.value,
    semester: semesterFilter.value
  });
};

// Reset bộ lọc
const resetFilters = () => {
  searchText.value = '';
  statusFilter.value = '';
  semesterFilter.value = '';
  handleSearch();
};

onMounted(() => {
  fetchSemesters();
});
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
  flex-wrap: wrap;
}

.filter-input {
  flex: 1 1 300px;
  min-width: 250px;
  border-radius: 8px;
}

.filter-select {
  min-width: 180px;
  border-radius: 8px;
}

.search-button,
.reset-button {
  border-radius: 8px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 6px;
}

/* Responsive styles */
@media (max-width: 992px) {
  .filter-body {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-input,
  .filter-select,
  .search-button,
  .reset-button {
    width: 100%;
    margin-bottom: 8px;
  }

  .filter-actions {
    display: flex;
    gap: 8px;
    width: 100%;
  }

  .search-button,
  .reset-button {
    flex: 1;
    justify-content: center;
  }
}
</style>