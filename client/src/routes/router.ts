import { ROUTES_CONSTANTS } from '@/constants/path'
import { ROLES } from '@/constants/roles'
import { useAuthStore } from '@/stores/auth'
import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

export const routes: RouteRecordRaw[] = [
  // Login
  {
    path: ROUTES_CONSTANTS.LOGIN.path,
    name: ROUTES_CONSTANTS.LOGIN.name,
    component: () => import('@/pages/login/Login.vue')
  },

  // Admin
  {
    path: ROUTES_CONSTANTS.ADMIN.path,
    name: ROUTES_CONSTANTS.ADMIN.name,
    redirect: `${ROUTES_CONSTANTS.ADMIN.path}/${ROUTES_CONSTANTS.ADMIN.children.DEPARTMENT.path}`,
    component: () => import('@/layout/Admin.vue'),
    meta: { breadcrumb: 'Quản trị viên' },
    children: [
      {
        path: ROUTES_CONSTANTS.ADMIN.children.DEPARTMENT.path,
        name: ROUTES_CONSTANTS.ADMIN.children.DEPARTMENT.name,
        component: () => import('@/pages/admin/department/Department.vue'),
        meta: { requiresRole: ROLES.ADMIN, requiresAuth: true, breadcrumb: 'Quản lý bộ môn' }
      },
      {
        path: ROUTES_CONSTANTS.ADMIN.children.FACILITY.path,
        name: ROUTES_CONSTANTS.ADMIN.children.FACILITY.name,
        component: () => import('@/pages/admin/facility/Facility.vue'),
        meta: { requiresRole: ROLES.ADMIN, requiresAuth: true, breadcrumb: 'Quản lý cơ sở' }
      },
      {
        path: ROUTES_CONSTANTS.ADMIN.children.DEPARTMENT_FACILITY.path,
        name: ROUTES_CONSTANTS.ADMIN.children.DEPARTMENT_FACILITY.name,
        component: () => import('@/pages/admin/departmentfacility/DFDepartmentFacility.vue'),
        meta: { requiresRole: ROLES.ADMIN, requiresAuth: true, breadcrumb: 'Bộ môn theo cơ sở' }
      },
      {
        path: ROUTES_CONSTANTS.ADMIN.children.STAFF.path,
        name: ROUTES_CONSTANTS.ADMIN.children.STAFF.name,
        component: () => import('@/pages/admin/Staff.vue'),
        meta: { requiresRole: ROLES.ADMIN, requiresAuth: true, breadcrumb: 'Quản lý nhân viên' }
      },
      {
        path: ROUTES_CONSTANTS.ADMIN.children.ROLE.path,
        name: ROUTES_CONSTANTS.ADMIN.children.ROLE.name,
        component: () => import('@/pages/admin/role/Role.vue'),
        meta: { requiresRole: ROLES.ADMIN, requiresAuth: true, breadcrumb: 'Quản lý chức vụ' }
      },
      {
        path: ROUTES_CONSTANTS.ADMIN.children.STAFF_DETAIL.path,
        name: ROUTES_CONSTANTS.ADMIN.children.STAFF_DETAIL.name,
        component: () => import('@/pages/admin/StaffDetail.vue'),
        meta: { requiresRole: ROLES.ADMIN, requiresAuth: true, breadcrumb: 'Chi tiết nhân viên' }
      },
      {
        path: ROUTES_CONSTANTS.ADMIN.children.STUDENT.path,
        name: ROUTES_CONSTANTS.ADMIN.children.STUDENT.name,
        component: () => import('@/pages/admin/student/Student.vue'),
        meta: { requiresRole: ROLES.ADMIN, requiresAuth: true, breadcrumb: 'Quản lý sinh viên' }
      },
      {
        path: ROUTES_CONSTANTS.ADMIN.children.STUDENT_DETAIL.path,
        name: ROUTES_CONSTANTS.ADMIN.children.STUDENT_DETAIL.name,
        component: () => import('@/pages/admin/student/StudentDetail.vue'),
        meta: { requiresRole: ROLES.ADMIN, requiresAuth: true, breadcrumb: 'Chi tiết sinh viên' }
      },
      {
        path: ROUTES_CONSTANTS.ADMIN.children.SEMESTER.path,
        name: ROUTES_CONSTANTS.ADMIN.children.SEMESTER.name,
        component: () => import('@/pages/admin/semester/SemesterBlock.vue'),
        meta: {
          requiresRole: ROLES.ADMIN,
          requiresAuth: true,
          breadcrumb: 'Quản lí học kỳ - Block'
        }
      },
      {
        path: ROUTES_CONSTANTS.ADMIN.children.CLASS_SUBJECT.path,
        name: ROUTES_CONSTANTS.ADMIN.children.CLASS_SUBJECT.name,
        component: () => import('@/pages/admin/classSubject/ClassSubject.vue'),
        meta: {
          requiresRole: ROLES.ADMIN,
          requiresAuth: true,
          breadcrumb: 'Quản lý lớp môn',
          breadcrumbParent: ROUTES_CONSTANTS.ADMIN.name
        }
      },
      {
        path: ROUTES_CONSTANTS.ADMIN.children.SUBJECT.path,
        name: ROUTES_CONSTANTS.ADMIN.children.SUBJECT.name,
        component: () => import('@/pages/admin/subject/Subject.vue'),
        meta: {
          requiresRole: ROLES.ADMIN,
          requiresAuth: true,
          breadcrumb: 'Quản lý môn học',
          breadcrumbParent: ROUTES_CONSTANTS.ADMIN.name
        }
      }
    ]
  },

  // Manage
  {
    path: ROUTES_CONSTANTS.MANAGE.path,
    name: ROUTES_CONSTANTS.MANAGE.name,
    redirect: `${ROUTES_CONSTANTS.MANAGE.path}/${ROUTES_CONSTANTS.MANAGE.children.CLASS.path}`,
    component: () => import('@/layout/Manage.vue'),
    meta: { breadcrumb: 'Giảng viên' },
    children: [
      {
        path: ROUTES_CONSTANTS.MANAGE.children.CLASS.path,
        name: ROUTES_CONSTANTS.MANAGE.children.CLASS.name,
        component: () => import('@/pages/manage/class/Class.vue'),
        meta: { requiresRole: ROLES.MANAGE, requiresAuth: true }
      },
      {
        path: ROUTES_CONSTANTS.MANAGE.children.CLASS_DETAIL.path, // "class/:id"
        name: ROUTES_CONSTANTS.MANAGE.children.CLASS_DETAIL.name, // "manage-class-detail"
        component: () => import('@/pages/manage/class/ClassDetail.vue'),
        props: true,
        meta: {
          requiresAuth: true,
          requiresRole: ROLES.MANAGE,
          breadcrumb: 'Chi tiết lớp môn'
        }
      },
      {
        path: ROUTES_CONSTANTS.MANAGE.children.EXAM.path,
        name: ROUTES_CONSTANTS.MANAGE.children.EXAM.name,
        component: () => import('@/pages/manage/exam/Exam.vue'),
        meta: { requiresRole: ROLES.MANAGE, requiresAuth: true }
      },
      {
        path: ROUTES_CONSTANTS.MANAGE.children.EXAM_DETAIL.path, // "exam/:id"
        name: ROUTES_CONSTANTS.MANAGE.children.EXAM_DETAIL.name, // "ManageExamDetail"
        component: () => import('@/pages/manage/exam/ExamDetail.vue'),
        props: true,
        meta: {
          requiresAuth: true,
          requiresRole: ROLES.MANAGE,
          breadcrumb: 'Chi tiết bài kiểm tra'
        }
      },
      {
        path: ROUTES_CONSTANTS.MANAGE.children.RESULT.path,
        name: ROUTES_CONSTANTS.MANAGE.children.RESULT.name,
        component: () => import('@/pages/manage/result/Result.vue'),
        meta: { requiresRole: ROLES.MANAGE, requiresAuth: true }
      },
      {
        path: ROUTES_CONSTANTS.MANAGE.children.RESULT_DETAIL.path,
        name: ROUTES_CONSTANTS.MANAGE.children.RESULT_DETAIL.name,
        component: () => import('@/pages/manage/result/ResultDetail.vue'),
        props: true,
        meta: {
          requiresAuth: true,
          requiresRole: ROLES.MANAGE,
          breadcrumb: 'Quản lí kết quả chi tiết'
        }
      },
      
      {
        path: ROUTES_CONSTANTS.MANAGE.children.REGRADING.path,
        name: ROUTES_CONSTANTS.MANAGE.children.REGRADING.name,
        component: () => import('@/pages/manage/regrading/Regrading.vue'),
        meta: { requiresRole: ROLES.MANAGE, requiresAuth: true }
      },
      {
        path: ROUTES_CONSTANTS.MANAGE.children.REGRADING_DETAIL.path,
        name: ROUTES_CONSTANTS.MANAGE.children.REGRADING_DETAIL.name,
        component: () => import('@/pages/manage/regrading/RegradingDetail.vue'),
        props: true,
        meta: {
          requiresAuth: true,
          requiresRole: ROLES.MANAGE,
          breadcrumb: 'Quản lí kết quả chi tiết'
        }
      }
    ]
  },

  // Member
  {
    path: ROUTES_CONSTANTS.MEMBER.path,
    name: ROUTES_CONSTANTS.MEMBER.name,
    redirect: `${ROUTES_CONSTANTS.MEMBER.path}/${ROUTES_CONSTANTS.MEMBER.children.DASHBOARD.path}`,
    component: () => import('@/layout/Member.vue'),
    meta: { breadcrumb: 'Sinh viên' },
    children: [
      {
        path: ROUTES_CONSTANTS.MEMBER.children.DASHBOARD.path,
        name: ROUTES_CONSTANTS.MEMBER.children.DASHBOARD.name,
        component: () => import('@/pages/member/Dashboard/Dashboard.vue')
      },
      {
        path: ROUTES_CONSTANTS.MEMBER.children.CLASS.path,
        name: ROUTES_CONSTANTS.MEMBER.children.CLASS.name,
        component: () => import('@/pages/member/Class/Class.vue')
      },
      {
        path: ROUTES_CONSTANTS.MEMBER.children.CLASS_DETAIL.path,
        name: ROUTES_CONSTANTS.MEMBER.children.CLASS_DETAIL.name,
        component: () => import('@/pages/member/Dashboard/ClassDetail.vue'),
        props: true
      },
      {
        path: ROUTES_CONSTANTS.MEMBER.children.EXAM.path,
        name: ROUTES_CONSTANTS.MEMBER.children.EXAM.name,
        component: () => import('@/pages/member/Exam/Exam.vue')
      },
      {
        path: ROUTES_CONSTANTS.MEMBER.children.FEEDBACK.path,
        name: ROUTES_CONSTANTS.MEMBER.children.FEEDBACK.name,
        component: () => import('@/pages/member/Feedback/Feedback.vue')
      }
    ]
  },

  // Redirect
  {
    path: ROUTES_CONSTANTS.REDIRECT.path,
    name: ROUTES_CONSTANTS.REDIRECT.name,
    component: () => import('@/routes/guard/Redirect.vue')
  },

  // Error Pages
  {
    path: ROUTES_CONSTANTS.FORBIDDEN.path,
    name: ROUTES_CONSTANTS.FORBIDDEN.name,
    component: () => import('@/pages/403/Forbidden.vue')
  },
  {
    path: ROUTES_CONSTANTS.UNAUTHORIZED.path,
    name: ROUTES_CONSTANTS.UNAUTHORIZED.name,
    component: () => import('@/pages/401/Unauthorized.vue')
  },
  {
    path: ROUTES_CONSTANTS.NOT_FOUND.path,
    name: ROUTES_CONSTANTS.NOT_FOUND.name,
    component: () => import('@/pages/404/NotFound.vue')
  },

  // Default landing
  {
    path: '/',
    component: () => import('@/routes/guard/Landing.vue'),
    meta: { requiresAuth: true }
  }
]

export const router = createRouter({
  history: createWebHistory(),
  routes
})

// Guard kiểm tra quyền truy cập
router.beforeEach((to, _from, next) => {
  const authStore = useAuthStore()
  const requiresAuth = to.matched.some((record) => record.meta.requiresAuth)
  const requiresRole = to.meta.requiresRole as string | string[] | undefined
  const userRoles = authStore?.user?.rolesCodes

  if (requiresAuth && !authStore.isAuthenticated) {
    return next({ name: ROUTES_CONSTANTS.LOGIN.name })
  }

  if (requiresRole) {
    const roleList = Array.isArray(requiresRole) ? requiresRole : [requiresRole]
    const hasPermission = roleList.some((role) => userRoles?.includes(role))

    if (!hasPermission) {
      return next({ name: ROUTES_CONSTANTS.FORBIDDEN.name })
    }
  }

  next()
})
