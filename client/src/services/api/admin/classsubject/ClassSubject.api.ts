import {
  DefaultResponse,
  PaginationParams,
  PaginationResponse,
  ResponseList
} from '@/types/api.common'

import request from '@/services/request'
import { PREFIX_API_ADMIN_CLASS_SUBJECTS } from '@/constants/url'
import { AxiosResponse } from 'axios'

// Params
export interface ParamGetClassSubject extends PaginationParams {
  page: number
  size: number
  keyword?: string
  facilityName?: string
  subjectCode?: string
  blockName?: string
  departmentName?: string
  study?: string
  classSubjectCode?: string
}

// Enum
export type CodeRole = 'ADMIN' | 'QUAN_LY' | 'THANH_VIEN'

// Main Response
export interface ClassSubjectResponse {
  id: string
  year: number
  day: number
  classSubjectCode: string
  subjectCode: string
  blockId: string
  staffCode: string
  facilityId: string
  departmentId: string | null
  departmentCode: string | null
  facilityName: string
  orderNumber: number | null
  semesterName: string
  shift: string
  subjectName: string
  staffName: string
  blockName: string
  students: {
    studentCode: string
    fullName: string
    email: string
  }[]
}

// Entities
export type Block = {
  id: string
  createdDate: number
  lastModifiedDate: number
  status: string
  name: 'BLOCK_1' | 'BLOCK_2' | string
  updateCreationDate: number
  startTime: number
  endTime: number
  semester: {
    id: string
    name: string
    code?: string
  }
}

export type Subject = {
  id: string
  createdDate: number
  lastModifiedDate: number
  status: string
  name: string
  subjectCode: string
  subjectType: 'PUBLIC' | 'PAIRWISE' | string
  createdTime: number
  department: {
    id: string
    name: string
  }
}

export type Facility = {
  id: string
  createdDate: number
  lastModifiedDate: number
  status: string
  name: string
  code: string
}

export type ClassSubject = {
  createdDate: number
  lastModifiedDate: number
  id: string
  status: string
  code: string
  name: string
  day: number
  shift: string // Changed from 'study' to 'shift' to match API response
  subjectCode: string // Changed to string to match API response
  blockId: string // Changed to string to match API response
  facilityId: string // Changed to string to match API response
}

// History
export interface HistoryImport extends ResponseList {
  message: string
  type: string
  fileName: string
  email: string
  role: {
    name: string
    code: string
  } | null
  createdDate: number
  staff: {
    name: string
    code: string
    emailFpt: string
  } | null
}

// Requests
export interface CreateUpdateClassSubjectRequest {
  classSubjectCode: string
  day: number
  study: string // Kept as 'study' to match the payload structure
  subjectCode: string
  blockId: string
  facility: string
  staffCode: string
  studentCodes: string[]
}

export interface DetailClassSubjectResponse {
  classSubject: ClassSubjectResponse
  students: {
    studentCode: string
    fullName: string
    email: string
  }[]
}

export interface ClassSubjectDFMRequest {
  idClassSubjectDetail: string
  idFacility: string
  idDepartment: string
  idMajor: string
}

export interface IdRoleAndClassSubject {
  idRole: string
  idClassSubject: string
  codeRole?: CodeRole
  emailLogin: string
}

export interface IdClassSubjectRoleAndClassSubject {
  idClassSubjectRole: string
  idClassSubject: string
}

// Detail Responses
export type ClassSubjectDetailResponse = {
  id?: string
  nameFacility?: string
  nameDepartment?: string
  nameMajor?: string
}

export type ClassSubjectDetailIdResponse = ClassSubjectDetailResponse & {
  idFacility?: string
  idDepartment?: string
  idMajor?: string
}

export type ClassSubjectFacility = {
  id?: string
  name?: string
}

export type RoleClassSubjectResponse = {
  id?: string
  name?: string
  code?: string
  idRole?: string
  nameFacility?: string
}

export type UpdateClassSubjectFDM = {
  idFacility?: string
  idDepartment?: string
  idMajor?: string
  idUpdateFacility?: string
  idUpdateDepartment?: string
  idUpdateMajor?: string
  idClassSubjectDetail?: string
}

export type RoleByClassSubjectResponse = {
  name: string
  code: string
  id: string
  idRole: string
  orderNumber?: number
}

// API methods
export const getAllClassSubjectRole = async () => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/role`,
    method: 'GET'
  })) as AxiosResponse<DefaultResponse<RoleClassSubjectResponse>>
  return res.data
}

export const getAllClassSubject = async (params: ParamGetClassSubject) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}`,
    method: 'GET',
    params
  })) as AxiosResponse<DefaultResponse<PaginationResponse<ClassSubjectResponse[]>>>
  return res.data
}

export const getAllClassSubjectFacility = async () => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/facility`,
    method: 'GET'
  })) as AxiosResponse<DefaultResponse<ClassSubjectDetailIdResponse>>
  return res.data
}

export const classSubjectByDepartmentMajor = async (id: string) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/detail/department-major/${id}`,
    method: 'GET'
  })) as AxiosResponse<DefaultResponse<ClassSubjectDetailIdResponse>>
  return res.data
}

export const getAllClassSubjectDepartment = async (id: string) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/department/${id}`,
    method: 'GET'
  })) as AxiosResponse<DefaultResponse<ClassSubjectDetailIdResponse>>
  return res.data
}

export const getAllClassSubjectMajor = async (id: string) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/major-department/${id}`,
    method: 'GET'
  })) as AxiosResponse<DefaultResponse<ClassSubjectDetailIdResponse>>
  return res.data
}

export const detailClassSubject = async (id: string) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/detail/${id}`,
    method: 'GET'
  })) as AxiosResponse<DefaultResponse<DetailClassSubjectResponse>>
  return res.data
}

export const createClassSubject = async (data: CreateUpdateClassSubjectRequest) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/add`,
    method: 'POST',
    data
  })) as AxiosResponse<DefaultResponse<ClassSubjectResponse>>
  return res.data
}

export const updateClassSubject = async (id: string, data: CreateUpdateClassSubjectRequest) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/update/${id}`,
    method: 'PUT',
    data
  })) as AxiosResponse<DefaultResponse<ClassSubjectResponse>>
  return res.data
}

export const createClassSubjectFDM = async (data: ClassSubjectDFMRequest) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/major-department-facility`,
    method: 'POST',
    data
  })) as AxiosResponse<DefaultResponse<ClassSubjectDetailIdResponse>>
  return res.data
}

export const deleteClassSubject = async (id: string) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/delete/${id}`,
    method: 'DELETE'
  })) as AxiosResponse<DefaultResponse<ClassSubjectResponse>>
  return res.data
}

export const updateClassSubjectFDM = async (data: UpdateClassSubjectFDM) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/major-department-facility`,
    method: 'PUT',
    data
  })) as AxiosResponse<DefaultResponse<null>>
  return res.data
}

export const deleteClassSubjectFacility = async (id: string, emailLogin: string) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/facility/${id}/${emailLogin}`,
    method: 'DELETE'
  })) as AxiosResponse<DefaultResponse<ClassSubjectResponse>>
  return res.data
}

export const getAllRoleByClassSubject = async (id: string) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/role-by/${id}`,
    method: 'GET'
  })) as AxiosResponse<DefaultResponse<RoleByClassSubjectResponse[]>>
  return res.data
}

export const deleteClassSubjectByRole = async (params: IdRoleAndClassSubject) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/delete-role`,
    method: 'DELETE',
    data: params
  })) as AxiosResponse<DefaultResponse<RoleByClassSubjectResponse>>
  return res.data
}

export const createClassSubjectRole = async (data: IdRoleAndClassSubject) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/create-role`,
    method: 'POST',
    data
  })) as AxiosResponse<DefaultResponse<RoleByClassSubjectResponse>>
  return res.data
}

export const handleDownloadExcel = async () => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/template`,
    method: 'GET',
    responseType: 'blob'
  })) as AxiosResponse<Blob>
  return res.data
}

export const importClassSubject = async (data: FormData): Promise<string> => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/file/upload`,
    method: 'POST',
    data
  })) as AxiosResponse<string>
  return res.data
}

export const getAllClassSubjectHistory = async (
  page = 1,
  size = 10
): Promise<DefaultResponse<PaginationResponse<HistoryImport[]>>> => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/history`,
    method: 'GET',
    params: { page, size }
  })) as AxiosResponse<DefaultResponse<PaginationResponse<HistoryImport[]>>>

  return res.data
}

export const downloadClassSubjectCSV = async () => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/download-csv`,
    method: 'GET',
    responseType: 'blob'
  })) as AxiosResponse<Blob>
  return res.data
}

export const getClassSubjectRoleByClassSubject = async (idClassSubject: string) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/role-by-class-subject/${idClassSubject}`,
    method: 'GET'
  })) as AxiosResponse<DefaultResponse<RoleClassSubjectResponse[]>>
  return res.data
}

export const getAllBlockByYear = async (params: { year: string }) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/block-by-year`,
    method: 'GET',
    params
  })) as AxiosResponse<DefaultResponse<Block[]>>
  return res.data
}

export const getAllBlock = async (params: { year?: string }) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/block`,
    method: 'GET',
    params
  })) as AxiosResponse<DefaultResponse<Block[]>>
  return res.data
}

export const getSemesterByNameAndYear = async (params: { semesterName: string; year: number }) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/semester-by-name-year`,
    method: 'GET',
    params
  })) as AxiosResponse<DefaultResponse<any>>
  return res.data
}

export const getAllFacility = async () => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/facility`,
    method: 'GET'
  })) as AxiosResponse<DefaultResponse<any[]>>
  return res.data
}

export const getAllDepartment = async () => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/department`,
    method: 'GET'
  })) as AxiosResponse<DefaultResponse<any>>
  return res.data
}

export const getAllSubject = async () => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/subject`,
    method: 'GET'
  })) as AxiosResponse<DefaultResponse<Subject[]>>
  return res.data
}

// Interface for Class Subject Detail View with Students
export interface ClassSubjectDetailViewResponse {
  classSubjectCode: string
  subjectName: string
  shift: string // Ca học
  facilityName: string
  blockSemesterName: string
  status: number
  enrolledStudents: Array<{
    studentId: string
    studentCode: string
    studentName: string
    assignments: Array<{
      assignmentId: string
      assignmentName: string
      status: string
    }>
  }>
  nonEnrolledStudents: Array<{
    studentId: string
    studentCode: string
    studentName: string
    assignments: Array<{
      assignmentId: string
      assignmentName: string
      status: string
    }>
  }>
}

export const detailClassSubjectWithStudents = async (id: string) => {
  const res = (await request({
    url: `${PREFIX_API_ADMIN_CLASS_SUBJECTS}/detail-with-students/${id}`,
    method: 'GET'
  })) as AxiosResponse<DefaultResponse<ClassSubjectDetailViewResponse>>
  return res.data
}
