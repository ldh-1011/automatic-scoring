<template>
  <DivCustom label="Lớp học của tôi" customClasses="mt-5">
    <template #icon>
      <ReadOutlined style="font-size: 22px; color: #22336b;" />
    </template>
    <div class="min-h-[360px]">
      <a-table :key="'class-table-' + Date.now()" :columns="columns" :data-source="[...filteredClassList]"
        :pagination="pagination" :loading="loading" :scroll="{ y: 300 }" row-key="id" @change="handleTableChange">
        <template #bodyCell="{ column, record, index }">
          <template v-if="column.key === 'orderNumber'">
            {{ (pagination.current - 1) * pagination.pageSize + index + 1 }}
          </template>
          <template v-else-if="column.key === 'status'">
            <a-tag :color="getStatusColor(record.status)">
              {{ getStatusText(record.status) }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'action'">
            <div class="flex gap-2 justify-center">
              <a-tooltip title="Xem bài kiểm tra">
                <a-button type="primary" size="small" @click="onViewTests(record)" class="flex items-center">
                  <template #icon>
                    <FileTextOutlined />
                  </template>
                  Bài kiểm tra
                </a-button>
              </a-tooltip>
              <a-tooltip title="Xem chi tiết">
                <a-button type="default" size="small" @click="onViewDetails(record)" class="flex items-center">
                  <template #icon>
                    <EyeOutlined />
                  </template>
                  Chi tiết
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
import { ref, reactive, onMounted, onUnmounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { EyeOutlined, FileTextOutlined, ReadOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import type { TableProps } from 'ant-design-vue'
import DivCustom from '@/components/custom/Div/DivCustom.vue'
import request from '@/services/request'
import { ROUTES_CONSTANTS } from '@/constants/path'
import { eventBus, EVENTS } from '@/utils/eventBus'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()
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
const searchQuery = ref('')
const statusQuery = ref('')
const debugInfo = ref('')
const hasShownEmptyNotification = ref(false)

// Pagination state
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showQuickJumper: true,
  pageSizeOptions: ['10', '20', '50', '100'],
  showTotal: (total: number) => `Tổng ${total} lớp học`,
})

// Improved student ID retrieval with fallbacks
const studentId = computed(() => {
  if (!authStore.user) {
    console.error('User not found in auth store')
    return null
  }
  // Try different possible ID properties
  const user = authStore.user as any
  const id = user.id || user.userId || user.userCode || user.sub;

  console.log('Current user object:', authStore.user);
  console.log('Resolved student ID:', id);

  return id;
})

const fetchJoinedClasses = async () => {
  try {
    const currentStudentId = studentId.value;
    if (!currentStudentId) {
      console.error('Student ID is not available. User data:', authStore.user);
      message.error('Không thể xác định thông tin sinh viên. Vui lòng đăng nhập lại.');
      return;
    }

    loading.value = true;
    console.log('Fetching classes for student ID:', currentStudentId);

    const params: any = {
      page: pagination.current - 1, // Spring Data pages are 0-based
      size: pagination.pageSize,
      studentId: currentStudentId
    };

    // Only add search and status if they have values
    if (searchQuery.value && searchQuery.value.trim() !== '') {
      params.search = searchQuery.value.trim();
    }

    if (statusQuery.value && statusQuery.value !== '') {
      params.status = statusQuery.value;
    }

    console.log('API Request Params:', JSON.stringify(params, null, 2));

    const response = await request.get('/member/dashboard/classes/joined', { params });

    console.log('API Response:', response.data);

    if (!response.data || !response.data.data) {
      console.error('Invalid response format:', response);
      throw new Error('Invalid response format from server');
    }

    const { content, totalElements } = response.data.data;

    console.log('Fetched classes:', content);
    console.log('Total elements:', totalElements);

    // Update the class list and pagination
    const allClasses = Array.isArray(content) ? content : [];
    classList.value = allClasses;

    // Update pagination total based on filtered results
    pagination.total = allClasses.length;

    console.log('Updated classList:', classList.value);
    console.log('Updated pagination total:', pagination.total);

    // Show message if no classes found - only show once
    if (classList.value.length === 0) {
      if (!hasShownEmptyNotification.value) {
        console.log('No classes found, showing notification');
        message.info('Không tìm thấy lớp học nào phù hợp với tiêu chí tìm kiếm.');
        hasShownEmptyNotification.value = true;
      }
    } else {
      hasShownEmptyNotification.value = false;
    }
  } catch (error: any) {
    console.error('Error fetching classes:', error);
    if (error.response) {
      console.error('Error response:', {
        status: error.response.status,
        data: error.response.data,
        headers: error.response.headers
      });
    }

    if (error.response && error.response.status === 404) {
      console.log('No classes found (404)');
      classList.value = [];
      pagination.total = 0;
    } else {
      message.error('Có lỗi xảy ra khi tải danh sách lớp học');
      debugInfo.value = `Lỗi khi tải dữ liệu: ${error.message || 'Không xác định'}`;
    }
  } finally {
    loading.value = false;
  }
}

const classList = ref<Array<{
  id: string
  classCode: string
  className: string
  status: number
}>>([])
const filteredClassList = computed(() => {
  return classList.value.filter(cls => {
    // Filter by search text (class code or subject name)
    const searchTerm = searchQuery.value?.toLowerCase() || '';
    const matchesSearch = !searchTerm ||
      cls.classCode?.toLowerCase().includes(searchTerm) ||
      cls.className?.toLowerCase().includes(searchTerm);

    // If no status filter is applied, return true for all classes
    if (!statusQuery.value) return matchesSearch;

    // Map status filter values to their corresponding status codes
    const statusMap: Record<string, number> = {
      'NOT_STARTED': 0,  // Assuming 0 is the status code for 'NOT_STARTED'
      'IN_PROGRESS': 1,  // Assuming 1 is the status code for 'IN_PROGRESS'
      'FINISHED': 2,     // Assuming 2 is the status code for 'FINISHED'
      'CLOSED': 3        // Assuming 3 is the status code for 'CLOSED'
    };

    // Get the expected status code for the current filter
    const expectedStatus = statusMap[statusQuery.value];

    // Check if the class status matches the expected status
    const matchesStatus = cls.status === expectedStatus;

    return matchesSearch && matchesStatus;
  });
});

// Watch for changes in filters
watch([() => props.searchText, () => props.statusFilter], ([newSearch, newStatus], [oldSearch, oldStatus]) => {
  console.log('Filter changed - search:', newSearch, 'status:', newStatus);

  // Only update if the values actually changed
  if (newSearch !== oldSearch) {
    searchQuery.value = newSearch;
  }

  if (newStatus !== oldStatus) {
    statusQuery.value = newStatus;
    pagination.current = 1;
  } else {
    // If already on page 1, trigger the fetch directly
    hasShownEmptyNotification.value = false;
    fetchJoinedClasses();
  }
}, { immediate: true })




const columns = [
  {
    title: 'STT',
    key: 'orderNumber',
    align: 'center',
    width: 80
  },
  {
    title: 'Mã lớp',
    key: 'classCode',
    dataIndex: 'classCode',
    align: 'center',
    width: 150
  },
  {
    title: 'Tên lớp',
    key: 'className',
    dataIndex: 'className',
    align: 'left',
    ellipsis: true
  },
  {
    title: 'Trạng thái',
    key: 'status',
    align: 'center',
    width: 120
  },
  {
    title: 'Hành động',
    key: 'action',
    align: 'center',
    width: 300
  }
]

// Handle table change (pagination, filters, sorter)
const handleTableChange = (pag: any) => {
  console.log('Table change:', pag);
  let shouldFetch = false;
  if (pag.current !== undefined) {
    pagination.current = pag.current;
  }
  if (pag.pageSize !== undefined) {
    pagination.pageSize = pag.pageSize;
    // Reset to first page when page size changes
    if (pagination.current !== 1) {
      pagination.current = 1;
    }
    pagination.current = 1; // Reset to first page when page size changes
    shouldFetch = true;
  }

  if (shouldFetch) {
    fetchJoinedClasses();
  }
}

// Set up event listener for class joined event
const handleClassJoined = () => {
  fetchJoinedClasses()
}

onMounted(async () => {
  console.log('Component mounted. Current auth state:', {
    isAuthenticated: authStore.isAuthenticated,
    user: authStore.user,
    studentId: studentId.value
  });

  if (!authStore.isAuthenticated) {
    message.warning('Vui lòng đăng nhập để xem thông tin lớp học');
    return;
  }

  await fetchJoinedClasses();
  eventBus.on(EVENTS.CLASS_JOINED, handleClassJoined);

  // Add debug info to the page
  debugInfo.value = `User ID: ${studentId.value || 'N/A'}, ` +
    `Is Authenticated: ${authStore.isAuthenticated}, ` +
    `User Roles: ${JSON.stringify(authStore.user?.rolesCodes || [])}`;
})

// Clean up event listener when component is unmounted
onUnmounted(() => {
  eventBus.off(EVENTS.CLASS_JOINED, handleClassJoined)
})

const onViewTests = (record: any) => {
  // Navigate to exams page with class ID
  router.push({
    name: ROUTES_CONSTANTS.MEMBER.children.EXAM.name,
    query: {
      classId: record.id,
      className: record.className
    }
  })
}

const onViewDetails = (record: any) => {
  // Navigate to class detail page
  router.push({
    name: ROUTES_CONSTANTS.MEMBER.children.CLASS_DETAIL.name,
    params: { id: record.id }
  })
}

const getStatusColor = (status: number) => {
  switch (status) {
    case 0: return 'orange'  // Chưa bắt đầu
    case 1: return 'green'   // Đang học
    case 2: return 'blue'    // Đã kết thúc
    default: return 'default'
  }
}

const getStatusText = (status: number) => {
  switch (status) {
    case 0: return 'Chưa bắt đầu'
    case 1: return 'Đang học'
    case 2: return 'Đã kết thúc'
    default: return 'Không xác định'
  }
}
</script>
