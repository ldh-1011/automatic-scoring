<template>
  <a-modal :open="open" title="Chi tiết lớp môn" @cancel="closeModal" style="top: 20px" width="1200px">
    <div v-if="loading" class="text-center p-8">
      <a-spin size="large" />
      <p class="mt-4">Đang tải dữ liệu...</p>
    </div>

    <div v-else-if="detailData" class="space-y-6">
      <!-- Thông tin lớp môn -->
      <div class="bg-gray-50 p-4 rounded-lg">
        <h3 class="text-lg font-semibold mb-3">Thông tin lớp môn</h3>
        <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
          <div>
            <span class="font-medium text-gray-600">Mã lớp:</span>
            <p class="text-blue-600">{{ detailData.classSubjectCode }}</p>
          </div>
          <div>
            <span class="font-medium text-gray-600">Môn học:</span>
            <p>{{ detailData.subjectName }}</p>
          </div>
          <div>
            <span class="font-medium text-gray-600">Ca học:</span>
            <p>{{ formatShift(detailData.shift) }}</p>
          </div>
          <div>
            <span class="font-medium text-gray-600">Cơ sở:</span>
            <p>{{ detailData.facilityName }}</p>
          </div>
          <div class="col-span-2">
            <span class="font-medium text-gray-600">Block - Kỳ học:</span>
            <p>{{ detailData.blockSemesterName }}</p>
          </div>
          <div>
            <span class="font-medium text-gray-600">Trạng thái:</span>
            <a-tag :color="detailData.status === 1 ? 'green' : 'orange'">
              {{ detailData.status === 1 ? 'Đang hoạt động' : 'Không hoạt động' }}
            </a-tag>
          </div>
        </div>
      </div>

      <!-- Danh sách sinh viên đã đăng ký -->
      <div v-if="detailData.enrolledStudents.length > 0">
        <h3 class="text-lg font-semibold mb-3 text-green-600">
          Sinh viên đã đăng ký ({{ detailData.enrolledStudents.length }})
        </h3>
        <a-table :columns="studentColumns" :data-source="detailData.enrolledStudents" :pagination="false"
          :scroll="{ x: 'max-content' }" bordered size="small" row-key="studentId">
          <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'studentCode'">
              <span class="font-medium text-blue-600">{{ record.studentCode }}</span>
            </template>
            <template v-if="column.key === 'studentName'">
              <span>{{ record.studentName }}</span>
            </template>
            <template v-if="column.key === 'assignments'">
              <div class="space-y-1">
                <div v-for="assignment in record.assignments" :key="assignment.assignmentId"
                  class="flex items-center justify-between p-1 rounded"
                  :class="assignment.status === 'Đã nộp' ? 'bg-green-50' : 'bg-red-50'">
                  <span class="text-xs">{{ assignment.assignmentName }}</span>
                  <a-tag :color="assignment.status === 'Đã nộp' ? 'green' : 'red'" size="small">
                    {{ assignment.status }}
                  </a-tag>
                </div>
              </div>
            </template>
          </template>
        </a-table>
      </div>

      <!-- Danh sách sinh viên chưa đăng ký -->
      <div v-if="detailData.nonEnrolledStudents.length > 0">
        <h3 class="text-lg font-semibold mb-3 text-orange-600">
          Sinh viên chưa đăng ký ({{ detailData.nonEnrolledStudents.length }})
        </h3>
        <a-table :columns="studentColumns" :data-source="detailData.nonEnrolledStudents" :pagination="false"
          :scroll="{ x: 'max-content' }" bordered size="small" row-key="studentId">
          <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'studentCode'">
              <span class="font-medium text-blue-600">{{ record.studentCode }}</span>
            </template>
            <template v-if="column.key === 'studentName'">
              <span>{{ record.studentName }}</span>
            </template>
            <template v-if="column.key === 'assignments'">
              <div class="space-y-1">
                <div v-for="assignment in record.assignments" :key="assignment.assignmentId"
                  class="flex items-center justify-between p-1 rounded"
                  :class="assignment.status === 'Đã nộp' ? 'bg-green-50' : 'bg-red-50'">
                  <span class="text-xs">{{ assignment.assignmentName }}</span>
                  <a-tag :color="assignment.status === 'Đã nộp' ? 'green' : 'red'" size="small">
                    {{ assignment.status }}
                  </a-tag>
                </div>
              </div>
            </template>
          </template>
        </a-table>
      </div>

      <!-- Thống kê tổng quan -->
      <div class="bg-blue-50 p-4 rounded-lg">
        <h4 class="font-semibold mb-2">Thống kê tổng quan</h4>
        <div class="grid grid-cols-3 gap-4 text-center">
          <div>
            <div class="text-2xl font-bold text-blue-600">{{ detailData.enrolledStudents.length }}</div>
            <div class="text-sm text-gray-600">Đã đăng ký</div>
          </div>
          <div>
            <div class="text-2xl font-bold text-orange-600">{{ detailData.nonEnrolledStudents.length }}</div>
            <div class="text-sm text-gray-600">Chưa đăng ký</div>
          </div>
          <div>
            <div class="text-2xl font-bold text-gray-600">{{ detailData.enrolledStudents.length +
              detailData.nonEnrolledStudents.length }}</div>
            <div class="text-sm text-gray-600">Tổng cộng</div>
          </div>
        </div>
      </div>
    </div>

    <template #footer>
      <a-button @click="closeModal">Đóng</a-button>
    </template>
  </a-modal>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { toast } from 'vue3-toastify'
import { detailClassSubjectWithStudents, type ClassSubjectDetailViewResponse } from '@/services/api/admin/classsubject/ClassSubject.api'

const props = defineProps<{
  open: boolean
  classSubjectId: string | null
}>()

const emit = defineEmits(['close'])

const detailData = ref<ClassSubjectDetailViewResponse | null>(null)
const loading = ref(false)

const studentColumns = [
  {
    title: 'Mã SV',
    dataIndex: 'studentCode',
    key: 'studentCode',
    width: 100,
    align: 'center'
  },
  {
    title: 'Họ tên',
    dataIndex: 'studentName',
    key: 'studentName',
    width: 150
  },
  {
    title: 'Bài tập',
    dataIndex: 'assignments',
    key: 'assignments',
    width: 200
  }
]

const fetchDetail = async (id: string) => {
  try {
    loading.value = true
    const response = await detailClassSubjectWithStudents(id)
    if (response.success) {
      detailData.value = response.data
    } else {
      toast.error('Không thể tải thông tin chi tiết')
    }
  } catch (error) {
    console.error('Error fetching class subject detail:', error)
    toast.error('Có lỗi xảy ra khi tải dữ liệu')
  } finally {
    loading.value = false
  }
}

const closeModal = () => {
  detailData.value = null
  emit('close')
}

watch(
  [() => props.classSubjectId, () => props.open],
  ([id, open]) => {
    if (open && id) {
      fetchDetail(id)
    } else if (!open) {
      detailData.value = null
    }
  }
)

const formatShift = (shift: string) => {
  if (!shift) return ''
  if (shift.startsWith('CA')) {
    return shift.replace('CA', 'Ca ')
  }
  return shift
}
</script>

<style scoped>
.ant-tag {
  margin: 0;
}
</style>
