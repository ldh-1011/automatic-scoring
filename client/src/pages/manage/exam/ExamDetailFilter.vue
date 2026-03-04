<template>
  <div class="mb-4">
    <div class="flex gap-2 w-full">
      <a-input v-model:value="filters.examPaperCode" placeholder="Nhập mã đề" allow-clear @input="onSearch"
        class="flex-1" />

      <!-- Nút làm mới chỉ icon -->
      <a-tooltip title="Làm mới bộ lọc">

        <a-button @click="onReset" class="flex items-center justify-center" style="
            background-color: #e6f4ff !important;
            color: #183153 !important;
            border: none !important;
            font-weight: 500 !important;
          ">
          <template #icon>
            <ReloadOutlined />
          </template>
        </a-button>
      </a-tooltip>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive } from "vue"
import { ReloadOutlined } from "@ant-design/icons-vue"
import { debounce } from 'lodash'

const emit = defineEmits(["filter"])

const filters = reactive({ examPaperCode: "" })

const onSearch = debounce(() => {
  emit("filter", { ...filters })
}, 300)

const onReset = () => {
  filters.examPaperCode = ""
  emit("filter", { examPaperCode: "" }) // gửi rõ key
}
</script>
