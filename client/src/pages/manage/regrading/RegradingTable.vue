<template>
  <DivCustom label="Danh sách phúc khảo" customClasses="mt-5">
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
          <!-- Cột trạng thái -->
          <template v-if="column.key === 'status'">
            <a-tag :color="record.status === 0 ? 'success' : 'error '">
              {{ record.status === 0 ? 'Hoạt động' : 'Ngừng hoạt động' }}
            </a-tag>
          </template>

          <!-- Cột hành động -->
          <template v-if="column.key === 'operation'">
            <div class="flex items-center gap-1 justify-center">
              <a-tooltip title="Xem sinh viên phúc khảo">
                <a-button @click="handleViewClick(record.classSubjectCode)"
                  class="flex items-center justify-center w-8 h-8" style="    background-color: rgb(254, 249, 195) !important;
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
import { defineProps, defineEmits } from 'vue'
import DivCustom from '@/components/custom/Div/DivCustom.vue'
import { TableColumnsType } from 'ant-design-vue'
import { RegradingStudentResponse } from '@/services/api/manage/regrading.api'
import { EyeOutlined, IdcardOutlined } from '@ant-design/icons-vue'

const props = defineProps<{
  data: RegradingStudentResponse[]
  page: number
  size: number
  totalItems: number
}>()

const emit = defineEmits(['page-change', 'view', 'delete'])

const columns: TableColumnsType = [
  {
    title: 'STT',
    key: 'orderNumber',
    width: 50,
    align: 'center',
    fixed: 'left',
    customRender: ({ index }) => index + 1
  },
  {
    title: 'Mã lớp môn',
    key: 'classSubjectCode',
    dataIndex: 'classSubjectCode',
    width: 120,
    align: 'left'
  },
  {
    title: 'Tên môn học',
    key: 'subjectName',
    dataIndex: 'subjectName',
    width: 200,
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
    width: 150,
    align: 'center'
  },
  {
    title: 'Trạng thái',
    key: 'status',
    dataIndex: 'status',
    width: 100,
    align: 'center'
  },
  {
    title: 'Số lượng phúc khảo',
    key: 'feedbackCount',
    dataIndex: 'feedbackCount',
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

const handleViewClick = (id: string) => {
  emit('view', id)
}

</script>
