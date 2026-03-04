import { PREFIX_API_STAFF_ADMIN_STAFF_REGRADING, PREFIX_API_STAFF_ADMIN_STAFF_RESULT } from '@/constants/url'
import request from '@/services/request'
import {
  PaginationParams,
  PaginationResponse,
  DefaultResponse
} from '@/types/api.common'
import { AxiosResponse } from 'axios'

export interface RegradingStudentRequest extends PaginationParams {
  subjectId?: string
  facilityId?: string
  staffId?: string
  status?: number
  classSubjectId?: string
  blockSemesterName?: string
  study?: string

  feedbackCount?:string
}

export interface RegradingStudentResponse {
  classSubjectId: string
  classSubjectCode: string
  subjectname: string
  facilityName: string
  status: number
  studentCodes?: string[]
  blockSemesterName: string
  study: string

  feedbackCount:string
}



export interface RegradingFeedbackRequest extends PaginationParams {
  id?: string
  studentCode?: string
  studentName?: string
  examCode?: string
  feedbackType?: string
  feedbackStatus?: string
  reason?: string
  score?: number
    feedbackId?:string
  status?: number
}


export interface RegradingFeedbackResponse {
  id: string
  studentCode: string
  studentName: string
  examCode: string
  score: number
   feedbackType: string
  feedbackStatus: string
  reason: string
  status: number
  newScore?: number
  feedbackId:string
}
export interface RegradingAssignmentDetailRequest extends PaginationParams {
  assignmentId?:string
  numberSentence?: number
  studentCode?: string
}

export interface RegradingAssignmentDetailResponse {
  numberSentence: number
  studentAnswers: string
  correctAnswer: string
}
export interface UpdateFeedbackRequest extends PaginationParams {
  feedbackId?:string
  newScore?: number
  specificQuestions?: string
  staffResponse?: string
}

export interface UpdateFeedbackResponse {
  newScore: number
  specificQuestions: string
  staffResponse: string
}

export function getAllRegrading(
  params: RegradingStudentRequest
): Promise<
  AxiosResponse<
    DefaultResponse<PaginationResponse<RegradingStudentResponse>>
  >
> {
  return request.get(`${PREFIX_API_STAFF_ADMIN_STAFF_REGRADING}/class-subject-grading`, {
    params
  })
}

export function getAllStudentsRegrading(
  classSubjectCode: string,
  params: RegradingFeedbackRequest
): Promise<
  AxiosResponse<DefaultResponse<PaginationResponse<RegradingFeedbackResponse>>>
> {
  return request.get(`${PREFIX_API_STAFF_ADMIN_STAFF_REGRADING}/student`, {
    params: {
      classSubjectCode,
      ...params
    }
  })
}

export function getAssignmentDetails(
  assignmentId: string,
  params: RegradingAssignmentDetailRequest
): Promise<
  AxiosResponse<
    DefaultResponse<PaginationResponse<RegradingAssignmentDetailResponse>>
  >
> {
  return request.get(
    `${PREFIX_API_STAFF_ADMIN_STAFF_REGRADING}/assignment/${assignmentId}/details`,
    {
      params
    }
  )
}
export const updateFeedback = async (data: UpdateFeedbackRequest, id: string) => {
  const res = (await request({
    url: `${PREFIX_API_STAFF_ADMIN_STAFF_REGRADING}/update-regrading/${id}`,
    method: 'PUT',
    data: data
  })) as AxiosResponse<DefaultResponse<UpdateFeedbackResponse>>

  return res.data
}
export function deleteFeedback(
  feedbackId: string
): Promise<AxiosResponse<DefaultResponse<null>>> {
  return request.put(`${PREFIX_API_STAFF_ADMIN_STAFF_REGRADING}/delete/${feedbackId}`)
}










