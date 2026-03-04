<template>
  <div class="exam-outer-card">
    <div class="exam-title">
      <i class="fa fa-graduation-cap text-lg mr-2" />
      Bài thi
    </div>

    <!-- Bộ lọc -->
    <ExamFilter v-model="filters" @filter="fetchData" />

    <!-- Loading hoặc danh sách -->
    <div v-if="isLoading" class="loading-state">
      <i class="fa fa-spinner fa-spin mr-2" />
      Đang tải dữ liệu...
    </div>
    <div v-else-if="examList.length === 0" class="empty-state">
      <i class="fa fa-inbox mr-2" />
      Không có lớp nào
    </div>

    <!-- Danh sách bài thi -->
    <div v-else class="exam-list">
      <SubmitExam 
        v-for="exam in examList" 
        :key="exam.classSubjectId" 
        :class-id="exam.classSubjectId"
        :class-name="`${exam.subjectCode} - ${exam.classSubjectCode}`" 
        :exam-id="exam.examId"
        :exam-file-url="exam.examFileUrl" 
        :submission-date="exam.submissionDate" 
        :score="exam.score"
        :assignment-id="exam.id" 
        @submitted="fetchData" 
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import SubmitExam from './SubmitExam.vue'
import ExamFilter from './ExamFilter.vue'
import { getMyClassSubjects } from '@/services/api/member/exam.api'
import type {
  StudentClassSubjectRequest,
  StudentClassSubjectResponse,
} from '@/services/api/member/exam.api'

const filters = ref<StudentClassSubjectRequest>({
  subjectCode: '',
  classSubjectCode: '',
  status: '',
})

const examList = ref<StudentClassSubjectResponse[]>([])
const isLoading = ref(false)

const fetchData = async () => {
  try {
    isLoading.value = true
    const res = await getMyClassSubjects(filters.value)
    examList.value = res?.data?.data ?? []
    console.log('✅ Danh sách lớp đã tải:', examList.value)
  } catch (err) {
    console.error('❌ Lỗi khi tải danh sách lớp:', err)
  } finally {
    isLoading.value = false
  }
}

onMounted(fetchData)
</script>

<style scoped>
.exam-outer-card {
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 2px 8px #e5e8ef;
  padding: 32px;
  margin: 24px;
}

.exam-title {
  font-size: 22px;
  font-weight: bold;
  margin-bottom: 28px;
  color: #22336b;
  display: flex;
  align-items: center;
}

.loading-state,
.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #8c8c8c;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.exam-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
</style>
