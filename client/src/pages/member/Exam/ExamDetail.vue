<template>
  <div class="exam-detail-card">
    <div class="detail-header">
      <i class="fa fa-file-text mr-2" />
      <h1 class="detail-title">Bài thi đã nộp</h1>
    </div>

    <div class="detail-body">
      <table v-if="answers.length > 0" class="answer-table">
        <thead>
          <tr>
            <th>Câu hỏi</th>
            <th>Đáp án đã nộp</th>
            <th>Đáp án đúng</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="ans in answers" :key="ans.numberSentence">
            <td class="question-col">
              Câu {{ ans.numberSentence }}
            </td>
            <td class="student-answer">
              {{ ans.studentAnswers }}
            </td>
            <td class="correct-answer">
              {{ ans.correctAnswer }}
            </td>
          </tr>
        </tbody>
      </table>

      <div v-else class="empty-data">
        <i class="fa fa-info-circle mr-2" />
        Chưa có dữ liệu bài thi
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue"
import { getAssignmentDetails, type AssignmentDetailResponse } from "@/services/api/member/exam.api"

const props = defineProps<{
  assignmentId: string
}>()

const answers = ref<AssignmentDetailResponse[]>([])

onMounted(async () => {
  try {
    const res = await getAssignmentDetails(props.assignmentId)
    answers.value = res.data ?? []
  } catch (err) {
    console.error("❌ Lỗi khi tải chi tiết bài thi:", err)
  }
})
</script>

<style scoped>
.exam-detail-card {
  background: #fff;
  border-radius: 12px;
  border: 1px solid #f0f0f0;
  overflow: hidden;
}

.detail-header {
  background: #fafafa;
  border-bottom: 1px solid #f0f0f0;
  padding: 16px 20px;
  display: flex;
  align-items: center;
}

.detail-title {
  font-size: 18px;
  font-weight: 600;
  color: #22336b;
  margin: 0;
}

.detail-body {
  padding: 20px;
}

.answer-table {
  width: 100%;
  border-collapse: collapse;
  border: 1px solid #f0f0f0;
}

.answer-table thead {
  background: #fafafa;
}

.answer-table th {
  padding: 12px 16px;
  text-align: center;
  font-weight: 600;
  color: #22336b;
  border: 1px solid #f0f0f0;
}

.answer-table td {
  padding: 12px 16px;
  text-align: center;
  border: 1px solid #f0f0f0;
}

.answer-table tbody tr:hover {
  background: #fafafa;
}

.question-col {
  font-weight: 500;
  color: #595959;
}

.student-answer {
  color: #1890ff;
  font-weight: 600;
}

.correct-answer {
  color: #52c41a;
  font-weight: 600;
}

.empty-data {
  text-align: center;
  padding: 40px 20px;
  color: #8c8c8c;
  font-style: italic;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
