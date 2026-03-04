// src/api/subject.api.ts
import request from '@/services/request'
import { AxiosResponse } from 'axios'
import { DefaultResponse, PaginationResponse } from '@/types/api.common'

// Prefix API
const PREFIX_API_ADMIN_SUBJECT = '/admin/subjects'

// ----------------------
// Interfaces
// ----------------------

// DTO phản hồi danh sách bộ môn
export interface DepartmentListResponse {
  departmentId: string
  departmentName: string
  departmentCode: string
}

// DTO danh sách môn học
export interface SubjectResponse {
  id: string
  orderNumber: number
  subjectCode: string
  subjectName: string
  departmentCode: string
  subjectStatus: string
  createdTime: number
  idSj: string
}

// DTO chi tiết môn học
export interface DetailSubjectResponse {
  id: string
  subjectCode: string
  subjectName: string
  departmentId: string
  createdDate: number
}

// DTO request filter + paging
export interface SubjectRequest {
  subjectCodeAndName?: string
  departmentId?: string
  startDate?: number
  page?: number
  size?: number
}

// DTO request tạo/cập nhật
export interface CreateUpdateSubjectRequest {
  subjectCode: string
  subjectName: string
  departmentId: string
  startDate: number
}

// ----------------------
// API Functions
// ----------------------

// GET: Lấy tất cả môn học (có filter + paging)
export const getAllSubjects = async (params: SubjectRequest) => {
  const res = (await request({
    url: PREFIX_API_ADMIN_SUBJECT,
    method: 'GET',
    params
  })) as AxiosResponse<DefaultResponse<PaginationResponse<SubjectResponse[]>>>
  return res.data
}

// GET: Lấy chi tiết môn học theo ID
export const getSubjectById = async (id: string) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_SUBJECT}/${id}`,
    method: 'GET'
  })) as AxiosResponse<DefaultResponse<DetailSubjectResponse>>
  return res.data
}

// POST: Tạo môn học
export const createSubject = async (data: CreateUpdateSubjectRequest) => {
  const res = (await request({
    url: PREFIX_API_ADMIN_SUBJECT,
    method: 'POST',
    data
  })) as AxiosResponse<DefaultResponse<SubjectResponse>>
  return res.data
}

// PUT: Cập nhật môn học
export const updateSubject = async (idSj: string, data: CreateUpdateSubjectRequest) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_SUBJECT}/${idSj}`,
    method: 'PUT',
    data
  })) as AxiosResponse<DefaultResponse<SubjectResponse>>
  return res.data
}

// GET: Lấy danh sách tất cả bộ môn
export const getAllDepartments = async () => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_SUBJECT}/department`,
    method: 'GET'
  })) as AxiosResponse<DefaultResponse<DepartmentListResponse[]>>
  return res.data
}
