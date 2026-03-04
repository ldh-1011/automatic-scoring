import { ClassSubjectResponse, ClassSubjectRequest } from '../services/api/manage/class.api'

declare module '@/services/api/manage/class.api' {
  export * from '../services/api/manage/class.api'
}

declare module 'vue' {
  interface ComponentCustomProperties {
    $message: typeof import('ant-design-vue')['message']
  }
}
