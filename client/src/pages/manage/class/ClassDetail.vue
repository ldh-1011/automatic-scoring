<template>
  <div class="class-subject-detail">
    <div class="flex items-center justify-between mb-6">
      <div class="flex items-center gap-3">
        <a-button @click="router.go(-1)" type="text" class="text-gray-500">
          <template #icon>
            <ArrowLeftOutlined />
          </template>
        </a-button>
        <h2 class="text-xl font-semibold">Chi tiết lớp môn</h2>
      </div>
    </div>

    <!-- Header Info -->
    <div v-if="classSubject" class="mb-6 p-4 bg-white rounded-lg shadow-sm border">
      <h3 class="text-lg font-semibold mb-3">Thông tin lớp môn</h3>
      <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
        <div>
          <label class="text-sm font-medium text-gray-500">Mã lớp môn</label>
          <p class="text-base">{{ classSubject.classSubjectCode }}</p>
        </div>
        <div>
          <label class="text-sm font-medium text-gray-500">Tên môn học</label>
          <p class="text-base">{{ classSubject.subjectName }}</p>
        </div>
        <div>
          <label class="text-sm font-medium text-gray-500">Ca học</label>
          <p class="text-base">{{ classSubject.study }}</p>
        </div>
        <div>
          <label class="text-sm font-medium text-gray-500">Block + Kỳ học</label>
          <p class="text-base">{{ classSubject.blockSemesterName }}</p>
        </div>
        <div>
          <label class="text-sm font-medium text-gray-500">Cơ sở</label>
          <p class="text-base">{{ classSubject.facilityName }}</p>
        </div>
        <div>
          <label class="text-sm font-medium text-gray-500">Trạng thái</label>
          <a-tag :color="getStatusColor(classSubject.status)">
            {{ getStatusText(classSubject.status) }}
          </a-tag>
        </div>
        <div>
          <label class="text-sm font-medium text-gray-500">Số sinh viên đã vào lớp</label>
          <p class="text-base">{{ classSubject?.enrolledStudents?.length || 0 }}</p>
        </div>
      </div>
    </div>

    <!-- Student Table -->
    <div class="bg-white rounded-lg shadow-sm border">
      <div class="p-4 border-b">
        <div class="flex justify-between items-center">
          <div class="flex items-center gap-2">
             <TeamOutlined style="font-size: 20px; color: #1890ff"/>
             <h3 class="text-lg font-semibold mb-0">Danh sách sinh viên</h3>
          </div>
          <div class="flex gap-2">
            <a-select v-model:value="studentFilter" placeholder="Lọc theo trạng thái" style="width: 150px" allowClear>
              <a-select-option value="enrolled">Đã vào lớp</a-select-option>
              <a-select-option value="not-enrolled">Chưa vào lớp</a-select-option>
            </a-select>
            <a-input v-model:value="searchText" placeholder="Tìm kiếm sinh viên..." style="width: 200px" allowClear>
              <template #prefix>
                <SearchOutlined />
              </template>
            </a-input>
          </div>
        </div>
      </div>

      <a-table :columns="studentColumns" :dataSource="filteredStudents" :loading="loading" :pagination="{
        current: studentPagination.current,
        pageSize: studentPagination.pageSize,
        total: filteredStudents.length,
        showSizeChanger: true,
        showQuickJumper: true,
        showTotal: (total, range) => `Hiển thị ${range[0]}-${range[1]} trong tổng số ${total} sinh viên`
      }" @change="handleStudentTableChange">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'studentCode'">
            <div class="font-medium">{{ record.studentCode }}</div>
          </template>

          <template v-else-if="column.key === 'studentName'">
            <div>{{ record.studentName }}</div>
          </template>

          <template v-else-if="column.key === 'isEnrolled'">
            <a-tag :color="record.isEnrolled ? 'green' : 'orange'">
              {{ record.isEnrolled ? 'Đã vào lớp' : 'Chưa vào lớp' }}
            </a-tag>
          </template>

          <template v-else-if="column.key === 'assignments'">
            <div class="space-y-1">
              <div v-for="assignment in record.assignments" :key="assignment.assignmentId"
                class="text-xs p-1 rounded border"
                :class="assignment.status === 'Đã nộp' ? 'bg-green-50 border-green-200' : 'bg-red-50 border-red-200'">
                <div class="font-medium">{{ assignment.assignmentName }}</div>
                <div class="text-gray-600">{{ assignment.status }}</div>
                <div v-if="assignment.submittedDate" class="text-gray-500">
                  {{ formatDate(assignment.submittedDate) }}
                </div>
              </div>
              <div v-if="!record.assignments || record.assignments.length === 0" class="text-gray-400 text-xs">
                Chưa có bài tập nào
              </div>
            </div>
          </template>
        </template>
      </a-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message, TableColumnsType } from 'ant-design-vue'
import { ArrowLeftOutlined, SearchOutlined, TeamOutlined } from '@ant-design/icons-vue'
import { classApi, type ClassSubjectDetailResponse } from '@/services/api/manage/class.api'

const route = useRoute()
const router = useRouter()

// State
const loading = ref(false)
const classSubjectId = ref(route.params.id as string)
const classSubject = ref<ClassSubjectDetailResponse | null>(null)
const allStudents = ref<any[]>([])
const studentFilter = ref<string>('')
const searchText = ref('')
const studentPagination = ref({
  current: 1,
  pageSize: 10
})

// Methods
const loadClassSubjectDetail = async (id: string) => {
  if (!id) {
    console.error('No ID provided to loadClassSubjectDetail')
    message.error('Không tìm thấy ID lớp học')
    router.push('/manage/class')
    return
  }

  try {
    loading.value = true
    // Call real API
    const response = await classApi.getClassSubjectDetailWithStudents(id)

    if (!response?.data) {
      throw new Error('No data returned from API')
    }

    classSubject.value = response.data

    // Process students data
    allStudents.value = [
      // Add enrolled students
      ...response.data.enrolledStudents.map(student => ({
        studentId: student.studentId,
        studentCode: student.studentCode,
        studentName: student.studentName,
        isEnrolled: true,
        assignments: student.assignments
      })),
      // Add non-enrolled students
      ...response.data.nonEnrolledStudents.map(student => ({
        studentId: student.studentId,
        studentCode: student.studentCode,
        studentName: student.studentName,
        isEnrolled: false,
        assignments: student.assignments
      }))
    ]
  } catch (error) {
    console.error('Error loading class subject detail:', error)
    message.error('Không thể tải thông tin lớp môn')
  } finally {
    loading.value = false
  }
}

// Watch for route changes
watch(() => route.params.id, (newId) => {
  if (!newId) {
    console.error('No class ID found in route params')
    message.error('Không tìm thấy ID lớp học')
    router.push('/manage/class')
    return
  }

  const id = newId as string
  if (id === 'undefined' || id === 'null') {
    console.error('Invalid class ID:', id)
    message.error('ID lớp học không hợp lệ')
    router.push('/manage/class')
    return
  }

  classSubjectId.value = id
  loadClassSubjectDetail(id)
}, { immediate: true })

// Computed
const filteredStudents = computed(() => {
  let students = [...allStudents.value]

  // Filter by enrollment status
  if (studentFilter.value) {
    if (studentFilter.value === 'enrolled') {
      students = students.filter(s => s.isEnrolled)
    } else if (studentFilter.value === 'not-enrolled') {
      students = students.filter(s => !s.isEnrolled)
    }
  }

  // Search by student code or name
  if (searchText.value) {
    const search = searchText.value.toLowerCase()
    students = students.filter(s =>
      s.studentCode.toLowerCase().includes(search) ||
      s.studentName.toLowerCase().includes(search)
    )
  }

  return students
})

// Columns for student table
const studentColumns: TableColumnsType = [
  {
    title: 'Mã SV',
    dataIndex: 'studentCode',
    key: 'studentCode',
    width: 120,
    sorter: (a: any, b: any) => a.studentCode.localeCompare(b.studentCode),
    showSorterTooltip: { title: 'Nhấn để sắp xếp' }
  },
  {
    title: 'Họ tên',
    dataIndex: 'studentName',
    key: 'studentName',
    sorter: (a: any, b: any) => a.studentName.localeCompare(b.studentName),
    showSorterTooltip: { title: 'Nhấn để sắp xếp' }
  },
  {
    title: 'Trạng thái',
    dataIndex: 'isEnrolled',
    key: 'isEnrolled',
    width: 120,
    align: 'center'
  },
  {
    title: 'Bài tập',
    dataIndex: 'assignments',
    key: 'assignments',
    width: 300
  }
]


const handleStudentTableChange = (pagination: any) => {
  studentPagination.value.current = pagination.current
  studentPagination.value.pageSize = pagination.pageSize
}

const getStatusText = (status: number) => {
  switch (status) {
    case 0: return 'Sắp diễn ra'
    case 1: return 'Đang diễn ra'
    case 2: return 'Đã kết thúc'
    default: return 'Không xác định'
  }
}

const getStatusColor = (status: number) => {
  switch (status) {
    case 0: return 'blue'
    case 1: return 'green'
    case 2: return 'red'
    default: return 'default'
  }
}

const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleDateString('vi-VN')
}

// Initial load is handled by the route watcher
</script>

<style scoped>
.class-subject-detail {
  padding: 16px;
}

.ant-tag {
  margin-right: 0;
}

.ant-table {
  margin-top: 16px;
}
</style>
