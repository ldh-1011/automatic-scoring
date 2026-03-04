<template>
  <a-modal v-model:visible="localVisible" title="Chi tiết bài làm" width="800px" destroyOnClose>
    <a-table :columns="detailColumns" :data-source="detailData" bordered row-key="numberSentence"
      :pagination="pagination" @change="handleTableChange" />
  </a-modal>
</template>

<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { TableColumnsType } from 'ant-design-vue'
import { getAssignmentDetails } from '@/services/api/manage/regrading.api'

const props = defineProps<{
  visible: boolean
  assignmentId?: string
}>()

const emit = defineEmits(['update:visible'])

const localVisible = computed({
  get: () => props.visible,
  set: (val: boolean) => emit('update:visible', val)
})

const detailColumns: TableColumnsType = [
  { title: 'Câu', key: 'numberSentence', dataIndex: 'numberSentence', width: 80, align: 'center' },
  { title: 'Đáp án SV', key: 'studentAnswers', dataIndex: 'studentAnswers', width: 150, align: 'center' },
  { title: 'Đáp án đúng', key: 'correctAnswer', dataIndex: 'correctAnswer', width: 150, align: 'center' }
]

const detailData = ref<any[]>([])

const pagination = ref({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  pageSizeOptions: ['10', '20', '30', '40', '50']
})

const fetchDetails = async () => {
  if (!props.assignmentId) return
  const res = await getAssignmentDetails(props.assignmentId, {
    page: pagination.value.current, // BE bắt đầu từ 0
    size: pagination.value.pageSize
  })
  detailData.value = res.data.data.data
  console.log('Detail data:', detailData)
  pagination.value.total = res.data.data.totalElements
}

const handleTableChange = (pager: any) => {
  pagination.value.current = pager.current
  pagination.value.pageSize = pager.pageSize
  fetchDetails()
}

watch(
  () => props.visible,
  (val) => {
    if (val) {
      pagination.value.current = 1
      fetchDetails()
    }
  }
)

watch(
  () => props.assignmentId,
  () => {
    if (props.visible) {
      pagination.value.current = 1
      fetchDetails()
    }
  }
)
</script>
