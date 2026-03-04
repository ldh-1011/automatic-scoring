<template>
  <DivCustom label="Danh sách bài kiểm tra" customClasses="mt-5">
    <template #icon>
      <IdcardOutlined />
    </template>

    <div class="min-h-[360px]">
      <a-table :columns="columns" :data-source="data" row-key="classSubjectId" bordered :pagination="{
        current: page,
        pageSize: size,
        total: totalItems,
        showSizeChanger: true,
        pageSizeOptions: ['10', '20', '30', '40', '50']
      }" :scroll="{ x: 'max-content' }" @change="handlePageChange">
        <template #bodyCell="{ column, record }">
          <!-- Trạng thái -->
          <template v-if="column.key === 'status'">
            <a-tag :color="record.status === 0 ? 'success' : 'error'">
              {{ record.status === 0 ? 'Hoạt động' : 'Đã nghỉ' }}
            </a-tag>
          </template>

          <!-- Hành động -->
          <template v-if="column.key === 'operation'">
            <div class="flex items-center gap-1 justify-center">
              <a-tooltip title="Xem chi tiết bài kiểm tra">
                <a-button @click="emit('view', record.classSubjectId)" class="flex items-center justify-center w-8 h-8"
                  style="    background-color: rgb(254, 249, 195) !important;
    color: rgb(249, 104, 7) !important;
    border: none !important;">
                  <EyeOutlined />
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
import DivCustom from '@/components/custom/Div/DivCustom.vue'
import { TableColumnsType, message } from 'ant-design-vue'
import { EyeOutlined, IdcardOutlined } from '@ant-design/icons-vue'
import type { TestClassSubjectResponse } from '@/services/api/manage/exam.api.ts'

const { data, page, size, totalItems } = defineProps<{
  data: TestClassSubjectResponse[]
  page: number
  size: number
  totalItems: number
}>()

const emit = defineEmits(['page-change', 'view', 'toggle-status'])

const columns: TableColumnsType = [
  {
    title: 'STT',
    key: 'orderNumber',
    width: 60,
    align: 'center',
    customRender: ({ index }) => index + 1
  },
  {
    title: 'Mã lớp môn',
    key: 'classSubjectCode',
    dataIndex: 'classSubjectCode',
    align: 'left'
  },
  {
    title: 'Tên môn học',
    key: 'subjectName',
    dataIndex: 'subjectName',
    align: 'left'
  },
  {
    title: 'Ca học',
    key: 'study',
    dataIndex: 'study',
    align: 'center'
  },
  {
    title: 'Block + Kỳ học',
    key: 'blockSemesterName',
    dataIndex: 'blockSemesterName',
    align: 'center'
  },
  {
    title: 'Cơ sở',
    key: 'facilityName',
    dataIndex: 'facilityName',
    align: 'center'
  },
  {
    title: 'Trạng thái',
    key: 'status',
    dataIndex: 'status',
    align: 'center'
  },
  {
    title: 'Số sinh viên',
    key: 'studentCount',
    dataIndex: 'studentCount',
    align: 'center'
  },
  {
    title: 'Hành động',
    key: 'operation',
    width: 120,
    align: 'center',
    fixed: 'right'
  }
]

const handlePageChange = (pagination: any) => {
  emit('page-change', { page: pagination.current, pageSize: pagination.pageSize })
}
</script>
