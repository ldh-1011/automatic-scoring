<template>
  <DivCustom label="Danh sách lớp môn" customClasses="mt-5">
    <template #icon>
      <IdcardOutlined />
    </template>

    <div class="min-h-[360px]">
      <a-table :columns="columns" :data-source="classList" row-key="classSubjectId" bordered :pagination="{
        current: page,
        pageSize: size,
        total: totalItems,
        showSizeChanger: true,
        pageSizeOptions: ['10', '20', '30', '40', '50'],
        showTotal: (total) => `Tổng ${total} mục`
      }" :loading="loading" :scroll="{ x: 'max-content' }" @change="handlePageChange">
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
              <a-tooltip title="Xem chi tiết lớp môn">
                <a-button @click="handleViewDetail(record.classSubjectId)"
                  class="flex items-center justify-center w-8 h-8"
                  style="background-color: rgb(254, 249, 195) !important; color: rgb(249, 104, 7) !important; border: none !important;">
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
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import DivCustom from '@/components/custom/Div/DivCustom.vue'
import { TableColumnsType, message } from 'ant-design-vue'
import { EyeOutlined, IdcardOutlined } from '@ant-design/icons-vue'
import { classApi } from '@/services/api/manage/class.api'
import type { ClassSubjectResponse, ClassSubjectRequest } from '@/services/api/manage/class.api'

const props = defineProps<{
  filters: {
    subjectName: string
    classCode: string
    searchFacility: string
    status: string
  }
}>()

const router = useRouter()
const emit = defineEmits(['page-change', 'toggle-status'])

const page = ref(1)
const size = ref(10)
const totalItems = ref(0)
const loading = ref(false)
const classList = ref<ClassSubjectResponse[]>([])

const loadData = async () => {
  try {
    loading.value = true
    const params: any = {
      page: page.value - 1, // Backend uses 0-based page index
      size: size.value,
      facilityId: props.filters.searchFacility || undefined,
      status: parseInt(props.filters.status)
    }

    // Handle class code search (exact match)
    if (props.filters.classCode) {
      params.classSubjectCode = props.filters.classCode.trim()
    }

    // Handle subject name search (partial match)
    if (props.filters.subjectName) {
      params.subjectName = props.filters.subjectName.trim()
    }

    const response = await classApi.getClassSubjects(params)

    if (response?.data?.data) {
      // The backend returns ClassListResponse objects with correct field names
      classList.value = response.data.data.content as any
      totalItems.value = response.data.data.totalElements || 0
    } else {
      console.log('No data in response:', response)
      classList.value = []
      totalItems.value = 0
    }
  } catch (error) {
    console.error('Error loading class subjects:', error)
  } finally {
    loading.value = false
  }
}

// Watch for filter changes
watch(() => props.filters, () => {
  page.value = 1 // Reset to first page when filters change
  loadData()
}, { deep: true })

// Initial load
onMounted(() => {
  loadData()
})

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

const handleViewDetail = (classSubjectId: string) => {
  console.log('handleViewDetail called with:', classSubjectId)

  if (!classSubjectId) {
    console.error('No classSubjectId provided')
    message.error('Không tìm thấy ID lớp học')
    return
  }

  console.log('Navigating to class detail with ID:', classSubjectId)

  // Sử dụng path đầy đủ
  const targetPath = `/manage/class/${classSubjectId}`
  console.log('Navigating to path:', targetPath)

  router.push(targetPath)
    .then(() => {
      console.log('Navigation successful')
    })
    .catch((error) => {
      console.error('Navigation failed:', error)
      message.error('Không thể mở trang chi tiết lớp học')
    })
}

const handlePageChange = (pagination: any) => {
  page.value = pagination.current
  size.value = pagination.pageSize
  loadData()
}
</script>
