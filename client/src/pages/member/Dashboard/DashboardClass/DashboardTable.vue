<template>
  <DivCustom label="Danh sách lớp học" customClasses="mt-5">
    <template #icon>
      <i class="fa fa-users text-lg" />
    </template>
    <div class="min-h-[360px]">
      <a-table :columns="columns" :data-source="filteredClasses" :pagination="false" :scroll="{ y: 300 }" row-key="id"
        :loading="loading">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'operation'">
            <div class="flex gap-1 justify-center">
              <a-tooltip title="Tham gia">
                <a-button class="flex items-center justify-center w-8 h-8"
                  style="background-color: #b9f7dc; color: #0f7b2c; border: none" @click="onJoin(record)">
                  <SwapOutlined />
                </a-button>
              </a-tooltip>
              <a-tooltip title="Xem chi tiết">
                <a-button class="flex items-center justify-center w-8 h-8"
                  style="background-color: #e6f4ff; color: #1677ff; border: none" @click="onView(record)">
                  <EyeOutlined />
                </a-button>
              </a-tooltip>
            </div>
          </template>
        </template>
      </a-table>
    </div>
  </DivCustom>
</template>

<script setup lang="ts">
import DivCustom from '@/components/custom/Div/DivCustom.vue'
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { EyeOutlined, SwapOutlined } from '@ant-design/icons-vue'
import request from '@/services/request'
import { useRouter } from 'vue-router'
import { ROUTES_CONSTANTS } from '@/constants/path'
import { message } from 'ant-design-vue'
import { eventBus, EVENTS } from '@/utils/eventBus'

const columns = [
  { title: 'STT', key: 'orderNumber', dataIndex: 'orderNumber', align: 'center', width: 60 },
  { title: 'Mã lớp', key: 'classCode', dataIndex: 'classCode', align: 'center', width: 120 },
  { title: 'Tên lớp', key: 'className', dataIndex: 'className', align: 'center', width: 200 },
  { title: 'Hành động', key: 'operation', align: 'center', width: 140 }
]

const props = defineProps({
  searchText: {
    type: String,
    default: ''
  },
  statusFilter: {
    type: String,
    default: ''
  }
})

const loading = ref(false)
const allClasses = ref<any[]>([])
const filteredClasses = ref<any[]>([])

const loadClasses = async () => {
  try {
    loading.value = true
    const res = await request.get('/member/dashboard/classes', {
      params: {
        page: 0,
        size: 200,
        search: props.searchText,
        status: props.statusFilter
      }
    })
    const page = res.data?.data
    const items = page?.content ?? []
    allClasses.value = items.map((it: any, index: number) => ({
      id: it.id,
      orderNumber: index + 1,
      classCode: it.classCode,
      className: it.className,
      status: it.status || 'ACTIVE' // Default to ACTIVE if status is not provided
    }))
    applyFilters()
  } catch (e) {
    console.error('Load classes failed', e)
  } finally {
    loading.value = false
  }
}

const applyFilters = () => {
  filteredClasses.value = [...allClasses.value]

  // Apply search text filter
  if (props.searchText) {
    const searchLower = props.searchText.toLowerCase()
    filteredClasses.value = filteredClasses.value.filter(
      item =>
        item.className.toLowerCase().includes(searchLower) ||
        item.classCode.toLowerCase().includes(searchLower)
    )
  }

  // Apply status filter
  if (props.statusFilter) {
    filteredClasses.value = filteredClasses.value.filter(
      item => item.status === props.statusFilter
    )
  }
}

// Watch for changes in filters and reload data
watch(() => [props.searchText, props.statusFilter], () => {
  loadClasses()
}, { immediate: true })

onMounted(() => {
  loadClasses()
  // Listen for class joined events to reload the list
  eventBus.on(EVENTS.CLASS_JOINED, loadClasses)
})


onUnmounted(() => {
  eventBus.off(EVENTS.CLASS_JOINED, loadClasses)
})

const onJoin = async (record: any) => {
  try {
    const response = await request.post(`/member/dashboard/classes/${record.id}/join`)
    if (response.data?.data?.error === 'Already joined') {
      message.warning('Bạn đã tham gia lớp học này rồi')
      // Remove the class from the list if already joined (for students)
      allClasses.value = allClasses.value.filter((item: any) => item.id !== record.id)
      applyFilters()
    } else {
      message.success('Tham gia lớp học thành công')
      // Check if this is a staff member (message contains "giảng viên")
      if (response.data?.data?.message && response.data.data.message.includes('giảng viên')) {
        // For staff members, don't remove from list as they can access multiple times
        // Just emit event to notify
        eventBus.emit(EVENTS.CLASS_JOINED)
      } else {
        // For students, remove the class from the list after successful join
        allClasses.value = allClasses.value.filter((item: any) => item.id !== record.id)
        applyFilters()
        // Emit event to notify that a class was joined
        eventBus.emit(EVENTS.CLASS_JOINED)
      }
    }
  } catch (e: any) {
    console.error('Join class failed', e)
    if (e.response?.data?.message === 'Bạn đã tham gia lớp học này rồi') {
      message.warning('Bạn đã tham gia lớp học này rồi')
      // Remove the class from the list if already joined (for students)
      allClasses.value = allClasses.value.filter((item: any) => item.id !== record.id)
      applyFilters()
    } else {
      message.error('Không thể tham gia lớp học')
    }
  }
}

const router = useRouter()

const onView = (record: any) => {
  router.push({ name: ROUTES_CONSTANTS.MEMBER.children.CLASS_DETAIL.name, params: { id: record.id } })
}
</script>
