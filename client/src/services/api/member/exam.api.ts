import { API_MEMBER_EXAM } from '@/constants/url'
import request from '@/services/request'
import type { DefaultResponse, PaginationParams, PaginationResponse } from '@/types/api.common'
import type { AxiosResponse } from 'axios'

// ✅ Interface cho request (đã dùng đúng 'status')
export interface StudentClassSubjectRequest extends PaginationParams {
  subjectCode?: string
  classSubjectCode?: string
  status?: string
  id?:string
}

// ✅ Response từ backend
export interface StudentClassSubjectResponse {
  name: string
  subjectCode: string
  classSubjectCode: string
  classSubjectId: string
  examId: string | null
  examFileUrl: string | null
  assignmentDate: string | null
  submissionDate: string | null
  score: number | null
  id: string
}


// ✅ Response chi tiết bài thi
export interface AssignmentDetailResponse {
  numberSentence: number
  studentAnswers: string
  correctAnswer: string
}


// ✅ Hàm gọi API
export const getMyClassSubjects = async (params?: StudentClassSubjectRequest) => {
  const res = await request({
    url: `${API_MEMBER_EXAM}/my_class`,
    method: 'GET',
    params
  }) as AxiosResponse<DefaultResponse<PaginationResponse<StudentClassSubjectResponse[]>>>

  return res.data
}

export const downloadExamQuestions = async (examId: string | number) => {
  const res = await request({
    url: `${API_MEMBER_EXAM}/export/${examId}`,
    method: 'GET',
    responseType: 'blob'
  }) as AxiosResponse<Blob>

  // Lấy tên file từ header nếu có
  const contentDisposition = res.headers['content-disposition']
  let filename = `exam-${examId}-questions.txt`
  if (contentDisposition) {
    const match = contentDisposition.match(/filename="?([^"]+)"?/)
    if (match?.[1]) {
      filename = match[1]
    }
  }

  return { blob: res.data, filename }
}

export async function uploadExamAssignment(formData: FormData) {
  return request.post(`${API_MEMBER_EXAM}/upload`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

//  Lấy chi tiết bài thi theo assignmentId
export const getAssignmentDetails = async (assignmentId: string) => {
  const res = await request({
    url: `${API_MEMBER_EXAM}/assignment/${assignmentId}/details`,
    method: 'GET'
  }) as AxiosResponse<DefaultResponse<AssignmentDetailResponse[]>>

  return res.data
}
