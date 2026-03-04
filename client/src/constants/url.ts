import { ROLES } from './roles'

export const { VITE_BASE_URL_SERVER } = import.meta.env || {}

export const { VITE_BASE_URL_CLIENT } = import.meta.env || {}

// DOMAIN
export const DOMAIN_BACKEND = `${VITE_BASE_URL_SERVER}` as string

export const DOMAIN_FRONTEND = `${VITE_BASE_URL_CLIENT}` as string

export const URL_FRONTEND = `${DOMAIN_FRONTEND}/redirect`

// export const URL_FRONTEND_ORGANIZATION = `${DOMAIN_FRONTEND}/organization`

//SUB_REDIRECT
export const SCREEN_ROLE_ADMIN = `&screen=${ROLES.ADMIN}`
export const SCREEN_ROLE_MANAGE = `&screen=${ROLES.MANAGE}`
export const SCREEN_ROLE_MEMBER = `&screen=${ROLES.MEMBER}`

export const URL_OAUTH2_GOOGLE_ADMIN = () =>
  `${DOMAIN_BACKEND}/oauth2/authorize/google?redirect_uri=${URL_FRONTEND}${SCREEN_ROLE_ADMIN}` as string
export const URL_OAUTH2_GOOGLE_MANAGE = (facilityLogin) =>
  `${DOMAIN_BACKEND}/oauth2/authorize/google?redirect_uri=${URL_FRONTEND}${SCREEN_ROLE_MANAGE}&facility_login=${facilityLogin}` as string
export const URL_OAUTH2_GOOGLE_MEMBER = (facilityLogin) =>
  `${DOMAIN_BACKEND}/oauth2/authorize/google?redirect_uri=${URL_FRONTEND}${SCREEN_ROLE_MEMBER}&facility_login=${facilityLogin}` as string

export const API_URL = `${VITE_BASE_URL_SERVER}/api/v1` as string

// AUTH API
export const PREFIX_API_AUTH = `${API_URL}/auth` as string

// ADMIN API
export const PREFIX_API_ADMIN = `${API_URL}/admin` as string

export const API_ADMIN_CATEGORY = `${PREFIX_API_ADMIN}/category` as string

export const API_ADMIN_DEPARTMENT = `${PREFIX_API_ADMIN}/department` as string

export const API_ADMIN_MAJOR = `${PREFIX_API_ADMIN}/major` as string

export const API_ADMIN_FACILITY = `${PREFIX_API_ADMIN}/facility` as string

export const API_ADMIN_DEPARTMENT_FACILITY = `${PREFIX_API_ADMIN}/department-facility` as string

export const API_ADMIN_MAJOR_FACILITY = `${PREFIX_API_ADMIN}/major-facility` as string

export const API_ADMIN_STUDENT = `${PREFIX_API_ADMIN}/student` as string

export const API_ADMIN_ROLE = `${PREFIX_API_ADMIN}/role` as string

export const API_ADMIN_SUBJECT = `${PREFIX_API_ADMIN}/subject` as string

export const API_ADMIN_REPORT = `${PREFIX_API_ADMIN}/report` as string

// STAFF ADMIN
export const PREFIX_API_STAFF_ADMIN = `${PREFIX_API_ADMIN}/staff` as string

export const PREFIX_API_ADMIN_STAFF_DETAIL = `${PREFIX_API_STAFF_ADMIN}/detailStaff` as string

export const PREFIX_API_ADMIN_STAFF_DETAIL_DEPARTMENT_MAJOR =
  `${PREFIX_API_ADMIN_STAFF_DETAIL}/department-major` as string

export const PREFIX_API_STAFF_ADMIN_STAFF_FACILITY = `${PREFIX_API_STAFF_ADMIN}/facility` as string

export const PREFIX_API_ADMIN_CLASS_SUBJECTS = `${PREFIX_API_ADMIN}/class-subjects` as string

export const PREFIX_API_STAFF_ADMIN_STAFF_DEPARTMENT =
  `${PREFIX_API_STAFF_ADMIN}/department` as string

export const PREFIX_API_STAFF_ADMIN_STAFF_MAJOR =
  `${PREFIX_API_STAFF_ADMIN}/major-department` as string

// API STUDENT

export const PREFIX_API_ADMIN_STUDENT_DOWNLOAD_TEMPLATE = `${API_ADMIN_STUDENT}/template` as string

// MEMBER API
export const PREFIX_API_MEMBER = `${API_URL}/member` as string

export const PREFIX_API_MANAGE = `${API_URL}/teacher` as string
export const API_MANAGE_CLASS = `${PREFIX_API_MANAGE}/manage-class` as string
export const API_MEMBER_EXAM = `${PREFIX_API_MEMBER}/manage-exam` as string
export const API_MEMBER_NOTIFICATION = `${PREFIX_API_MEMBER}/notification-member` as string
export const API_MANAGE_RESULT = `${PREFIX_API_MANAGE}/manage-result` as string

export const PREFIX_API_STAFF_ADMIN_STAFF_TEST = `${PREFIX_API_MANAGE}/test` as string
export const PREFIX_API_STAFF_ADMIN_STAFF_RESULT = `${PREFIX_API_MANAGE}/result` as string

export const PREFIX_API_STAFF_ADMIN_STAFF_REGRADING = `${PREFIX_API_MANAGE}/regrading` as string

    
