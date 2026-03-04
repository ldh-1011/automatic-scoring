<template>
  <DivCustomOld label="Danh sách lớp môn" customClasses="mt-5">
    <template #icon>
      <IdcardOutlined />
    </template>
    <template #extra>
      <div class="flex flex-wrap gap-2">
        <a-tooltip title="Thêm lớp môn học">
          <a-button type="primary" @click="$emit('add')" style="
            background-color: #e6f4ff !important;
            color: #183153 !important;
            border: none !important;
            font-weight: 500 !important;
          ">Thêm lớp môn học</a-button>
        </a-tooltip>
        <a-tooltip title="Import lớp môn">
          <a-button @click="$emit('open-modal-import-class-subject')" style="
            background-color: #e6f4ff !important;
            color: #183153 !important;
            border: none !important;
            font-weight: 500 !important;
          ">Import lớp môn</a-button>
        </a-tooltip>
        <a-tooltip title="Download template">
          <a-button @click="$emit('download-template-import')" style="
            background-color: #e6f4ff !important;
            color: #183153 !important;
            border: none !important;
            font-weight: 500 !important;
          ">Download template</a-button>
        </a-tooltip>
        <!-- <a-tooltip title="Xem lịch sử import">
          <a-button @click="$emit('history')">Xem lịch sử import</a-button>
        </a-tooltip> -->
      </div>
    </template>

    <a-table
      :columns="columns"
      :data-source="formattedData"
      :pagination="false"
      :scroll="{ x: 'max-content' }"
      bordered
      size="middle"
      rowKey="id"
    >
      <template #bodyCell="{ column, record, index }">
        <template v-if="column.key === 'order'">
          {{ (page - 1) * size + index + 1 }}
        </template>

        <template v-if="column.key === 'day'">
          {{ formatDate(record.day) }}
        </template>

        <template v-if="column.key === 'action'">
          <div class="flex items-center justify-center gap-2" >
            <a-tooltip title="Xem chi tiết">
              <a-button type="text" @click="$emit('view', record.id)"  class="flex items-center justify-center w-8 h-8"
                  style="    background-color: rgb(254, 249, 195) !important;
    color: rgb(249, 104, 7) !important;
    border: none !important;">
                <font-awesome-icon icon="eye" />
              </a-button>
            </a-tooltip>
            <a-tooltip title="Xoá lớp môn">
              <a-button type="text" danger @click="$emit('delete', record.id)"  class="flex items-center justify-center w-8 h-8"
                  style="
                    background-color: #fee2e2 !important;
                    color: #d81a6c !important;
                    border: none !important;
                  ">
                <font-awesome-icon icon="trash-alt" />
              </a-button>
            </a-tooltip>
          </div>
        </template>
      </template>
    </a-table>

    <div class="mt-4 flex justify-end">
      <a-pagination
        :current="page"
        :page-size="size"
        :total="totalItems"
        show-size-changer
        @change="(p, s) => $emit('page-change', { page: p, pageSize: s })"
      />
    </div>
  </DivCustomOld>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { FontAwesomeIcon } from '@fortawesome/vue-fontawesome'
import { faEye, faTrashAlt } from '@fortawesome/free-solid-svg-icons'
import { library } from '@fortawesome/fontawesome-svg-core'
import DivCustomOld from '@/components/custom/Div/DivCustomOld.vue'
import { IdcardOutlined } from '@ant-design/icons-vue'

library.add(faEye, faTrashAlt)

const props = defineProps<{
  data: any[]
  page: number
  size: number
  totalItems: number
}>()

defineEmits([
  'page-change',
  'add',
  'view',
  'delete',
  'open-modal-import-class-subject',
  'download-template-import',
  'download',
  'history'
])

// Cột hiển thị
const columns = [
  {
    title: 'STT',
    key: 'order',
    width: 50,
    align: 'center'
  },
  {
    title: 'Mã lớp học',
    dataIndex: 'classSubjectCode',
    key: 'classSubjectCode',
    align: 'center'
  },
  {
    title: 'Môn học',
    dataIndex: 'subjectName',
    key: 'subjectName',
    align: 'center'
  },
  {
    title: 'Ca',
    dataIndex: 'shift',
    key: 'shift',
    align: 'center'
  },
  {
    title: 'Ngày',
    dataIndex: 'day',
    key: 'day',
    align: 'center'
  },
  {
    title: 'Giảng viên',
    dataIndex: 'staffName',
    key: 'staffName',
    align: 'center'
  },
  {
    title: 'Bộ môn',
    dataIndex: 'departmentCode',
    key: 'departmentCode',
    align: 'center'
  },
  {
    title: 'Block',
    dataIndex: 'blockName',
    key: 'blockName',
    align: 'center'
  },
  {
    title: 'Cơ sở',
    dataIndex: 'facility',
    key: 'facility',
    align: 'center'
  },
  {
    title: 'Hành động',
    key: 'action',
    align: 'center',
    width: 120
  }
]

// Format ngày từ milliseconds
function formatDate(timestamp: number) {
  const date = new Date(timestamp)
  if (isNaN(date.getTime())) return 'Không xác định'
  return date.toLocaleDateString('vi-VN', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric'
  })
}

// Tạo danh sách hiển thị đúng với format bảng
const formattedData = computed(() =>
  props.data.map((item) => ({
    ...item
  }))
)
</script>

<style scoped>
/* Removed .ant-btn override to fix button colors */
</style>