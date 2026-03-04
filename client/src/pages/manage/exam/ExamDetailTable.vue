<template>
  <div>
    <div class="flex justify-end mb-3">
      <a-tooltip title="Thêm bài thi">
        <a-button type="primary" @click="$emit('add')" style="
            background-color: #e6f4ff !important;
            color: #183153 !important;
            border: none !important;
            font-weight: 500 !important;
          ">
          Thêm bài thi
        </a-button>
      </a-tooltip>
    </div>

    <a-table :columns="props.columns || defaultColumns" :data-source="props.data" row-key="id" bordered :pagination="{
      current: props.page,
      pageSize: props.size,
      total: props.totalItems,
      showSizeChanger: true,
      pageSizeOptions: ['10', '20', '30']
    }" :scroll="{ x: 'max-content' }" @change="handlePageChange">
      <template #bodyCell="{ column, record, index }">
        <!-- STT -->
        <template v-if="column.key === 'index'">
          {{ (props.page - 1) * props.size + index + 1 }}
        </template>

        <!-- Trạng thái -->
        <template v-else-if="column.key === 'status'">
          <a-tag :color="record.status === 0 ? 'green' : 'red'">
            {{ record.status === 0 ? "Hoạt động" : "Không hoạt động" }}
          </a-tag>
        </template>

        <!-- Hành động -->
        <template v-else-if="column.key === 'action'">
          <div class="flex items-center gap-1 justify-center">
            <!-- Sửa -->
            <a-tooltip title="Sửa">
              <a-button @click="$emit('edit', record.id)" class="flex items-center justify-center w-8 h-8" style="
                    background-color: #fbe0fc !important; /* Màu nền xanh nhạt */
                    color: #bf63ed !important;
                    border: none !important;
                  ">
                <EditOutlined />
              </a-button>
            </a-tooltip>

            <!-- Xem đáp án -->
            <a-tooltip title="Xem đáp án">
              <a-button @click="$emit('view-answer', record.id, record.examPaperCode)"
                class="flex items-center justify-center w-8 h-8" style="    background-color: rgb(254, 249, 195) !important;
    color: rgb(249, 104, 7) !important;
    border: none !important;">
                <EyeOutlined />
              </a-button>
            </a-tooltip>

            <!-- Đổi trạng thái -->
            <a-tooltip title="Đổi trạng thái">
              <a-button @click="$emit('toggle-status', record.id)" class="flex items-center justify-center w-8 h-8"
                style="
                  background-color: #e0f2fe !important; /* xanh nhạt */
                  color: #0369a1 !important;            /* xanh đậm */
                  border: none !important;">
                <SyncOutlined />
              </a-button>
            </a-tooltip>
          </div>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { defineProps, defineEmits } from "vue"
import { EditOutlined, SyncOutlined, EyeOutlined } from "@ant-design/icons-vue"
import type { TestExamPaperResponse } from "@/services/api/manage/exam.api.ts"

const props = defineProps<{
  data: TestExamPaperResponse[]
  page: number
  size: number
  totalItems: number
  columns?: any[]
}>()

const defaultColumns = [
  { title: "STT", key: "index", width: 60, align: "center" },
  { title: "Mã bài thi", dataIndex: "examPaperCode", key: "examPaperCode", align: "left" },
  { title: "Đường dẫn", dataIndex: "path", key: "path", align: "left" },
  { title: "Trạng thái", dataIndex: "status", key: "status", align: "center", width: 120 },
  { title: "Hành động", key: "action", align: "center", width: 180, fixed: "right" }
]

const emit = defineEmits(["page-change", "edit", "add", "toggle-status", "view-answer"])

const handlePageChange = (pagination: any) => {
  emit("page-change", { page: pagination.current, pageSize: pagination.pageSize })
}
</script>
