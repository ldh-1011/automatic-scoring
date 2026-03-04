<template>
  <a-modal :open="open" :title="title" @ok="handleSubmit" @cancel="emit('update:open', false)" ok-text="Lưu"
    cancel-text="Hủy">
    <a-form layout="vertical">
      <!-- Mã bài thi -->
      <a-form-item label="Mã bài thi" :validate-status="errors.examPaperCode ? 'error' : ''"
        :help="errors.examPaperCode">
        <a-input v-model:value="form.examPaperCode" placeholder="Nhập mã bài thi" />
      </a-form-item>

      <!-- Đường dẫn -->
      <a-form-item label="Đường dẫn" :validate-status="errors.path ? 'error' : ''" :help="errors.path">
        <a-input v-model:value="form.path" placeholder="Nhập đường dẫn file" />
      </a-form-item>

      <!-- Nhập danh sách SV -->
      <a-form-item label="Danh sách sinh viên (mỗi dòng 1 SV: SV001 - Tên - Email)"
        :validate-status="errors.note ? 'error' : ''" :help="errors.note">
        <a-textarea v-model:value="form.note" placeholder="VD: SV001 - Nguyễn Văn A - email@gmail.com" :rows="3" />
      </a-form-item>

      <!-- Bảng hiển thị SV sau khi lưu -->
      <a-form-item v-if="students.length > 0" label="Sinh viên đã thêm">
        <a-table :columns="studentColumns" :data-source="students" row-key="studentCode" bordered size="small"
          :pagination="false" />
      </a-form-item>
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
import { ref, watch } from "vue"
import { message } from "ant-design-vue"
import {
  createExamPaper,
  updateExamPaper,
  getExamPaperDetail
} from "@/services/api/manage/exam.api.ts"

// props từ cha
const props = defineProps<{
  open: boolean
  examId: string | null
  title: string
  classSubjectId: string
}>()

const emit = defineEmits(["update:open", "success"])

// form state
const form = ref({
  examPaperCode: "",
  path: "",
  note: ""
})

// error state
const errors = ref<{ [key: string]: string }>({
  examPaperCode: "",
  path: "",
  note: ""
})

const students = ref<any[]>([])

const studentColumns = [
  { title: "Mã SV", dataIndex: "studentCode", key: "studentCode" },
  { title: "Tên SV", dataIndex: "fullName", key: "fullName" },
  { title: "Email", dataIndex: "email", key: "email" }
]

// load dữ liệu khi edit
watch(
  () => props.examId,
  async (id) => {
    if (id) {
      try {
        const res = await getExamPaperDetail(id, "STAFF001", props.classSubjectId)
        const exam = res.data.data
        if (exam) {
          form.value = {
            examPaperCode: exam.examPaperCode || "",
            path: exam.path || "",
            note: (exam.students || []).map((s: string) => s).join("\n")
          }

          students.value = (exam.students || []).map((line: string) => {
            const parts = line.split("-").map((p) => p.trim())
            return {
              studentCode: parts[0],
              fullName: parts[1],
              email: parts[2]
            }
          })
        }
      } catch (err) {
        console.error("Lỗi khi load exam detail:", err)
      }
    } else {
      // reset khi thêm mới
      form.value = { examPaperCode: "", path: "", note: "" }
      students.value = []
      errors.value = { examPaperCode: "", path: "", note: "" }
    }
  },
  { immediate: true }
)

const validateForm = () => {
  errors.value = { examPaperCode: "", path: "", note: "" }
  let valid = true

  if (!form.value.examPaperCode.trim()) {
    errors.value.examPaperCode = "Mã bài thi không được để trống"
    valid = false
  }

  if (!form.value.path.trim()) {
    errors.value.path = "Đường dẫn không được để trống"
    valid = false
  }

  if (!form.value.note.trim()) {
    errors.value.note = "Danh sách sinh viên không được để trống"
    valid = false
  }

  return valid
}

const handleSubmit = async () => {
  if (!validateForm()) return

  try {
    const studentCodes = form.value.note
      .split("\n")
      .map((line) => line.split("-")[0].trim())
      .filter((code) => code)

    const payload = {
      examPaperCode: form.value.examPaperCode,
      path: form.value.path,
      classSubjectId: props.classSubjectId,
      studentCodes
    }

    let res
    if (props.examId) {
      res = await updateExamPaper(props.examId, payload)
      message.success("Cập nhật bài thi thành công")
    } else {
      res = await createExamPaper(payload)
      message.success("Thêm bài thi thành công")
    }

    if (res?.data?.addedStudents) {
      students.value = res.data.addedStudents.map((s: any) => ({
        studentCode: s.studentCode,
        fullName: s.fullName,
        email: s.email
      }))
    }

    emit("success")
    emit("update:open", false)
  } catch (err: any) {
    const status = err?.response?.status
    const msg = err?.response?.data?.message || ""

    if (status === 409) {
      // Conflict: Mã đề thi trùng hoặc sinh viên trùng
      if (msg.includes("Mã") || msg.includes("examPaperCode")) {
        errors.value.examPaperCode = msg || "Mã bài thi đã tồn tại"
      } else {
        errors.value.note = msg || "Có sinh viên bị trùng trong danh sách"
      }
    } else if (status === 400) {
      // Bad Request: Sinh viên không hợp lệ hoặc không trong lớp
      if (msg) {
        message.error(msg)
        errors.value.note = msg
      } else {
        message.error("Dữ liệu không hợp lệ. Vui lòng kiểm tra lại!")
      }
    } else {
      // Lỗi khác
      message.error(msg || "Lỗi khi lưu bài thi")
    }
  }
}
</script>
