<template>
  <DivCustom label="Danh sách môn học" customClasses="mt-5">
    <template #icon>
      <ReadOutlined class="text-black text-xl" />
    </template>

    <template #extra>
      <div class="flex items-center gap-4">
        <a-tooltip title="Thêm môn học">
          <a-button type="primary" @click="emit('add')" style="
            background-color: #e6f4ff !important;
            color: #183153 !important;
            border: none !important;
            font-weight: 500 !important;
          ">Thêm môn học</a-button>
        </a-tooltip>
      </div>
    </template>

    <div class="min-h-[360px]">
      <a-table :columns="columns" :data-source="data" :pagination="{
        current: paginationParams.page,
        pageSize: paginationParams.size,
        total: totalItems,
        showSizeChanger: true,
        pageSizeOptions: ['10', '20', '30', '40', '50']
      }" row-key="id" @change="handlePageChange" :scroll="{ y: 300 }">
        <template #bodyCell="{ column, record, index }">
          <template v-if="column.key === 'index'">
            {{ index + 1 }}
          </template>

          <template v-if="column.key === 'createdTime'">
            {{ formatDate(record.createdTime) }}
          </template>

          <template v-if="column.key === 'action'">
            <div class="flex gap-1 justify-center">
              <a-tooltip title="Cập nhật">
                <a-button @click="emit('edit', record)" class="flex items-center justify-center w-8 h-8" style="
                    background-color: #fbe0fc !important; /* Màu nền xanh nhạt */
                    color: #bf63ed !important;
                    border: none !important;
                  ">
                  <FormOutlined />
                </a-button>
              </a-tooltip>
            </div>
          </template>
        </template>
      </a-table>
    </div>
  </DivCustom>
</template>

<script setup lang="ts">
import { defineEmits, defineProps } from 'vue'
import DivCustom from '@/components/custom/Div/DivCustom.vue'
import { SubjectResponse } from '@/services/api/admin/subject/subject.api'
import { BookOutlined, ReadOutlined, ProfileOutlined, FormOutlined } from '@ant-design/icons-vue'
import dayjs from 'dayjs'

const emit = defineEmits(['add', 'edit', 'update-status', 'page-change'])

defineProps<{
  data: SubjectResponse[]
  paginationParams: { page: number; size: number }
  totalItems: number
}>()

const columns = [
  { title: 'STT', key: 'index', width: 60, align: 'center' },
  { title: 'Mã môn học', dataIndex: 'subjectCode', key: 'subjectCode', align: 'left' },
  { title: 'Tên môn học', dataIndex: 'subjectName', key: 'subjectName', align: 'left' },
  { title: 'Bộ môn', dataIndex: 'departmentName', key: 'departmentName', align: 'left' },
  {
    title: 'Ngày bắt đầu',
    dataIndex: 'createdTime',
    key: 'createdTime',
    align: 'left',
    customRender: ({ text }) => (text ? dayjs(text).format('DD/MM/YYYY') : 'Chưa cập nhật')
  },
  { title: 'Hành động', key: 'action', width: 120, align: 'center', fixed: 'right' }
]

const formatDate = (timestamp?: number): string => {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  return date.toLocaleDateString('vi-VN')
}

const handlePageChange = (pagination: any) => {
  emit('page-change', { page: pagination.current, pageSize: pagination.pageSize })
}
</script>
