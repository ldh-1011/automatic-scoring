import request from '@/services/request'
import {
  PaginationParams,
  PaginationResponse,
  DefaultResponse
} from '@/types/api.common'
import { AxiosResponse } from 'axios'
import { PREFIX_API_MANAGE } from '@/constants/url'
const BASE_URL = `${PREFIX_API_MANAGE}/class-subjects`

 

export interface ClassSubjectResponse {
  classSubjectId: string
  classSubjectCode: string
  subjectName: string
  facilityName: string
  status: number
  study: string
  blockSemesterName: string
  studentCount: number  // Backend returns Integer, so use number
}

export interface ClassSubjectDetailResponse {
  classSubjectId: string
  classSubjectCode: string
  subjectName: string
  study: string
  blockSemesterName: string
  facilityName: string
  status: number
  enrolledStudents: StudentInfo[]
  nonEnrolledStudents: StudentInfo[]
}

export interface StudentInfo {
  studentId: string
  studentCode: string
  studentName: string
  assignments: AssignmentInfo[]
  isEnrolled: boolean
}

export interface AssignmentInfo {
  assignmentId: string
  assignmentName: string
  status: string
  submittedDate: string | null
}

export interface ClassSubjectRequest extends PaginationParams {
  facilityId?: string
  status?: number
  classSubjectCode?: string
  blockSemesterName?: string
  study?: string
  subjectName?: string // For searching by subject name
  studentCount?: string
  classCode?: string // For searching by class code
}

export const classApi = {
  getClassSubjects: async (params?: ClassSubjectRequest): Promise<AxiosResponse<DefaultResponse<PaginationResponse<ClassSubjectResponse>>>> => {
    // The backend expects classSubjectCode directly
    return request.get(BASE_URL, { params })
  },

  getClassSubjectById: async (id: string) => {
    const response = await request.get<DefaultResponse<ClassSubjectResponse>>(`${BASE_URL}/${id}`)
    return response.data.data
  },

    const response = await request.get<DefaultResponse<ClassSubjectDetailResponse>>(`${BASE_URL}/${id}/detail`)
    return response.data
  },

  getBlocks: async () => {
    const response = await request.get<DefaultResponse<BlockListResponse[]>>(`${BASE_URL}/blocks`)
    return response.data
  }
}

export interface BlockListResponse {
  blockId: string
  blockName: string
  year: number
  semesterName: string
}

export type { ClassSubjectResponse as ClassSubjectResponseType }
