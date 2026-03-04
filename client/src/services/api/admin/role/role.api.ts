import { API_ADMIN_ROLE } from '@/constants/url'
import request from '@/services/request'
import {
  DefaultResponse,
  PaginationParams,
  PaginationResponse,
  ResponseList
} from '@/types/api.common'
import { AxiosResponse } from 'axios'

// Định nghĩa interface cho bộ lọc danh sách chức vụ
export interface ParamsGetRole extends PaginationParams {
  q?: string
  facilityName?: string
}

// Định nghĩa kiểu dữ liệu của phản hồi danh sách chức vụ
export type RoleResponse = ResponseList & {
  roleCode: string
  roleName: string
  facilityName: string
  roleStatus: string
}

// Lấy danh sách chức vụ với phân trang và bộ lọc
export const getAllRoles = async (params: ParamsGetRole) => {
  const queryParams = {
    page: params.page,
    size: params.size,
    name: params.q,
    facilityName: params.facilityName
  }

  const res = (await request({
    url: API_ADMIN_ROLE,
    method: 'GET',
    params: queryParams
  })) as AxiosResponse<DefaultResponse<PaginationResponse<Array<RoleResponse>>>>

  return res.data
}
