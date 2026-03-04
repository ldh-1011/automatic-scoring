<template>
  <DivCustom label="Danh sách chức vụ" customClasses="mt-5">
    <template #icon>
      <SecurityScanOutlined />
    </template>
    <div class="min-h-[360px]">
      <a-table
        :columns="columns"
        :data-source="role"
        :pagination="{
          current: paginationParams.page,
          pageSize: paginationParams.size,
          total: totalItems,
          showSizeChanger: true,
          pageSizeOptions: ['10', '20', '30', '40', '50']
        }"
        :scroll="{ y: 300 }"
        @change="handlePageChange"
      >
      </a-table>
    </div>
  </DivCustom>
</template>

<script setup lang="ts">
import { computed, defineProps, defineEmits, h } from 'vue'
import DivCustom from '@/components/custom/Div/DivCustom.vue'
import { TableColumnsType } from 'ant-design-vue'
import { SecurityScanOutlined } from '@ant-design/icons-vue'
import { library } from '@fortawesome/fontawesome-svg-core'
import {
  faReceipt,
  faPenToSquare,
  faCircleInfo,
  faFilter,
  faRotateRight
} from '@fortawesome/free-solid-svg-icons'

library.add(faReceipt, faPenToSquare, faCircleInfo, faFilter, faRotateRight)

defineProps<{
  searchQuery: string
  role: any[]
  paginationParams: { page: number; size: number }
  totalItems: number
}>()

const emit = defineEmits(['page-change'])

const columns: TableColumnsType = [
  {
    title: 'STT',
    key: 'orderNumber',
    dataIndex: 'orderNumber',
    width: 20,
    align: 'center',
    fixed: 'left'
  },
  {
    title: 'Mã chức vụ',
    key: 'roleCode',
    dataIndex: 'roleCode',
    width: 100,
    align: 'center',
    fixed: 'left'
  },
  {
    title: 'Tên chức vụ',
    key: 'roleName',
    dataIndex: 'roleName',
    width: 100,
    align: 'center'
  },
  {
    title: 'Cơ sở',
    key: 'facilityName',
    dataIndex: 'facilityName',
    width: 100,
    align: 'center',
    customRender: ({ text }) => (text ? text : 'Không có cơ sở') // Xử lý nếu null
  }
]

const handlePageChange = (Pagination: any) => {
  emit('page-change', { page: Pagination.current, pageSize: Pagination.pageSize })
}
</script>
