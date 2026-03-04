import { API_MEMBER_NOTIFICATION } from '@/constants/url'
import request from '@/services/request'
import { DefaultResponse, PaginationParams, PaginationResponse } from '@/types/api.common'
import { AxiosResponse } from 'axios'

export interface MBMeNotificationMemberResponse {
  id: string
  content: string
  status: number
  url: string
  createdDate: number
}

export interface ParamsGetNotificationMember extends PaginationParams {
  idMember: string
}

export const getAllNotificationMember = async (params: ParamsGetNotificationMember) => {
  const res = (await request({
    url: `${API_MEMBER_NOTIFICATION}/get-all`,
    method: 'GET',
    params: params
  })) as AxiosResponse<DefaultResponse<PaginationResponse<Array<MBMeNotificationMemberResponse>>>>
  return res.data
}

export const updateStatusNotificationNumber = async (id: string) => {
  const res = (await request({
    url: `${API_MEMBER_NOTIFICATION}/update-status/${id}`,
    method: 'PUT'
  })) as AxiosResponse<DefaultResponse<boolean>>
  return res.data
}
