<template>
  <BreadcrumbDefault label="Quản lý lớp môn">
    <ClassFilter v-model:subjectName="filters.subjectName" v-model:classCode="filters.classCode"
      v-model:searchFacility="filters.searchFacility" v-model:blockId="filters.blockId" v-model:status="filters.status" @search="handleSearch" />
    <ClassTable :filters="filters" />
  </BreadcrumbDefault>
</template>

<script lang="ts" setup>
import { ref } from 'vue'
import ClassTable from './ClassTable.vue'
import ClassFilter from './ClassFilter.vue'
import BreadcrumbDefault from '@/components/custom/Div/BreadcrumbDefault.vue'

const filters = ref({
  subjectName: '',
  classCode: '',
  searchFacility: '',
  blockId: '',
  status: '0'
})

const handleSearch = () => {
  // This will trigger the watcher in ClassTable
  console.log('Search triggered with:', filters.value)
}
</script>