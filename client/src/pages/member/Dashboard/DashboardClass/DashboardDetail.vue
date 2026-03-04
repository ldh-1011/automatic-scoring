<template>
  <DivCustom label="Chi tiết lớp học" customClasses="mt-5">
    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
      <!-- Card thông tin lớp -->
      <DivCustom label="Thông tin lớp" customClasses="">
        <div class="grid grid-cols-1 gap-4 p-4">
          <div class="flex justify-between">
            <span class="font-semibold">Mã lớp:</span>
            <span>{{ classDetail.classCode || '-' }}</span>
          </div>
          <div class="flex justify-between">
            <span class="font-semibold">Giáo viên:</span>
            <span>{{ classDetail.teacher || '-' }}</span>
          </div>
          <div class="flex justify-between">
            <span class="font-semibold">Trạng thái:</span>
            <a-tag :color="classDetail.status === 'ACTIVE' ? 'green' : 'red'">
              {{ classDetail.status === 'ACTIVE' ? 'Đang học' : 'Đã kết thúc' }}
            </a-tag>
          </div>
        </div>
      </DivCustom>
      <!-- Card bài tập -->
      <DivCustom label="Bài tập" customClasses="">
        <a-table :columns="columns" :data-source="assignments" :pagination="false">
          <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'status'">
              <a-tag :color="record.status === 'COMPLETED' ? 'green' : 'orange'">
                {{ record.status === 'COMPLETED' ? 'Hoàn thành' : 'Chưa nộp' }}
              </a-tag>
            </template>
          </template>
        </a-table>
      </DivCustom>
    </div>
  </DivCustom>
</template>

<script setup lang="ts">
import DivCustom from '@/components/custom/Div/DivCustom.vue'
import { ref } from 'vue'

const classDetail = ref({
  classCode: '',
  teacher: '',
  status: ''
})

const columns = [
  { title: 'Tên bài', key: 'name', dataIndex: 'name', align: 'center' },
  { title: 'Hạn', key: 'deadline', dataIndex: 'deadline', align: 'center' },
  { title: 'Trạng thái', key: 'status', dataIndex: 'status', align: 'center' }
]

const assignments = ref([])
</script>
