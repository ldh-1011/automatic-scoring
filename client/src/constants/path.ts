export const ROUTES_CONSTANTS = {
  // Đăng nhập
  LOGIN: {
    path: '/login',
    name: 'login'
  },

  // ADMIN
  ADMIN: {
    path: '/admin',
    name: 'admin',
    children: {
      STAFF: { path: 'staff', name: 'admin-staff' },
      STAFF_DETAIL: { path: 'staff-detail/:id', name: 'admin-staff-detail' },
      ROLE: { path: 'role', name: 'admin-role' },
      DEPARTMENT: { path: 'department', name: 'admin-department' },
      FACILITY: { path: 'facility', name: 'admin-facility' },
      DEPARTMENT_FACILITY: { path: 'department-facility', name: 'admin-department-facility' },
      CATEGORY: { path: 'category', name: 'admin-category' },
      STUDENT: { path: 'student', name: 'admin-student' },
      STUDENT_DETAIL: { path: 'student-detail/:id', name: 'admin-student-detail' },
      SEMESTER: { path: 'semester', name: 'admin-semester' },
      SEMESTER_BLOCK: { path: 'semester-block', name: 'admin-semester-block' },
      CLASS_SUBJECT: {
        path: 'class-subject',
        name: 'class-subject'
      },
      CLASS_SUBJECT_DETAIL: {
        path: 'class-subject/:id',
        name: 'class-subject-detail'
      },
      SUBJECT: {
        path: 'subject',
        name: 'subject'
      }
    }
  },

  // MANAGE
  MANAGE: {
    path: '/manage',
    name: 'manage',
    children: {
      CLASS: { path: 'class', name: 'manage-class' },
      CLASS_DETAIL: { path: 'class/:id', name: 'manage-class-detail' },
      EXAM: { path: 'exam', name: 'manage-exam' },
      EXAM_DETAIL: { path: "exam/:id", name: "ManageExamDetail" },
      RESULT: { path: 'result', name: 'manage-result' },
      RESULT_DETAIL: { path: "result/::classSubjectCode", name: "manage-result-detail" },
        REGRADING: { path: 'regrading', name: 'manage-grading' },
          REGRADING_DETAIL: { path: "regrading/::classSubjectCode", name: "manage-regrading-detail" },
    }
  },

  // MEMBER (Sinh viên)
  MEMBER: {
    path: '/member',
    name: 'member',
    children: {
      DASHBOARD: { path: 'dashboard', name: 'member-dashboard' },
      CLASS: { path: 'class', name: 'member-class' },
      CLASS_DETAIL: { path: 'class/:id', name: 'member-class-detail' },
      EXAM: { path: 'exam', name: 'member-exam' },
      FEEDBACK: { path: 'feedback', name: 'member-feedback' },
    }
  },

  // Trang lỗi, điều hướng
  FORBIDDEN: { path: '/error/403', name: 'forbidden' },
  UNAUTHORIZED: { path: '/error/401', name: 'unauthorized' },
  NOT_FOUND: { path: '/:pathMatch(.*)*', name: 'not-found' },
  REDIRECT: { path: '/redirect', name: 'redirect' }
}
