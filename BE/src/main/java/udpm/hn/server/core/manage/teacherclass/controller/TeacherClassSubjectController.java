package udpm.hn.server.core.manage.teacherclass.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.manage.teacherclass.model.response.ClassDetailResponse;
import udpm.hn.server.core.manage.teacherclass.service.ClassService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_MANAGE_CLASS_SUBJECT)
public class TeacherClassSubjectController {
        private final ClassService classSubjectService;

        @GetMapping
        public ResponseEntity<?> getClassSubjects(
                        @RequestParam(required = false) Long facilityId,
                        @RequestParam(required = false) Integer status,
                        @RequestParam(required = false) String classSubjectCode,
                        @RequestParam(required = false) String subjectName,
                        @RequestParam(required = false) String blockId,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "10") int size,
                        @RequestParam(defaultValue = "createdDate,desc") String[] sort) {

                String[] sortParams = sort[0].split(",");
                String sortBy = sortParams[0];
                String sortDirection = sortParams.length > 1 ? sortParams[1] : "asc";

                Sort sortObj = sortDirection.equalsIgnoreCase("desc")
                                ? Sort.by(sortBy).descending()
                                : Sort.by(sortBy).ascending();

                Pageable pageable = PageRequest.of(page, size, sortObj);

                // Convert Integer status to EntityStatus
                EntityStatus statusEnum = null;
                if (status != null) {
                        statusEnum = status == 0 ? EntityStatus.ACTIVE : EntityStatus.INACTIVE;
                }

                return Helper.createResponseEntity(
                                ResponseObject.successForward(
                                                classSubjectService.findAllClassSubjects(
                                                                facilityId,
                                                                statusEnum,
                                                                classSubjectCode,
                                                                subjectName,
                                                                blockId,
                                                                pageable),
                                                "Successfully retrieved class subjects"));
        }

        @GetMapping("/blocks")
        public ResponseEntity<?> getBlocks() {
                return Helper.createResponseEntity(
                                ResponseObject.successForward(
                                                classSubjectService.getAllBlocks(),
                                                "Successfully retrieved blocks"));
        }

        @GetMapping("/{id}/detail")
        public ResponseEntity<?> getClassSubjectDetail(@PathVariable String id) throws Exception {
                return Helper.createResponseEntity(
                                ResponseObject.successForward(
                                                classSubjectService.findClassSubjectDetailWithStudents(id),
                                                "Successfully retrieved class subject detail"));
        }
}
