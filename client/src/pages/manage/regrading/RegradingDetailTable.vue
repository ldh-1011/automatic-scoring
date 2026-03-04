<template>
  <DivCustom label="Danh sách sinh viên phúc khảo " customClasses="mt-5">
    <template #icon>
      <IdcardOutlined />
    </template>

    <div class="min-h-[360px]">
      <a-table :columns="columns" :data-source="data" bordered :pagination="{
        current: page,
        pageSize: size,
        total: totalItems,
        showSizeChanger: true,
        pageSizeOptions: ['10', '20', '30', '40', '50']
      }" :scroll="{ x: 'max-content' }" @change="handlePageChange" row-key="id">
        <template #bodyCell="{ column, record, index }">
          <!-- STT -->
          <template v-if="column.key === 'orderNumber'">
            {{ index + 1 + (page - 1) * size }}
          </template>

          <!-- Điểm -->
          <template v-if="column.key === 'newScore'">
            <span>{{ record.newScore !== null && record.newScore !== undefined ? record.newScore : record.score }}</span>
          </template>

          <!-- Trạng thái -->
          <template v-if="column.key === 'status'">
            <a-tag :color="record.status === 0 ? 'success' : 'error'">
              {{ record.status === 0 ? 'Còn hiệu lực' : 'Đã xóa mềm' }}
            </a-tag>
          </template>

          <!-- Hành động -->
          <template v-if="column.key === 'operation'">
            <div class="flex items-center gap-1 justify-center">
              <!-- Xem chi tiết -->
              <a-tooltip title="Xem chi tiết kết quả">
                <a-button @click="handleViewClick(record.id)" class="flex items-center justify-center w-8 h-8" style="    background-color: rgb(254, 249, 195) !important;
    color: rgb(249, 104, 7) !important;
    border: none !important;">
                  <EyeOutlined />
                </a-button>
              </a-tooltip>
              <!-- Sửa  -->
              <a-tooltip title="Sửa điểm">
                <a-button @click="handleUpdateClick(record.feedbackId)" class="flex items-center justify-center w-8 h-8"
                  style="
                    background-color: #fbe0fc !important; /* Màu nền xanh nhạt */
                    color: #bf63ed !important;
                    border: none !important;
                  ">
                  <EditOutlined />
                </a-button>
              </a-tooltip>
              <!-- Xóa -->
              <a-tooltip title="Từ chối phản hồi">
                <a-button @click="handleDeleteClick(record.feedbackId)" class="flex items-center justify-center w-8 h-8"
                  style="background-color: #fee2e2 !important; color: #d81a6c !important; border: none !important;">
                  <DeleteOutlined />
                </a-button>
              </a-tooltip>
            </div>
          </template>
        </template>
      </a-table>
    </div>
  </DivCustom>

  <!-- Drawer chi tiết -->
  <RegradingAssignmentDetailDrawer v-model:visible="drawerVisible" :assignment-id="selectedAssignmentId" />
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { TableColumnsType } from 'ant-design-vue'
import { DeleteOutlined, EyeOutlined, IdcardOutlined, EditOutlined } from '@ant-design/icons-vue'

import DivCustom from '@/components/custom/Div/DivCustom.vue'
import RegradingAssignmentDetailDrawer from './RegradingAssignmentDetailDrawer.vue'

const props = defineProps<{
  data: any[]
  page: number
  size: number
  totalItems: number
}>()

const emit = defineEmits(['page-change', 'view', 'delete', 'update'])

const columns: TableColumnsType = [
  { title: 'STT', key: 'orderNumber', width: 60, align: 'center', fixed: 'left' },
  { title: 'Mã sinh viên', key: 'studentCode', dataIndex: 'studentCode', width: 120, align: 'center' },
  { title: 'Tên học sinh/sinh viên', key: 'studentName', dataIndex: 'studentName', width: 150, align: 'left' },
  { title: 'Mã đề', key: 'examCode', dataIndex: 'examCode', width: 100, align: 'center' },
  { title: 'Số điểm', key: 'newScore', dataIndex: 'newScore', width: 100, align: 'center' },
  { title: 'Loai phản hồi', key: 'feedbackType', dataIndex: 'feedbackType', width: 100, align: 'center' },
  { title: 'Nguyên nhân', key: 'reason', dataIndex: 'reason', width: 100, align: 'center' },
  { title: 'Trạng thái', key: 'status', dataIndex: 'status', width: 120, align: 'center' },
  { title: 'Hành động', key: 'operation', width: 120, align: 'center', fixed: 'right' }
]

const drawerVisible = ref(false)
const selectedAssignmentId = ref<string>('')

const handlePageChange = (pagination: any) => {
  emit('page-change', { page: pagination.current, pageSize: pagination.pageSize })
}

const handleViewClick = (assignmentId: string) => {
  selectedAssignmentId.value = assignmentId
  drawerVisible.value = true
  emit('view', assignmentId)
}

const handleDeleteClick = (feedbackId: string) => {
  emit('delete', feedbackId)
}
const handleUpdateClick = (feedbackId: string) => {
  emit('update', feedbackId)
}
</script>
