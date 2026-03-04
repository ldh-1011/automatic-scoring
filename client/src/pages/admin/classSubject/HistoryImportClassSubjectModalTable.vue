<template>
  <DivCustom label="Lịch Sử Import Excel" customClasses="mt-5">
    <div class="min-h-[360px]">
      <a-table
        :columns="columns"
        :data-source="history"
        :pagination="{
          current: paginationParams.page,
          pageSize: paginationParams.size,
          total: totalItems,
          showSizeChanger: true,
          pageSizeOptions: ['10', '20', '30', '40', '50']
        }"
        :scroll="{ y: 300 }"
        @change="handlePageChange"
        row-key="id"
      />
    </div>
  </DivCustom>
</template>

<script setup lang="ts">
import { defineProps, defineEmits, h } from 'vue'
import { TableColumnsType, Tag } from 'ant-design-vue'
import dayjs from 'dayjs'
import DivCustom from '@/components/custom/Div/DivCustom.vue'

defineProps<{
  history: any[]
  paginationParams: { page: number; size: number }
  totalItems: number
}>()

const emit = defineEmits(['page-change'])

const columns: TableColumnsType = [
  {
    title: 'STT',
    key: 'stt',
    width: 60,
    align: 'center',
    customRender: ({ index }) => index + 1
  },
  {
    title: 'Email người thực hiện',
    key: 'emailFpt',
    width: 200,
    align: 'center',
    customRender: ({ record }) =>
      record?.staff?.emailFpt || record?.email || 'Không có email'
  },
  {
    title: 'Tên file Excel',
    key: 'fileName',
    width: 220,
    align: 'center',
    customRender: ({ record }) => record?.fileName || 'Không có file'
  },
  {
    title: 'Nội dung',
    key: 'message',
    dataIndex: 'message',
    width: 300,
    align: 'left'
  },
  {
    title: 'Ngày tạo',
    key: 'createdDate',
    dataIndex: 'createdDate',
    width: 180,
    align: 'center',
    customRender: ({ text }) =>
      text ? dayjs(Number(text)).format('DD/MM/YYYY HH:mm:ss') : 'Không có dữ liệu'
  },
  {
    title: 'Chức vụ',
    key: 'role',
    width: 160,
    align: 'center',
    customRender: ({ record }) => {
      const role = record?.role?.name || record?.role?.code
      const tagColor = role ? 'blue' : 'gray'
      return h(Tag, { color: tagColor }, () => role || 'Không có chức vụ')
    }
  },
  {
    title: 'Loại log',
    key: 'type',
    width: 100,
    align: 'center',
    customRender: ({ record }) => {
      const type = record?.type
      const color = type === 'SUCCESS' ? 'green' : 'red'
      return h(Tag, { color }, () => type || 'Không xác định')
    }
  }
]

const handlePageChange = (pagination: any) => {
  emit('page-change', {
    page: pagination.current,
    pageSize: pagination.pageSize
  })
}
</script>