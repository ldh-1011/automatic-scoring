<template>
  <div>
    <!-- PHẦN TỔNG QUAN -->
    <div class="overview-outer-card">
      <div class="overview-title">Tổng quan</div>
      <div class="overview-inner-cards">
        <!-- Card Classes -->
        <div class="dashboard-card">
          <div class="dashboard-card-title">Lớp học</div>
          <table class="dashboard-table">
            <thead>
              <tr>
                <th>Loại</th>
                <th>Trạng thái</th>
                <th>Số lượng</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in classStats" :key="item.label">
                <td class="icon-cell">
                  <img src="https://cdn-icons-png.flaticon.com/512/2721/2721200.png" alt="Classes" class="icon-large" />
                </td>
                <td>
                  <span class="status-label">{{ item.label }}</span>
                </td>
                <td class="number-cell">{{ item.value }}</td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Card Assignments -->
        <div class="dashboard-card">
          <div class="dashboard-card-title">Bài thi</div>
          <table class="dashboard-table">
            <thead>
              <tr>
                <th>Loại</th>
                <th>Trạng thái</th>
                <th>Số lượng</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in assignmentStats" :key="item.label">
                <td class="icon-cell">
                  <img src="https://cdn-icons-png.flaticon.com/512/3135/3135715.png" alt="Assignments"
                    class="icon-large" />
                </td>
                <td>
                  <span class="status-label">{{ item.label }}</span>
                </td>
                <td class="number-cell">{{ item.value }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <DashboardClass />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import DashboardClass from './DashboardClass/DashboardClass.vue'
import request from '@/services/request'

// Dữ liệu thống kê từ API dashboard
const dashboardStats = ref({
  classes: {
    total: 0,
    notStarted: 0,
    inProgress: 0,
    finished: 0,
    closed: 0
  },
  assignments: {
    total: 0,
    notSubmitted: 0,
    submitted: 0,
    passed: 0,
    failed: 0
  }
})

// Gọi API dashboard để lấy thống kê
onMounted(async () => {
  try {
    const res = await request.get('/member/dashboard/stats')
    console.log('Dashboard stats response:', res.data)
    if (res.data?.data) {
      dashboardStats.value = res.data.data
    }
  } catch (error) {
    console.error('Lỗi tải dữ liệu dashboard:', error)
  }
})

// Thống kê bài thi từ API dashboard
const assignmentStats = computed(() => {
  const stats = dashboardStats.value.assignments
  return [
    { label: 'Tất cả', value: stats.total },
    { label: 'Chưa nộp', value: stats.notSubmitted },
    { label: 'Đã nộp', value: stats.submitted },
    { label: 'Đạt', value: stats.passed },
    { label: 'Trượt', value: stats.failed }
  ]
})

// Thống kê lớp học từ API dashboard
const classStats = computed(() => {
  const stats = dashboardStats.value.classes
  return [
    { label: 'Tất cả', value: stats.total },
    { label: 'Chưa bắt đầu', value: stats.notStarted },
    { label: 'Đang học', value: stats.inProgress },
    { label: 'Đã kết thúc', value: stats.finished },
    { label: 'Đóng', value: stats.closed }
  ]
})
</script>

<style scoped>
.overview-outer-card {
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 2px 8px #e5e8ef;
  padding: 32px 32px 32px 32px;
  margin: 24px;
}

.overview-title {
  font-size: 22px;
  font-weight: bold;
  margin-bottom: 28px;
  color: #22336b;
}

.overview-inner-cards {
  display: flex;
  gap: 32px;
  flex-wrap: wrap;
}

.dashboard-card {
  background: #f5f6fa;
  border-radius: 16px;
  box-shadow: 0 2px 8px #e5e8ef;
  padding: 24px 24px 16px 24px;
  flex: 1 1 400px;
  min-width: 340px;
  max-width: 500px;
  margin-bottom: 16px;
  display: flex;
  flex-direction: column;
}

.dashboard-card-title {
  font-size: 18px;
  font-weight: 600;
  color: #22336b;
  margin-bottom: 12px;
}

.dashboard-table {
  width: 100%;
  border-collapse: separate;
  border-spacing: 0;
  background: #f5f6fa;
}

.dashboard-table th,
.dashboard-table td {
  padding: 10px 12px;
  text-align: center;
  border-bottom: 1px solid #e5e8ef;
}

.dashboard-table th {
  background: #f5f6fa;
  color: #22336b;
  font-weight: 600;
  font-size: 15px;
}

.icon-cell {
  width: 60px;
}

.icon-large {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #e5e8ef;
  padding: 5px;
}

.icon-small {
  width: 18px;
  height: 18px;
  border-radius: 50%;
  margin-right: 6px;
  vertical-align: middle;
  background: #e5e8ef;
  padding: 2px;
}

.status-label {
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 500;
  font-size: 15px;
  border-radius: 8px;
  padding: 2px 8px;
  gap: 4px;
  color: #22336b;
  background: none;
}

.number-cell {
  font-size: 18px;
  font-weight: bold;
  color: #22336b;
}

@media (max-width: 900px) {
  .overview-inner-cards {
    flex-direction: column;
    gap: 16px;
  }

  .dashboard-card {
    min-width: unset;
    width: 100%;
  }
}
</style>
