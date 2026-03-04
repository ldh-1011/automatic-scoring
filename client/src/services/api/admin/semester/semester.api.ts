import request from '@/services/request';

const BASE_URL = '/admin/semester';

// Lấy danh sách học kỳ (GET, có phân trang/filter)
export function getSemesters(params) {
  return request({
    url: BASE_URL,
    method: 'get',
    params
  });
}

// Tạo học kỳ mới
export function createSemester(data) {
  return request({
    url: BASE_URL,
    method: 'post',
    data
  });
}

// Cập nhật học kỳ
export function updateSemester(data) {
  return request({
    url: BASE_URL,
    method: 'put',
    data
  });
}

// Lấy chi tiết học kỳ
export function getSemesterById(id) {
  return request({
    url: `${BASE_URL}/${id}`,
    method: 'get'
  });
}

// Đổi trạng thái học kỳ
export function changeStatusSemester(id) {
  return request({
    url: `${BASE_URL}/status/${id}`,
    method: 'put'
  });
} 