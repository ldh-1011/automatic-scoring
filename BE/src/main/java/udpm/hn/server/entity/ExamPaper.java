    package udpm.hn.server.entity;

    import jakarta.persistence.*;
    import lombok.*;
    import org.hibernate.annotations.DynamicUpdate;
    import udpm.hn.server.entity.base.PrimaryEntity;

    import java.io.Serializable;
    import java.util.List;

    @Entity
    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    @Table(name = "exam_paper")
    @DynamicUpdate
    public class ExamPaper extends PrimaryEntity implements Serializable {

        @ManyToMany
        @JoinTable(
                name = "exam_class_subject",
                joinColumns = @JoinColumn(name = "id_exam"),
                inverseJoinColumns = @JoinColumn(name = "id_class_subject")
        )
        private List<ClassSubject> appliedClassSubjects;

        @Column(name = "exam_paper_code" ,unique = true, nullable = false)
        private String examPaperType;

        @Column(name = "created_exam_paper_date")
        private Long examPaperCreatedDate;

        @Column(name = "exam_paper_deadline_date")
        private Long examPaperDeadlineDate;

        @Column(name = "path")
        private String path;

        @ManyToOne
        @JoinColumn(name = "id_staff")
        private Staff staff;

    }
