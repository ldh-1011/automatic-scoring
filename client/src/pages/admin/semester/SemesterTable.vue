<template>
  <DivCustom label="Danh sách học kỳ" customClasses="mt-5">
    <template #icon>
     <span class="text-black text-xl">
         <CalendarOutlined />
     </span>
    </template>

    <div class="flex justify-end mb-2">
      <a-tooltip title="Thêm học kỳ">
        <a-button
          @click="$emit('add')"
          class="flex items-center justify-center px-4"
          style="
            background-color: #e6f4ff !important;
            color: #183153 !important;
            border: none !important;
            font-weight: 500 !important;
          "
        >
          Thêm học kỳ
        </a-button>
      </a-tooltip>
    </div>
    <div class="min-h-[360px]">
      <a-table
        :columns="columns"
        :data-source="semesters"
        :pagination="{
          current: pagination.page,
          pageSize: pagination.size,
          total: totalPages * pagination.size,
          showSizeChanger: true,
          pageSizeOptions: ['5', '10', '20', '50']
        }"
        :scroll="{ x: 1300, y: 400 }"
        @change="handlePageChange"
        row-class-name="semester-row"
      >
        <template #bodyCell="{ column, record, index }">
          <template v-if="column.key === 'orderNumber'">
            {{ index + 1 + (pagination.page - 1) * pagination.size }}
          </template>
          <template v-else-if="column.key === 'semesterName'">
            {{ record.semesterName }}
          </template>
          <template v-else-if="column.key === 'year'">
            {{ record.year }}
          </template>
          <template v-else-if="column.key === 'startTime'">
            {{ formatDate(record.startTime) }}
          </template>
          <template v-else-if="column.key === 'endTime'">
            {{ formatDate(record.endTime) }}
          </template>
          <template v-else-if="column.key === 'block1'">
            {{ formatDate(record.startTimeBlock1) }} - {{ formatDate(record.endTimeBlock1) }}
          </template>
          <template v-else-if="column.key === 'block2'">
            {{ formatDate(record.startTimeBlock2) }} - {{ formatDate(record.endTimeBlock2) }}
          </template>
          <template v-else-if="column.key === 'status'">
            <!-- Sử dụng customRender của columns, không hardcode -->
            <!-- Xóa dòng <Tag color="green">Hoạt động</Tag> này đi, để a-table tự render -->
          </template>
          <template v-else-if="column.key === 'action'">
            <div class="flex items-center justify-center gap-2">
              <a-tooltip title="Cập nhật">
                <a-button
                  @click="$emit('edit', record)"
                  class="flex items-center justify-center w-8 h-8"
                  style="
                    background-color: #fbe0fc !important;
                    color: #bf63ed !important;
                    border: none !important;
                  "
                >
                  <FormOutlined />
                </a-button>
              </a-tooltip>
              <a-tooltip title="Thay đổi trạng thái">
                <a-button
                  @click="$emit('change-status', record.semesterId)"
                  class="flex items-center justify-center w-8 h-8"
                  style="
                    background-color: #7ff5f9 !important;
                    color: #0086e0 !important;
                    border: none !important;
                  "
                >
                  <ReloadOutlined />
                </a-button>
              </a-tooltip>
            </div>
          </template>
        </template>
      </a-table>
    </div>
  </DivCustom>
</template>

<script setup>
import DivCustom from '@/components/custom/Div/DivCustom.vue'
import { FormOutlined, ReloadOutlined } from '@ant-design/icons-vue'
import { defineProps, defineEmits } from 'vue'
import { Tag } from 'ant-design-vue'
import { h } from 'vue'
import { CalendarOutlined } from '@ant-design/icons-vue'


// Định nghĩa props
const props = defineProps({
  semesters: Array,
  pagination: Object,
  totalPages: Number
})
const emit = defineEmits(['edit', 'page-change', 'add', 'change-status'])

// Định nghĩa columns bảng
const columns = [
  {
    title: 'STT',
    key: 'orderNumber',
    dataIndex: 'orderNumber',
    align: 'center',
    width: 60,
    fixed: 'left'
  },
  { title: 'Tên học kỳ', key: 'semesterName', dataIndex: 'semesterName', align: 'center' },
  { title: 'Năm học', key: 'year', dataIndex: 'year', align: 'center' },
  { title: 'Ngày bắt đầu', key: 'startTime', dataIndex: 'startTime', align: 'center' },
  { title: 'Ngày kết thúc', key: 'endTime', dataIndex: 'endTime', align: 'center' },
  { title: 'Block 1', key: 'block1', dataIndex: 'block1', align: 'center' },
  { title: 'Block 2', key: 'block2', dataIndex: 'block2', align: 'center' },
  {
    title: 'Trạng thái',
    key: 'status',
    dataIndex: 'status',
    align: 'center',
    customRender: ({ text }) => {
      const statusNum = Number(text)
      return h(
        Tag,
        {
          color: statusNum === 0 ? 'green' : 'red'
        },
        () => (statusNum === 0 ? 'Hoạt động' : 'Ngừng hoạt động')
      )
    }
  },
  {
    title: 'Hành động',
    key: 'action',
    dataIndex: 'action',
    align: 'center',
    width: 120,
    fixed: 'right'
  }
]

// Định dạng ngày
function formatDate(ts) {
  if (!ts) return ''
  const d = new Date(ts)
  return d.toLocaleDateString('vi-VN')
}

// Xử lý đổi trang
function handlePageChange(pagination) {
  emit('page-change', { page: pagination.current, pageSize: pagination.pageSize })
}
</script>

<style scoped>
.semester-row {
  font-size: 15px;
  line-height: 1.7;
  vertical-align: middle;
}

:deep(.ant-table-cell) {
  white-space: nowrap;
  min-width: 110px;
  text-align: center;
}

:deep(.ant-table-thead > tr > th) {
  background: #f9fafb;
  font-weight: 600;
  font-size: 15px;
  text-align: center;
}

:deep(.ant-table-tbody > tr > td) {
  padding: 10px 8px;
  font-size: 15px;
  text-align: center;
}
</style>
