import { PREFIX_API_STAFF_ADMIN_STAFF_RESULT } from '@/constants/url'
import request from '@/services/request'
import {
  PaginationParams,
  PaginationResponse,
  DefaultResponse
} from '@/types/api.common'
import { AxiosResponse } from 'axios'

export interface ResultClassSubjectRequest extends PaginationParams {
  subjectId?: string
  facilityId?: string
  staffId?: string
  status?: number
  classSubjectId?: string
  blockSemesterName?: string
  study?: string
  studentCount?:string
}

export interface ResultClassSubjectResponse {
  classSubjectId: string
  classSubjectCode: string
  name: string
  facilityName: string
  status: number
  studentCodes?: string[]
  blockSemesterName: string
  study: string
  studentCount:string
}

export interface ResultAssignmentRequest extends PaginationParams {
  id?: string
  studentCode?: string
  studentName?: string
  examCode?: string
  score?: number
  status?: number
}

export interface ResultAssignmentDetailRequest extends PaginationParams {
  assignmentId?:string
  numberSentence?: number
  studentCode?: string
}

export interface ResultAssignmentDetailResponse {
  numberSentence: number
  studentAnswers: string
  correctAnswer: string
}


export interface ResultAssignmentResponse {
  id: string
  studentCode: string
  studentName: string
  examCode: string
  score: number
  status: number
}

export function getAllClassSubjects(
  params: ResultClassSubjectRequest
): Promise<
  AxiosResponse<
    DefaultResponse<PaginationResponse<ResultClassSubjectResponse>>
  >
> {
  return request.get(`${PREFIX_API_STAFF_ADMIN_STAFF_RESULT}/class-subject`, {
    params
  })
}

export function getAllStudents(
  classSubjectCode: string,
  params: ResultAssignmentRequest
): Promise<
  AxiosResponse<DefaultResponse<PaginationResponse<ResultAssignmentResponse>>>
> {
  return request.get(`${PREFIX_API_STAFF_ADMIN_STAFF_RESULT}/student`, {
    params: {
      classSubjectCode,
      ...params
    }
  })
}

export function getAssignmentDetails(
  assignmentId: string,
  params: ResultAssignmentDetailRequest
): Promise<
  AxiosResponse<
    DefaultResponse<PaginationResponse<ResultAssignmentDetailResponse>>
  >
> {
  return request.get(
    `${PREFIX_API_STAFF_ADMIN_STAFF_RESULT}/assignment/${assignmentId}/details`,
    {
      params
    }
  )
}

export function deleteAssignment(
  assignmentId: string
): Promise<AxiosResponse<DefaultResponse<null>>> {
  return request.delete(`${PREFIX_API_STAFF_ADMIN_STAFF_RESULT}/delete/${assignmentId}`)
}





