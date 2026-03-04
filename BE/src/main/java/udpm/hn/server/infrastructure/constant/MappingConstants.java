package udpm.hn.server.infrastructure.constant;

public final class MappingConstants {

    /* API VERSION PREFIX */
    public static final String API_VERSION_PREFIX = "/api/v1";

    /* API COMMON */
    public static final String API_COMMON = API_VERSION_PREFIX + "/common";

    /* AUTHENTICATION */
    public static final String API_AUTH_PREFIX = API_VERSION_PREFIX + "/auth";

    // Constants representing the base paths for various resources
    public static final String ADMIN = "/admin";

    public static final String TEACHER = "/teacher";

    public static final String MEMBER = "/member";

    // Constants representing the full paths for various resources
    public static final String API_ADMIN_PREFIX = API_VERSION_PREFIX + ADMIN;
    public static final String API_TEACHER_PREFIX = API_VERSION_PREFIX + TEACHER;
    public static final String API_MEMBER_PREFIX = API_VERSION_PREFIX + MEMBER;
    // Constants representing the full paths for various resources under admin
    public static final String API_ADMIN_SUBJECT = API_ADMIN_PREFIX + "/subjects";
    public static final String API_ADMIN_DEPARTMENT = API_ADMIN_PREFIX + "/department";
    public static final String API_ADMIN_MAJOR = API_ADMIN_PREFIX + "/major";
    public static final String API_ADMIN_FACILITY = API_ADMIN_PREFIX + "/facility";
    public static final String API_ADMIN_ROLE = API_ADMIN_PREFIX + "/role";
    public static final String API_ADMIN_DEPARTMENT_FACILITY = API_ADMIN_PREFIX + "/department-facility";
    public static final String API_ADMIN_MAJOR_FACILITY = API_ADMIN_PREFIX + "/major-facility";
    public static final String API_ADMIN_STAFF = API_ADMIN_PREFIX + "/staff";
    public static final String API_ADMIN_CATEGORY = API_ADMIN_PREFIX + "/category";
    public static final String API_ADMIN_STUDENT = API_ADMIN_PREFIX + "/student";
    public static final String API_ADMIN_CLASS_SUBJECT = API_ADMIN_PREFIX + "/class-subjects";

    // TEACHER report
    public static final String API_MANAGE_REPORT = API_TEACHER_PREFIX + "/report";
    public static final String API_MANAGE_TEST = API_TEACHER_PREFIX + "/test";
    public static final String API_MANAGE_CLASS_SUBJECT = API_TEACHER_PREFIX + "/class-subjects";
    public static final String API_MANAGE_RESULT = API_TEACHER_PREFIX + "/result";
    public static final String API_MANAGE_REGRADING = API_TEACHER_PREFIX + "/regrading";

    public static final String API_ADMIN_BLOCK = API_ADMIN_PREFIX + "/block";
    public static final String API_ADMIN_SEMESTER = API_ADMIN_PREFIX + "/semester";

    //MEMBER
    public static final String API_MEMBER_EXAM = API_MEMBER_PREFIX + "/manage-exam";
    public static final String API_MEMBER_DASHBOARD = API_MEMBER_PREFIX + "/dashboard";
}
