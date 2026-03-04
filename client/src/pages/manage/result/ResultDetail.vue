<template>
  <BreadcrumbDefault label="Quản lý kết quả chi tiết">
    <ResultDetailFilter @filter="handleFilter" />

    <ResultDetailTable :data="data" :page="page" :size="size" :total-items="totalItems" @page-change="handlePageChange"
      @view="handleView" @delete="handleDelete" />
  </BreadcrumbDefault>
</template>

<script lang="ts" setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Modal, message } from 'ant-design-vue'
import BreadcrumbDefault from '@/components/custom/Div/BreadcrumbDefault.vue'
import ResultDetailFilter from './ResultDetailFilter.vue'
import ResultDetailTable from './ResultDetailTable.vue'
import {
  getAllStudents,
  deleteAssignment,
  ResultAssignmentResponse
} from '@/services/api/manage/result.api'

const route = useRoute()

const data = ref<ResultAssignmentResponse[]>([])
const page = ref(1) // 1-based
const size = ref(10)
const totalItems = ref(0)
const filterParams = ref<any>({})

// fetch API
const fetchData = async () => {
  try {
    const classSubjectCode = route.params.classSubjectCode as string
    const res = await getAllStudents(classSubjectCode, {
      // FE gửi 1-based, BE tự -1
      page: page.value,
      size: size.value,
      ...filterParams.value
    })

    data.value = res.data.data.data
    totalItems.value = res.data.data.totalElements

    page.value = res.data.data.currentPage + 1
  } catch (error) {
    console.error('Lỗi khi load dữ liệu student:', error)
  }
}

// lần đầu load
onMounted(() => {
  fetchData()
})

// đổi trang
const handlePageChange = (pagination: { page: number; pageSize: number }) => {
  page.value = pagination.page
  size.value = pagination.pageSize
  fetchData()
}

// filter
const handleFilter = (params: any) => {
  filterParams.value = params
  page.value = 1
  fetchData()
}

// xem chi tiết
const handleView = (id: string) => {
  console.log('Xem chi tiết id:', id)
}

// xóa
const handleDelete = (id: string) => {
  Modal.confirm({
    title: 'Xác nhận',
    content: 'Bạn có chắc chắn muốn xóa kết quả này?',
    okText: 'Xóa',
    cancelText: 'Hủy',
    async onOk() {
      try {
        const res = await deleteAssignment(id)

        if (res.status === 200 && res.data.status === 'OK') {
          message.success(res.data.message || 'Xóa thành công')

          if (data.value.length === 1 && page.value > 1) {
            page.value = page.value - 1
          }

          await fetchData()
        } else {
          message.error(res.data.message || 'Xóa thất bại')
        }
      } catch (e) {
        console.error('Lỗi khi xóa:', e)
        message.error('Có lỗi khi xóa')
      }
    }
  })
}

</script>
