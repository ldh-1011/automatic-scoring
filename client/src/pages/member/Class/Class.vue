<template>
  <div class="class-outer-card">
    <div class="class-title">
      <i class="fa fa-book text-lg mr-2" />
      Lớp học
    </div>
    <MyClassFilter @filter="handleFilter" />
    <ClassTable :search-text="searchText" :status-filter="statusFilter" />
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import MyClassFilter from './MyClassFilter.vue'
import ClassTable from './ClassTable.vue'

const searchText = ref('')
const statusFilter = ref('')

const handleFilter = (filters: any) => {
  searchText.value = filters.search || ''
  statusFilter.value = filters.status || ''
}
</script>

<style scoped>
.class-outer-card {
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 2px 8px #e5e8ef;
  padding: 32px 32px 32px 32px;
  margin: 24px;
}

.class-title {
  font-size: 22px;
  font-weight: bold;
  margin-bottom: 28px;
  color: #22336b;
}
</style>