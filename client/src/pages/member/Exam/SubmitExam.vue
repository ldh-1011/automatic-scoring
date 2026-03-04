<template>
  <div class="submit-exam-card">
    <!-- Header với icon -->
    <div class="card-header">
      <i class="fa fa-file-text-o text-lg mr-2" />
      <h2 class="card-title">
        Nộp bài thi - <span class="text-blue-600">Lớp: {{ className }}</span>
      </h2>
    </div>

    <div class="card-body">
      <!-- Tabs -->
      <div v-if="submittedAt" class="tabs-container">
        <button 
          @click="activeTab = 'info'" 
          :class="['tab-button', activeTab === 'info' && 'tab-button-active']"
        >
          <i class="fa fa-info-circle mr-2" />
          Thông tin nộp bài
        </button>
        <button 
          v-if="assignmentId" 
          @click="activeTab = 'detail'" 
          :class="['tab-button', activeTab === 'detail' && 'tab-button-active']"
        >
          <i class="fa fa-eye mr-2" />
          Xem chi tiết
        </button>
      </div>

      <!-- Tab content -->
      <div v-if="activeTab === 'info'" class="tab-content">
        <div class="submission-info">
          <div class="info-item success">
            <i class="fa fa-check-circle mr-2" />
            Đã nộp bài vào lúc:
            <span class="info-value">{{ formatDate(submittedAt) }}</span>
          </div>
          <div v-if="score !== null && score !== undefined" class="info-item score">
            <i class="fa fa-bar-chart mr-2" />
            Điểm: <span class="info-value">{{ score }} / 10</span>
          </div>
        </div>
      </div>

      <div v-else-if="activeTab === 'detail' && assignmentId" class="tab-content">
        <AssignmentDetail :assignment-id="assignmentId" />
      </div>

      <!-- Form nộp bài (nếu chưa nộp) -->
      <div v-else class="submit-form">
        <!-- Link bài kiểm tra -->
        <div class="form-group">
          <label class="form-label">
            <i class="fa fa-link mr-2" />
            Link bài kiểm tra:
          </label>
          <div v-if="examFileUrl">
            <a 
              :href="examFileUrl" 
              target="_blank" 
              class="exam-link"
            >
              <i class="fa fa-external-link mr-2" />
              Xem đề thi
            </a>
          </div>
          <div v-else class="no-exam">
            <i class="fa fa-exclamation-triangle mr-2" />
            Chưa có bài kiểm tra nào
          </div>
        </div>

        <!-- Button tải template -->
        <div v-if="examFileUrl" class="form-group">
          <button 
            @click="handleDownloadTemplate"
            class="btn btn-download"
          >
            <i class="fa fa-download mr-2" />
            Tải template
          </button>
        </div>

        <!-- Upload file -->
        <div class="form-group">
          <label for="fileUpload" class="form-label">
            <i class="fa fa-folder-open mr-2" />
            Chọn file bài làm:
          </label>
          <input 
            id="fileUpload" 
            type="file" 
            @change="handleFileChange" 
            :disabled="isSubmitting" 
            class="file-input" 
          />
        </div>

        <!-- Button nộp bài -->
        <div class="form-actions">
          <button 
            @click="submitExam" 
            :disabled="!selectedFile || isSubmitting"
            class="btn btn-submit"
          >
            <i :class="isSubmitting ? 'fa fa-spinner fa-spin mr-2' : 'fa fa-upload mr-2'" />
            {{ isSubmitting ? 'Đang nộp...' : 'Nộp bài thi' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { downloadExamQuestions, uploadExamAssignment } from '@/services/api/member/exam.api'
import AssignmentDetail from './ExamDetail.vue'

const props = defineProps<{
  classId: string | number
  className: string
  examId?: string | null
  examFileUrl?: string | null
  submissionDate?: string | null
  score?: number | null
  assignmentId?: string | null
}>()

const emit = defineEmits(["submitted"])

const selectedFile = ref<File | null>(null)
const isSubmitting = ref(false)
const submittedAt = ref<string | null>(props.submissionDate ?? null)
const activeTab = ref<'info' | 'detail' | null>(submittedAt.value ? 'info' : null)

function handleFileChange(event: Event) {
  const target = event.target as HTMLInputElement
  selectedFile.value = target.files?.[0] ?? null
}

async function submitExam() {
  if (!selectedFile.value || !props.examId) return
  isSubmitting.value = true

  const formData = new FormData()
  formData.append('file', selectedFile.value)
  formData.append('examPaperId', props.examId)
  formData.append('classSubjectId', String(props.classId))

  try {
    await uploadExamAssignment(formData)
    submittedAt.value = new Date().toISOString()
    selectedFile.value = null
    activeTab.value = 'info'
    emit("submitted")
    alert(`✅ Đã nộp bài cho lớp ${props.className}`)
  } catch (err) {
    console.error(err)
    alert('❌ Lỗi khi nộp bài!')
  } finally {
    isSubmitting.value = false
  }
}

async function handleDownloadTemplate() {
  if (!props.examId) return alert('⚠️ Không có examId để tải file')

  try {
    const { blob, filename } = await downloadExamQuestions(props.examId)
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', filename)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  } catch (err) {
    console.error(err)
    alert('❌ Lỗi khi tải template')
  }
}

function formatDate(dateStr: string | null): string {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString()
}
</script>

<style scoped>
.submit-exam-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  border: 1px solid #f0f0f0;
  margin-bottom: 20px;
  overflow: hidden;
}

.card-header {
  background: #fafafa;
  border-bottom: 1px solid #f0f0f0;
  padding: 16px 24px;
  display: flex;
  align-items: center;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #22336b;
  margin: 0;
}

.card-body {
  padding: 24px;
}

/* Tabs */
.tabs-container {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 12px;
}

.tab-button {
  padding: 8px 16px;
  border: none;
  border-radius: 8px;
  background: #f5f6fa;
  color: #22336b;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
}

.tab-button:hover {
  background: #e5e8ef;
}

.tab-button-active {
  background: #1890ff;
  color: white;
}

.tab-content {
  animation: fadeIn 0.3s;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

/* Submission Info */
.submission-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  padding: 12px 16px;
  border-radius: 8px;
  font-weight: 500;
  display: flex;
  align-items: center;
}

.info-item.success {
  background: #f6ffed;
  color: #52c41a;
  border: 1px solid #b7eb8f;
}

.info-item.score {
  background: #e6f7ff;
  color: #1890ff;
  border: 1px solid #91d5ff;
}

.info-value {
  font-weight: 600;
  margin-left: 8px;
}

/* Form */
.submit-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  font-weight: 600;
  color: #22336b;
  font-size: 15px;
  display: flex;
  align-items: center;
}

.exam-link {
  color: #1890ff;
  text-decoration: none;
  font-weight: 500;
  display: inline-flex;
  align-items: center;
  transition: color 0.2s;
}

.exam-link:hover {
  color: #40a9ff;
  text-decoration: underline;
}

.no-exam {
  color: #faad14;
  font-style: italic;
  display: flex;
  align-items: center;
}

.file-input {
  display: block;
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #e5e8ef;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: border-color 0.2s;
}

.file-input:hover:not(:disabled) {
  border-color: #1890ff;
}

.file-input:disabled {
  background: #f5f5f5;
  cursor: not-allowed;
}

/* Buttons */
.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 8px;
  font-weight: 500;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.btn-download {
  background: #52c41a;
  color: white;
  align-self: flex-start;
}

.btn-download:hover {
  background: #73d13d;
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(82, 196, 26, 0.3);
}

.btn-submit {
  background: #1890ff;
  color: white;
  align-self: flex-end;
}

.btn-submit:hover:not(:disabled) {
  background: #40a9ff;
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(24, 144, 255, 0.3);
}

.btn-submit:disabled {
  background: #d9d9d9;
  cursor: not-allowed;
  transform: none;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 8px;
}
</style>
