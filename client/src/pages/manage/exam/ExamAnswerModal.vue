<template>
  <a-modal :open="open" :title="`Đáp án đề: ${examCode}`" width="800px" @cancel="emit('update:open', false)">
    <div class="flex justify-end gap-2 mb-3">
      <a-button type="primary" @click="handleDownloadTemplate">
        Download Template
      </a-button>
      <a-upload :before-upload="handleUpload" :show-upload-list="false" accept=".xlsx,.xls">
        <a-button type="primary">Upload File</a-button>
      </a-upload>
    </div>

    <a-table :columns="answerColumns" :data-source="answerData" row-key="id" bordered :pagination="{
      current: page,
      pageSize: size,
      total: totalItems,
      showSizeChanger: true,
      pageSizeOptions: ['10', '20', '30', '40', '50']
    }" :loading="loading" @change="handlePageChange" :scroll="{ x: 'max-content' }">
      <template #bodyCell="{ column, record, index }">
        <template v-if="column.key === 'index'">
          {{ (page - 1) * size + index + 1 }}
        </template>
      </template>
    </a-table>

    <template #footer>
      <a-button @click="emit('update:open', false)">Cancel</a-button>
    </template>
  </a-modal>
</template>

<script setup lang="ts">
import { defineProps, defineEmits, watch, ref } from 'vue'
import { message } from 'ant-design-vue'
import { downloadAnswerTemplate, uploadExamAnswers, getExamAnswers, ExamAnswerResponse } from '@/services/api/manage/exam.api'

const props = defineProps<{ open: boolean; examId?: string; examCode?: string }>()
const emit = defineEmits(['update:open'])

const answerData = ref<ExamAnswerResponse[]>([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const totalItems = ref(0)

const answerColumns = [
  { title: 'Câu', dataIndex: 'numberSentence', key: 'numberSentence', align: 'center' },
  { title: 'Đáp án', dataIndex: 'correctAnswer', key: 'correctAnswer', align: 'center' }
]

// Download template
const handleDownloadTemplate = async () => {
  if (!props.examCode) { message.error('Thiếu examCode!'); return }
  try {
    const res = await downloadAnswerTemplate(props.examCode)
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `template-dapan-${props.examCode}.xlsx`)
    document.body.appendChild(link)
    link.click()
    link.remove()
  } catch (err) { message.error('Tải template thất bại!') }
}

// Upload file
const handleUpload = async (file: File) => {
  if (!props.examId) { message.error('Thiếu examId!'); return false }
  try {
    await uploadExamAnswers(props.examId, file)
    message.success(`Upload file ${file.name} thành công!`)
    await loadAnswers()
  } catch (err) {
    console.error(err)
    message.error('Upload file thất bại!')
  }
  return false
}

// Load đáp án
const loadAnswers = async () => {
  if (!props.examId) return
  loading.value = true
  try {
    const res = await getExamAnswers(props.examId, { page: page.value, size: size.value })
    const pageData = res.data
    answerData.value = pageData.data ?? pageData.content
    totalItems.value = pageData.totalElements
    page.value = pageData.currentPage + 1
  } catch (err) {
    console.error(err)
  } finally { loading.value = false }
}

// Watch modal open
watch(() => props.open, val => { if (val) { page.value = 1; size.value = 10; loadAnswers() } })

const handlePageChange = (pagination: any) => { page.value = pagination.current; size.value = pagination.pageSize; loadAnswers() }
</script>
