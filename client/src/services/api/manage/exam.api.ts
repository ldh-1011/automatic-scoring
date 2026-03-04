import { PREFIX_API_STAFF_ADMIN_STAFF_TEST } from '@/constants/url'
import request from '@/services/request'
import {
  PaginationParams,
  PaginationResponse,
  DefaultResponse
} from '@/types/api.common'
import { AxiosResponse } from 'axios'

export interface TestClassSubjectRequest extends PaginationParams {
  subjectId?: string
  facilityId?: string
  staffId?: string
  status?: number
  classSubjectId?: string
  blockSemesterName?: string
  study?: string
  subjectName?:string
  studentCount?:string
}


export interface TestClassSubjectResponse {
  classSubjectId: string
  classSubjectCode: string  // ⚡ chỉ để hiển thị
  name: string
  facilityName: string
  status: number
  studentCodes?: string[]
  blockSemesterName: string
  study: string
  subjectName:string
  studentCount:string
}

export interface TestExamPaperRequest extends PaginationParams {
  examPaperCode?: string
  path?: string
  status?: number
  staffId?: string
  studentId?: string
  classSubjectId?: string   // ⚡ dùng để gắn với lớp môn
  studentCodes?: string[]
}

export interface TestExamPaperResponse {
  id: string
  examPaperCode: string
  path: string
  status: number
  classSubjectId?: string
}

export interface ExamAnswerRequest extends PaginationParams {
  examId?: string
  numberSentence?: string
  correctAnswer?: string
}

export interface ExamAnswerResponse {
  id: string
  numberSentence: string
  correctAnswer: string
}

export function getAllClassSubjects(
  params: TestClassSubjectRequest
): Promise<
  AxiosResponse<
    DefaultResponse<PaginationResponse<TestClassSubjectResponse>>
  >
> {
  return request.get(`${PREFIX_API_STAFF_ADMIN_STAFF_TEST}`, {
    params
  })
}

export function changeClassSubjectStatus(
  classSubjectId: string
): Promise<AxiosResponse<DefaultResponse<any>>> {
  return request.put(
    `${PREFIX_API_STAFF_ADMIN_STAFF_TEST}/${classSubjectId}/change-status`
  )
}

export const getAllExamPapers = async (
  params: TestExamPaperRequest
): Promise<DefaultResponse<PaginationResponse<TestExamPaperResponse>>> => {
  const res = (await request({
    url: `${PREFIX_API_STAFF_ADMIN_STAFF_TEST}/exam-paper`,
    method: "GET",
    params
  })) as AxiosResponse<
    DefaultResponse<PaginationResponse<TestExamPaperResponse>>
  >
  return res.data
}


export const createExamPaper = async (
  payload: TestExamPaperRequest
): Promise<DefaultResponse<any>> => {
  const res = (await request({
    url: `${PREFIX_API_STAFF_ADMIN_STAFF_TEST}/add`,
    method: 'POST',
    data: payload
  })) as AxiosResponse<DefaultResponse<any>>

  return res.data
}

export const updateExamPaper = async (
  examPaperId: string,
  payload: TestExamPaperRequest
): Promise<DefaultResponse<any>> => {
  const res = (await request({
    url: `${PREFIX_API_STAFF_ADMIN_STAFF_TEST}/update/${examPaperId}`,
    method: 'PUT',
    data: payload
  })) as AxiosResponse<DefaultResponse<any>>

  return res.data
}

export function getExamPaperDetail(
  examId: string,
  staffId: string,
  classSubjectId: string
) {
  return request.get(`${PREFIX_API_STAFF_ADMIN_STAFF_TEST}/${examId}/detail`, {
    params: { staffId, classSubjectId }
  })
}

export function changeExamStatus(
  examId: string
): Promise<AxiosResponse<DefaultResponse<any>>> {
  return request.put(
    `${PREFIX_API_STAFF_ADMIN_STAFF_TEST}/exam-paper/${examId}/change-status`
  )
}

export const getExamAnswers = async (
  examId: string,
  params: ExamAnswerRequest
): Promise<DefaultResponse<PaginationResponse<ExamAnswerResponse>>> => {
  const res = (await request({
    url: `${PREFIX_API_STAFF_ADMIN_STAFF_TEST}/exam-answer`,
    method: 'GET',
    params: { examAnswerId: examId, ...params }
  })) as AxiosResponse<
    DefaultResponse<PaginationResponse<ExamAnswerResponse>>
  >
  return res.data
}

export const downloadAnswerTemplate = async (examCode: string) => {
  return request.get<Blob>(`${PREFIX_API_STAFF_ADMIN_STAFF_TEST}/${examCode}/template`, {
    responseType: 'blob'
  })
}

export const uploadExamAnswers = async (
  examId: string,
  file: File
): Promise<DefaultResponse<any>> => {
  const formData = new FormData()
  formData.append('file', file)

  const res = (await request({
    url: `${PREFIX_API_STAFF_ADMIN_STAFF_TEST}/upload/${examId}`,
    method: 'POST',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })) as AxiosResponse<DefaultResponse<any>>

  return res.data
}
