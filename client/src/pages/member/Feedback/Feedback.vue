<template>
  <div class="min-h-screen bg-white">
    <div class="container mx-auto px-4 py-8">
      <!-- Header -->
      <div class="text-center mb-8 animate-fade-in">
        <h1 class="text-4xl font-bold text-gray-800 mb-2">
          <i class="fa fa-comments-o mr-3"></i>
          Phản hồi và nhận xét
        </h1>
        <p class="text-gray-600 text-lg">Xem kết quả và gửi yêu cầu phúc khảo điểm số</p>
      </div>

      <div class="max-w-6xl mx-auto grid grid-cols-1 lg:grid-cols-2 gap-8">
        <!-- Kết Quả Thi -->
        <div class="bg-white rounded-2xl p-6 card-shadow animate-fade-in">
          <div class="flex items-center mb-6">
            <div class="bg-blue-100 p-3 rounded-full mr-4">
              <i class="fa fa-file-text-o text-2xl text-blue-600"></i>
            </div>
            <h2 class="text-2xl font-bold text-gray-800">Kết quả bài thi của bạn</h2>
          </div>

          <div v-if="selectedAssignment" class="space-y-4 mb-6">
            <div class="bg-gray-50 p-4 rounded-lg">
              <div class="flex justify-between items-center mb-2">
                <span class="font-semibold text-gray-700">Môn học:</span>
                <span class="text-gray-900">{{ selectedAssignment.subjectName }}</span>
              </div>
              <div class="flex justify-between items-center mb-2">
                <span class="font-semibold text-gray-700">Mã môn:</span>
                <span class="text-gray-900">{{ selectedAssignment.subjectCode }}</span>
              </div>
              <div class="flex justify-between items-center mb-2">
                <span class="font-semibold text-gray-700">Ngày thi:</span>
                <span class="text-gray-900">{{ formatDate(selectedAssignment.examDate) }}</span>
              </div>
              <div class="flex justify-between items-center">
                <span class="font-semibold text-gray-700">Hình thức:</span>
                <span class="text-gray-900">{{ selectedAssignment.examType }}</span>
              </div>
            </div>

            <div class="bg-gradient-to-r from-blue-50 to-indigo-50 p-6 rounded-lg border-l-4 border-blue-500">
              <div class="text-center">
                <div class="text-4xl font-bold text-blue-600 mb-2">
                  {{ selectedAssignment.currentScore }}
                </div>
                <div class="text-gray-600 font-medium">Điểm số hiện tại</div>
              </div>
            </div>
          </div>

          <div v-else class="text-center py-8">
            <div class="text-gray-500 mb-4">
              <svg class="w-16 h-16 mx-auto mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                  d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z">
                </path>
              </svg>
              <p>Chọn một bài thi để xem kết quả</p>
            </div>
          </div>
        </div>

        <!-- Form Phúc Khảo -->
        <div class="bg-white rounded-2xl p-6 card-shadow animate-fade-in">
          <div class="flex items-center mb-6">
            <div class="bg-orange-100 p-3 rounded-full mr-4">
              <i class="fa fa-pencil-square-o text-2xl text-orange-600"></i>
            </div>
            <h2 class="text-2xl font-bold text-gray-800">Gửi yêu cầu phúc khảo</h2>
          </div>

          <a-form :model="feedbackForm" :rules="feedbackRules" @finish="handleSubmit" layout="vertical"
            class="space-y-4">
            <a-form-item label="Bài thi" name="assignmentId" required>
              <a-select v-model:value="feedbackForm.assignmentId" placeholder="Chọn bài thi cần phúc khảo"
                @change="onAssignmentChange" :loading="loadingAssignments">
                <a-select-option v-for="assignment in assignments" :key="assignment.assignmentId"
                  :value="assignment.assignmentId" :disabled="assignment.hasFeedback">
                  {{ assignment.subjectName }} - {{ assignment.examPaperCode }}
                  <span v-if="assignment.hasFeedback" class="text-red-500">(Đã có yêu cầu phúc khảo)</span>
                </a-select-option>
              </a-select>
            </a-form-item>

            <a-form-item label="Loại phúc khảo" name="feedbackType" required>
              <a-select v-model:value="feedbackForm.feedbackType" placeholder="Chọn loại phúc khảo">
                <a-select-option value="RECHECK_ALL">Phúc khảo toàn bộ bài thi</a-select-option>
                <a-select-option value="SPECIFIC_QUESTIONS">Phúc khảo câu hỏi cụ thể</a-select-option>
                <a-select-option value="CALCULATION_CHECK">Kiểm tra lại phép tính điểm</a-select-option>
              </a-select>
            </a-form-item>

            <a-form-item v-if="feedbackForm.feedbackType === 'SPECIFIC_QUESTIONS'" label="Câu hỏi cần phúc khảo"
              name="specificQuestions">
              <div class="grid grid-cols-2 gap-2">
                <label v-for="i in 15" :key="i" class="flex items-center">
                  <a-checkbox v-model:checked="selectedQuestions[i - 1]" :value="i" class="mr-2" />
                  Câu {{ i }}
                </label>
              </div>
            </a-form-item>

            <a-form-item label="Lý do phúc khảo" name="reason" required>
              <a-textarea v-model:value="feedbackForm.reason" :rows="4"
                placeholder="Vui lòng mô tả chi tiết lý do bạn muốn phúc khảo..." />
            </a-form-item>

            <a-form-item label="Tài liệu đính kèm (nếu có)">
              <a-upload v-model:file-list="fileList" :before-upload="beforeUpload" :max-count="1"
                accept=".pdf,.doc,.docx,.jpg,.png">
                <a-button>
                  <upload-outlined />
                  Chọn tệp
                </a-button>
              </a-upload>
              <p class="text-xs text-gray-500 mt-1">
                Hỗ trợ: PDF, DOC, DOCX, JPG, PNG (tối đa 5MB)
              </p>
            </a-form-item>

            <div class="bg-yellow-50 border-l-4 border-yellow-400 p-4 rounded">
              <div class="flex">
                <svg class="w-5 h-5 text-yellow-400 mr-2" fill="currentColor" viewBox="0 0 20 20">
                  <path fill-rule="evenodd"
                    d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z"
                    clip-rule="evenodd"></path>
                </svg>
                <!--                <div class="text-sm text-yellow-700">-->
                <!--                  <strong>Lưu ý:</strong> Phí phúc khảo là 50.000 VNĐ. Nếu kết quả phúc khảo có lợi-->
                <!--                  cho bạn, phí sẽ được hoàn lại.-->
                <!--                </div>-->
              </div>
            </div>

            <a-form-item>
              <a-button type="primary" html-type="submit" size="large" :loading="submitting"
                class="w-full bg-gradient-to-r from-blue-600 to-purple-600 border-none">
                📤 Gửi Yêu Cầu Phúc Khảo
              </a-button>
            </a-form-item>
          </a-form>
        </div>
      </div>

      <!-- Lịch Sử Phúc Khảo -->
      <div class="max-w-6xl mx-auto mt-8">
        <div class="bg-white rounded-2xl p-6 card-shadow animate-fade-in">
          <h2 class="text-2xl font-bold text-gray-800 mb-6 flex items-center">
            <i class="fa fa-history text-xl mr-3 text-blue-600"></i>
            Lịch sử phúc khảo
          </h2>

          <a-table :columns="historyColumns" :data-source="feedbackHistory" :pagination="pagination"
            :loading="loadingHistory" @change="handleTableChange" row-key="id">
            <template #bodyCell="{ column, record }">
              <template v-if="column.key === 'feedbakcStatus'">
                <a-tag :color="getStatusColor(record.status)">
                  {{ record.statusDisplay }}
                </a-tag>
              </template>
              <template v-else-if="column.key === 'result'">
                <span v-if="record.newScore !== null" class="font-semibold text-green-600">
                  {{ record.currentScore }} → {{ record.newScore }}
                </span>
                <span v-else-if="record.status === 'REJECTED'" class="text-red-600 font-semibold">Đã từ chối</span>
                <span v-else class="text-gray-500">Chờ kết quả</span>
              </template>
              <template v-else-if="column.key === 'action'">
                <a-button type="link" @click="viewFeedbackDetail(record)">Xem chi tiết</a-button>
              </template>
            </template>
          </a-table>
        </div>
      </div>

      <!-- Hướng Dẫn -->
      <div class="max-w-6xl mx-auto mt-8">
        <div class="bg-white rounded-2xl p-6 card-shadow animate-fade-in">
          <h2 class="text-2xl font-bold text-gray-800 mb-4 flex items-center">
            <svg class="w-6 h-6 mr-3 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path>
            </svg>
            Hướng Dẫn Phúc Khảo
          </h2>
          <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <h3 class="font-semibold text-gray-800 mb-2">📋 Quy trình phúc khảo:</h3>
              <ul class="text-gray-600 space-y-1 text-sm">
                <li>• Gửi yêu cầu trong vòng 7 ngày sau khi có kết quả</li>
                <!--                <li>• Nộp phí phúc khảo 50.000 VNĐ</li>-->
                <li>• Chờ xử lý trong 5-7 ngày làm việc</li>
                <li>• Nhận kết quả qua email và hệ thống</li>
              </ul>
            </div>
            <div>
              <h3 class="font-semibold text-gray-800 mb-2">⚠️ Lưu ý quan trọng:</h3>
              <ul class="text-gray-600 space-y-1 text-sm">
                <li>• Điểm sau phúc khảo có thể tăng, giảm hoặc giữ nguyên</li>
                <li>• Kết quả phúc khảo là cuối cùng</li>
                <li>• Hoàn phí nếu điểm tăng sau phúc khảo</li>
                <li>• Liên hệ phòng đào tạo nếu có thắc mắc</li>
              </ul>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Feedback Detail Modal -->
    <a-modal v-model:open="detailModalVisible" title="Chi tiết yêu cầu phúc khảo" width="800px" :footer="null">
      <div v-if="selectedFeedback" class="space-y-4">
        <div class="grid grid-cols-2 gap-4">
          <div>
            <label class="font-semibold text-gray-700">Môn học:</label>
            <p>{{ selectedFeedback.subjectName }}</p>
          </div>
          <div>
            <label class="font-semibold text-gray-700">Loại phúc khảo:</label>
            <p>{{ selectedFeedback.feedbackTypeDisplay }}</p>
          </div>
          <div>
            <label class="font-semibold text-gray-700">Trạng thái:</label>
            <a-tag :color="getStatusColor(selectedFeedback.status)">
              {{ selectedFeedback.statusDisplay }}
            </a-tag>
          </div>
          <div>
            <label class="font-semibold text-gray-700">Ngày gửi:</label>
            <p>{{ formatDateTime(selectedFeedback.submittedAt) }}</p>
          </div>
        </div>

        <div>
          <label class="font-semibold text-gray-700">Lý do phúc khảo:</label>
          <p class="mt-1 p-3 bg-gray-50 rounded">{{ selectedFeedback.reason }}</p>
        </div>

        <div v-if="selectedFeedback.specificQuestions">
          <label class="font-semibold text-gray-700">Câu hỏi cụ thể:</label>
          <p class="mt-1 p-3 bg-gray-50 rounded">{{ selectedFeedback.specificQuestions }}</p>
        </div>

        <div v-if="selectedFeedback.staffResponse">
          <label class="font-semibold text-gray-700">Phản hồi từ giảng viên:</label>
          <p class="mt-1 p-3 bg-blue-50 rounded">{{ selectedFeedback.staffResponse }}</p>
        </div>

        <div v-if="selectedFeedback.newScore !== null" class="bg-green-50 p-4 rounded-lg">
          <label class="font-semibold text-gray-700">Kết quả phúc khảo:</label>
          <p class="text-lg font-semibold text-green-600 mt-1">
            Điểm cũ: {{ selectedFeedback.currentScore }} → Điểm mới: {{ selectedFeedback.newScore }}
          </p>
        </div>
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { UploadOutlined } from '@ant-design/icons-vue'
import request from '@/services/request'

// Data
const assignments = ref<any[]>([])
const feedbackHistory = ref<any[]>([])
const selectedAssignment = ref<any>(null)
const selectedFeedback = ref<any>(null)
const detailModalVisible = ref(false)
const loadingAssignments = ref(false)
const loadingHistory = ref(false)
const submitting = ref(false)
const fileList = ref([])
const selectedQuestions = ref<boolean[]>(new Array(15).fill(false))

// Form data
const feedbackForm = reactive({
  assignmentId: null,
  feedbackType: null,
  reason: '',
  specificQuestions: ''
})

// Form rules
const feedbackRules = {
  assignmentId: [{ required: true, message: 'Vui lòng chọn bài thi!' }],
  feedbackType: [{ required: true, message: 'Vui lòng chọn loại phúc khảo!' }],
  reason: [{ required: true, message: 'Vui lòng nhập lý do phúc khảo!' }]
}

// Table columns
const historyColumns = [
  { title: 'Môn học', key: 'subjectName', dataIndex: 'subjectName' },
  {
    title: 'Ngày gửi',
    key: 'submittedAt',
    dataIndex: 'submittedAt',
    customRender: ({ text }: any) => formatDateTime(text)
  },
  { title: 'Loại phúc khảo', key: 'feedbackTypeDisplay', dataIndex: 'feedbackTypeDisplay' },
  { title: 'Trạng thái', key: 'feedbakcStatus', dataIndex: 'feedbakcStatus' },
  { title: 'Kết quả', key: 'result', dataIndex: 'result' },
  { title: 'Hành động', key: 'action', dataIndex: 'action' }
]

// Pagination
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: (total: number, range: [number, number]) => `${range[0]}-${range[1]} của ${total} mục`
})

// Methods
const fetchAssignments = async () => {
  loadingAssignments.value = true
  try {
    const res = await request.get('/member/feedback/assignments')
    assignments.value = res.data?.data || []
  } catch (error) {
    console.error('Error fetching assignments:', error)
    message.error('Không thể tải danh sách bài thi')
  } finally {
    loadingAssignments.value = false
  }
}

const fetchFeedbackHistory = async () => {
  loadingHistory.value = true
  try {
    const res = await request.get('/member/feedback/history', {
      params: {
        page: pagination.current - 1,
        size: pagination.pageSize
      }
    })
    const data = res.data?.data
    console.log('Fetched feedback history:', data)
    feedbackHistory.value = data?.content || []
    pagination.total = data?.totalElements || 0
  } catch (error) {
    console.error('Error fetching feedback history:', error)
    message.error('Không thể tải lịch sử phúc khảo')
  } finally {
    loadingHistory.value = false
  }
}

const onAssignmentChange = (assignmentId: string) => {
  selectedAssignment.value = assignments.value.find((a) => a.assignmentId === assignmentId)
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    const formData = {
      ...feedbackForm,
      specificQuestions:
        feedbackForm.feedbackType === 'SPECIFIC_QUESTIONS'
          ? JSON.stringify(
            selectedQuestions.value
              .map((checked, index) => (checked ? index + 1 : null))
              .filter(Boolean)
          )
          : null
    }

    await request.post('/member/feedback', formData)
    message.success('Gửi yêu cầu phúc khảo thành công!')

    // Reset form
    Object.assign(feedbackForm, {
      assignmentId: null,
      feedbackType: null,
      reason: '',
      specificQuestions: ''
    })
    selectedAssignment.value = null
    selectedQuestions.value = new Array(15).fill(false)
    fileList.value = []

    // Refresh data
    fetchAssignments()
    fetchFeedbackHistory()
  } catch (error: any) {
    console.error('Error submitting feedback:', error)
    message.error(error.response?.data?.message || 'Không thể gửi yêu cầu phúc khảo')
  } finally {
    submitting.value = false
  }
}

const viewFeedbackDetail = (feedback: any) => {
  selectedFeedback.value = feedback
  detailModalVisible.value = true
}

const handleTableChange = (pag: any) => {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  fetchFeedbackHistory()
}

const beforeUpload = (file: any) => {
  const isValidType = [
    'image/jpeg',
    'image/png',
    'application/pdf',
    'application/msword',
    'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
  ].includes(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isValidType) {
    message.error('Chỉ hỗ trợ file JPG, PNG, PDF, DOC, DOCX!')
    return false
  }
  if (!isLt5M) {
    message.error('File không được lớn hơn 5MB!')
    return false
  }
  return false // Prevent auto upload
}

const getStatusColor = (status: string) => {
  switch (status) {
    case 'PENDING':
      return 'orange'
    case 'APPROVED':
      return 'green'
    case 'REJECTED':
      return 'red'
    default:
      return 'default'
  }
}

const formatDate = (timestamp: number) => {
  if (!timestamp) return 'N/A'
  return new Date(timestamp).toLocaleDateString('vi-VN')
}

const formatDateTime = (dateTime: string) => {
  if (!dateTime) return 'N/A'
  return new Date(dateTime).toLocaleString('vi-VN')
}

// Lifecycle
onMounted(() => {
  fetchAssignments()
  fetchFeedbackHistory()
})
</script>

<style scoped>
.gradient-bg {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.card-shadow {
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
}

.animate-fade-in {
  animation: fadeIn 0.6s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
