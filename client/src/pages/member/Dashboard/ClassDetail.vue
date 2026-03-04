<template>
  <DivCustom label="Chi tiết lớp học" customClasses="mt-5">
    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
      <!-- Card thông tin lớp -->
      <DivCustom label="Thông tin lớp" customClasses="">
        <div class="grid grid-cols-1 gap-4 p-4">
          <div v-if="loading" class="text-center text-gray-500">Đang tải...</div>
          <div v-else-if="error" class="text-center text-red-500">{{ error }}</div>
          <template v-else>
            <div class="flex justify-between">
              <span class="font-semibold">Mã lớp:</span>
              <span>{{ classDetail.classCode || '-' }}</span>
            </div>
            <div class="flex justify-between">
              <span class="font-semibold">Tên lớp:</span>
              <span>{{ classDetail.className || '-' }}</span>
            </div>
            <div class="flex justify-between">
              <span class="font-semibold">Giảng viên:</span>
              <span>{{ classDetail.teacher || '-' }}</span>
            </div>
            <div class="flex justify-between">
              <span class="font-semibold">Block:</span>
              <span>{{ classDetail.block || '-' }}</span>
            </div>
            <div class="flex justify-between">
              <span class="font-semibold">Cơ sở:</span>
              <span>{{ classDetail.facility || '-' }}</span>
            </div>
            <div class="flex justify-between">
              <span class="font-semibold">Học kỳ:</span>
              <span>{{ classDetail.semester || '-' }}</span>
            </div>
            <div class="flex justify-between">
              <span class="font-semibold">Năm:</span>
              <span>{{ classDetail.year ?? '-' }}</span>
            </div>
            <div class="flex justify-between">
              <span class="font-semibold">Ca học:</span>
              <span>{{ classDetail.shift || '-' }}</span>
            </div>
            <!--          <div class="flex justify-between">-->
            <!--            <span class="font-semibold">Thứ:</span>-->
            <!--            <span>{{ classDetail.day ?? '-' }}</span>-->
            <!--          </div>-->
            <div class="flex justify-between">
              <span class="font-semibold">Trạng thái:</span>
              <a-tag :color="classDetail.status === 0 ? 'green' : 'red'">
                {{ classDetail.status === 0 ? 'Hoạt động' : 'Đã kết thúc' }}
              </a-tag>
            </div>
          </template>
        </div>
      </DivCustom>
      <!-- Card bài tập -->
      <DivCustom label="Bài tập" customClasses="">
        <a-table :columns="columns" :data-source="assignments" :pagination="false">
          <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'status'">
              <a-tag :color="record.status === 'COMPLETED' ? 'green' : 'orange'">
                {{ record.status === 'COMPLETED' ? 'Hoàn thành' : 'Chưa nộp' }}
              </a-tag>
            </template>
          </template>
        </a-table>
      </DivCustom>
    </div>
  </DivCustom>
</template>

<script setup lang="ts">
import DivCustom from '@/components/custom/Div/DivCustom.vue'
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import request from '@/services/request'

const classDetail = ref({
  classCode: '',
  className: '',
  teacher: '',
  block: '',
  facility: '',
  semester: '',
  year: undefined as number | undefined,
  shift: '',
  day: undefined as number | undefined,
  status: 0 as number
})

const columns = [
  { title: 'Tên bài', key: 'name', dataIndex: 'name', align: 'center' },
  // { title: 'Hạn', key: 'deadline', dataIndex: 'deadline', align: 'center' },
  { title: 'Trạng thái', key: 'status', dataIndex: 'status', align: 'center' }
]

const assignments = ref([])
const loading = ref(false)
const error = ref('')

const route = useRoute()
onMounted(async () => {
  loading.value = true
  error.value = ''
  try {
    const id = route.params.id as string
    const res = await request.get(`/member/dashboard/classes/${id}`)
    const data = res.data?.data
    if (data) {
      classDetail.value = {
        classCode: data.classCode,
        className: data.className,
        teacher: data.teacher,
        block: data.block,
        facility: data.facility,
        semester: data.semester,
        year: data.year,
        shift: data.shift,
        day: data.day,
        status: data.status ?? 0
      }
    }
    // Load assignments for this class (optional usage later)
    try {
      const assignRes = await request.get(`/member/dashboard/classes/${id}/assignments`, { params: { page: 0, size: 200 } })
      const page = assignRes.data?.data
      assignments.value = page?.content ?? []
    } catch (_) { }
  } catch (e: any) {
    console.error('Load class detail failed', e)
    error.value = e?.response?.data?.message || 'Không thể tải chi tiết lớp học'
  } finally {
    loading.value = false
  }
})
</script>