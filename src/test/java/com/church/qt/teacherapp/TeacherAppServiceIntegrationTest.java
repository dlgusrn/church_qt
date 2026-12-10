package com.church.qt.teacherapp;

import com.church.qt.admin.AdminService;
import com.church.qt.domain.fruit.FruitAdjustment;
import com.church.qt.domain.fruit.FruitAdjustmentPage;
import com.church.qt.domain.fruit.FruitType;
import com.church.qt.domain.devotion.DevotionCheckRepository;
import com.church.qt.domain.devotion.DevotionCheck;
import com.church.qt.domain.fruit.FruitAdjustmentRepository;
import com.church.qt.domain.meetingnote.MeetingNoteRepository;
import com.church.qt.domain.student.Student;
import com.church.qt.domain.student.StudentRepository;
import com.church.qt.domain.teacher.Teacher;
import com.church.qt.domain.teacher.TeacherRepository;
import com.church.qt.domain.teacher.TeacherRole;
import com.church.qt.domain.year.Year;
import com.church.qt.domain.year.YearRepository;
import com.church.qt.domain.yearclass.YearClass;
import com.church.qt.domain.yearclass.YearClassRepository;
import com.church.qt.domain.yearclass.YearClassStudent;
import com.church.qt.domain.yearclass.YearClassStudentRepository;
import com.church.qt.domain.yearclass.YearClassTeacher;
import com.church.qt.domain.yearclass.YearClassTeacherRepository;
import com.church.qt.domain.yearstudent.YearStudent;
import com.church.qt.domain.yearstudent.YearStudentRepository;
import com.church.qt.domain.yearteacher.YearTeacher;
import com.church.qt.domain.yearteacher.YearTeacherRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TeacherAppServiceIntegrationTest {

    @Autowired
    private TeacherAppService teacherAppService;

    @Autowired
    private com.church.qt.studentapp.StudentAppService studentAppService;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private YearRepository yearRepository;

    @Autowired
    private YearClassRepository yearClassRepository;

    @Autowired
    private YearClassTeacherRepository yearClassTeacherRepository;

    @Autowired
    private YearClassStudentRepository yearClassStudentRepository;

    @Autowired
    private YearTeacherRepository yearTeacherRepository;

    @Autowired
    private YearStudentRepository yearStudentRepository;

    @Autowired
    private DevotionCheckRepository devotionCheckRepository;

    @Autowired
    private MeetingNoteRepository meetingNoteRepository;

    @Autowired
    private FruitAdjustmentRepository fruitAdjustmentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("활성 연도 운영 명단에서 비활성인 교사는 로그인할 수 없다")
    void login_withInactiveYearTeacher_rejectsAccess() {
        Teacher teacher = saveTeacher("inactive_year_teacher_login", TeacherRole.TEACHER, true, false);
        Year year = saveYear(2027);
        yearTeacherRepository.save(YearTeacher.builder()
                .year(year)
                .teacher(teacher)
                .sortOrder(0)
                .active(false)
                .build());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> teacherAppService.login(new TeacherLoginRequest("inactive_year_teacher_login", "19900101"))
        );

        assertEquals("현재 페이지에 접근할 수 없습니다.", exception.getMessage());
    }

    @Test
    @DisplayName("교사 학생 목록은 권한과 무관하게 연도 전체 학생을 조회하고 담당 반 여부를 함께 반환한다")
    void getStudents_returnsAllYearStudentsWithMyClassFlag() {
        Teacher teacher = saveTeacher("global_teacher", TeacherRole.TEACHER, true, true);
        Year year = saveYear(2026);
        saveYearTeacher(year, teacher);
        YearClass yearClass = saveYearClass(year, "은혜반");

        Student assignedStudent = saveStudent("배정학생");
        Student unassignedStudent = saveStudent("미배정학생");
        saveYearStudent(year, assignedStudent, "4");
        saveYearStudent(year, unassignedStudent, "5");
        saveYearClassStudent(year, yearClass, assignedStudent);
        saveYearClassTeacher(yearClass, teacher);

        List<TeacherStudentListResponse> responses = teacherAppService.getStudents(teacher.getId(), year.getYearValue());

        assertEquals(2, responses.size());
        assertTrue(responses.stream().anyMatch(item -> item.studentName().equals("배정학생")));
        assertTrue(responses.stream().anyMatch(item -> item.studentName().equals("미배정학생")));
        assertTrue(responses.stream().filter(item -> item.studentName().equals("배정학생")).findFirst().orElseThrow().myClassStudent());
        assertFalse(responses.stream().filter(item -> item.studentName().equals("미배정학생")).findFirst().orElseThrow().myClassStudent());
        assertEquals("은혜반", responses.stream().filter(item -> item.studentName().equals("배정학생")).findFirst().orElseThrow().myClassName());
        assertEquals("은혜반", responses.stream().filter(item -> item.studentName().equals("배정학생")).findFirst().orElseThrow().assignedClassName());
    }

    @Test
    @DisplayName("전체 학생 체크 권한이 없는 교사도 연도 전체 학생 목록을 조회할 수 있다")
    void getStudents_withoutGlobalCheckAccess_returnsAllStudents() {
        Teacher teacher = saveTeacher("assigned_teacher", TeacherRole.TEACHER, true, false);
        Year year = saveYear(2027);
        saveYearTeacher(year, teacher);
        YearClass yearClass = saveYearClass(year, "사랑반");

        Student assignedStudent = saveStudent("담당학생");
        Student unassignedStudent = saveStudent("다른학생");
        saveYearStudent(year, assignedStudent, "4");
        saveYearStudent(year, unassignedStudent, "5");
        saveYearClassStudent(year, yearClass, assignedStudent);
        saveYearClassTeacher(yearClass, teacher);

        List<TeacherStudentListResponse> responses = teacherAppService.getStudents(teacher.getId(), year.getYearValue());

        assertEquals(2, responses.size());
        assertTrue(responses.stream().anyMatch(item -> item.studentName().equals("담당학생") && item.myClassStudent()));
        assertTrue(responses.stream().anyMatch(item -> item.studentName().equals("다른학생") && !item.myClassStudent()));
        assertEquals("사랑반", responses.stream().filter(item -> item.studentName().equals("담당학생")).findFirst().orElseThrow().myClassName());
        assertEquals("사랑반", responses.stream().filter(item -> item.studentName().equals("담당학생")).findFirst().orElseThrow().assignedClassName());
    }

    @Test
    @DisplayName("ADMIN 역할만 있는 교사도 연도 전체 학생 목록을 조회하고 담당 반 여부로 구분한다")
    void getStudents_withAdminRoleOnly_returnsAllStudents() {
        Teacher teacher = saveTeacher("admin_teacher_only", TeacherRole.ADMIN, true, false);
        Year year = saveYear(2030);
        saveYearTeacher(year, teacher);
        YearClass yearClass = saveYearClass(year, "충성반");

        Student assignedStudent = saveStudent("관리자담당학생");
        Student unassignedStudent = saveStudent("관리자다른학생");
        saveYearStudent(year, assignedStudent, "4");
        saveYearStudent(year, unassignedStudent, "5");
        saveYearClassStudent(year, yearClass, assignedStudent);
        saveYearClassTeacher(yearClass, teacher);

        List<TeacherStudentListResponse> responses = teacherAppService.getStudents(teacher.getId(), year.getYearValue());

        assertEquals(2, responses.size());
        assertTrue(responses.stream().anyMatch(item -> item.studentName().equals("관리자담당학생") && item.myClassStudent()));
        assertTrue(responses.stream().anyMatch(item -> item.studentName().equals("관리자다른학생") && !item.myClassStudent()));
    }

    @Test
    @DisplayName("전체 학생 체크 권한이 있는 교사는 다른 반 학생의 QT를 체크할 수 있다")
    void updateCheck_withGlobalCheckAccess_allowsQtForUnassignedStudent() {
        Teacher teacher = saveTeacher("check_all_teacher", TeacherRole.TEACHER, true, true);
        Year year = saveYear(2028);
        saveYearTeacher(year, teacher);
        YearClass otherClass = saveYearClass(year, "소망반");

        Student student = saveStudent("전체권한학생");
        saveYearStudent(year, student, "6");
        saveYearClassStudent(year, otherClass, student);

        teacherAppService.updateCheck(
                teacher.getId(),
                new TeacherCheckRequest(student.getId(), year.getYearValue(), LocalDate.of(2028, 3, 15), true, false, 0)
        );

        assertEquals(1L, devotionCheckRepository.countByYearIdAndStudentIdAndQtCheckedTrue(year.getId(), student.getId()));
    }

    @Test
    @DisplayName("전체 학생 체크 권한이 없는 교사는 다른 반 학생의 QT를 체크할 수 없다")
    void updateCheck_withoutGlobalCheckAccess_rejectsUnassignedQt() {
        Teacher teacher = saveTeacher("no_check_all_teacher", TeacherRole.TEACHER, true, false);
        Year year = saveYear(2029);
        saveYearTeacher(year, teacher);
        YearClass otherClass = saveYearClass(year, "진리반");

        Student student = saveStudent("권한없는학생");
        saveYearStudent(year, student, "6");
        saveYearClassStudent(year, otherClass, student);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> teacherAppService.updateCheck(
                        teacher.getId(),
                        new TeacherCheckRequest(student.getId(), year.getYearValue(), LocalDate.of(2029, 3, 16), true, false, 0)
                )
        );

        assertEquals("이 학생의 QT를 체크할 수 없습니다.", exception.getMessage());
        assertFalse(devotionCheckRepository.findByYearIdAndStudentIdAndCheckDate(year.getId(), student.getId(), LocalDate.of(2029, 3, 16)).isPresent());
    }

    @Test
    @DisplayName("전체 학생 체크 권한이 없는 교사도 다른 반 학생의 태도는 체크할 수 있다")
    void updateCheck_withoutGlobalCheckAccess_allowsAttitudeForUnassignedStudent() {
        Teacher teacher = saveTeacher("attitude_teacher", TeacherRole.TEACHER, true, false);
        Year year = saveYear(2033);
        saveYearTeacher(year, teacher);
        YearClass otherClass = saveYearClass(year, "화평반");

        Student student = saveStudent("태도학생");
        saveYearStudent(year, student, "4");
        saveYearClassStudent(year, otherClass, student);

        teacherAppService.updateCheck(
                teacher.getId(),
                new TeacherCheckRequest(student.getId(), year.getYearValue(), LocalDate.of(2033, 3, 12), false, true, 0)
        );

        assertEquals(1L, devotionCheckRepository.countByYearIdAndStudentIdAndAttitudeCheckedTrue(year.getId(), student.getId()));
    }

    @Test
    @DisplayName("다른 반 학생은 태도만 체크할 수 있다")
    void updateCheck_withGlobalCheckAccess_allowsAttitudeOnlyForUnassignedStudent() {
        Teacher teacher = saveTeacher("attitude_only_teacher", TeacherRole.TEACHER, true, true);
        Year year = saveYear(2031);
        saveYearTeacher(year, teacher);
        YearClass otherClass = saveYearClass(year, "믿음반");

        Student student = saveStudent("태도전용학생");
        saveYearStudent(year, student, "5");
        saveYearClassStudent(year, otherClass, student);

        teacherAppService.updateCheck(
                teacher.getId(),
                new TeacherCheckRequest(student.getId(), year.getYearValue(), LocalDate.of(2031, 3, 10), false, true, 0)
        );

        assertEquals(1L, devotionCheckRepository.countByYearIdAndStudentIdAndAttitudeCheckedTrue(year.getId(), student.getId()));
        assertEquals(0L, devotionCheckRepository.countByYearIdAndStudentIdAndQtCheckedTrue(year.getId(), student.getId()));
        assertEquals(0L, devotionCheckRepository.sumNoteCountByYearIdAndStudentId(year.getId(), student.getId()));
    }

    @Test
    @DisplayName("전체 학생 체크 권한이 있는 교사는 다른 반 학생의 노트 체크는 할 수 없다")
    void updateCheck_withGlobalCheckAccess_rejectsNoteForUnassignedStudent() {
        Teacher teacher = saveTeacher("reject_qt_note_teacher", TeacherRole.TEACHER, true, true);
        Year year = saveYear(2032);
        saveYearTeacher(year, teacher);
        YearClass otherClass = saveYearClass(year, "평안반");

        Student student = saveStudent("제한학생");
        saveYearStudent(year, student, "6");
        saveYearClassStudent(year, otherClass, student);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> teacherAppService.updateCheck(
                        teacher.getId(),
                        new TeacherCheckRequest(student.getId(), year.getYearValue(), LocalDate.of(2032, 3, 11), false, true, 1)
                )
        );

        assertEquals("이 학생의 노트를 체크할 수 없습니다.", exception.getMessage());
        assertFalse(devotionCheckRepository.findByYearIdAndStudentIdAndCheckDate(year.getId(), student.getId(), LocalDate.of(2032, 3, 11)).isPresent());
    }

    @Test
    @DisplayName("ADMIN 역할은 다른 반 학생도 QT와 노트를 모두 체크할 수 있다")
    void updateCheck_withAdminRole_allowsFullCheckForUnassignedStudent() {
        Teacher teacher = saveTeacher("admin_full_teacher", TeacherRole.ADMIN, true, false);
        Year year = saveYear(2034);
        saveYearTeacher(year, teacher);
        YearClass otherClass = saveYearClass(year, "기쁨반");

        Student student = saveStudent("관리자전체학생");
        saveYearStudent(year, student, "6");
        saveYearClassStudent(year, otherClass, student);

        teacherAppService.updateCheck(
                teacher.getId(),
                new TeacherCheckRequest(student.getId(), year.getYearValue(), LocalDate.of(2034, 3, 13), true, true, 3)
        );

        DevotionCheck check = devotionCheckRepository.findByYearIdAndStudentIdAndCheckDate(year.getId(), student.getId(), LocalDate.of(2034, 3, 13)).orElseThrow();
        assertTrue(Boolean.TRUE.equals(check.getQtChecked()));
        assertTrue(Boolean.TRUE.equals(check.getAttitudeChecked()));
        assertEquals(3, check.getNoteCount());
    }

    @Test
    @DisplayName("교사는 담당 반이 아닌 학생의 열매도 차감할 수 있다")
    void createFruitAdjustment_allowsUnassignedStudent() {
        Teacher teacher = saveTeacher("fruit_adjustment_teacher", TeacherRole.TEACHER, true, false);
        Year year = saveYear(2035);
        saveYearTeacher(year, teacher);
        YearClass otherClass = saveYearClass(year, "열매다른반");
        Student student = saveStudent("열매차감학생");
        saveYearStudent(year, student, "6");
        saveYearClassStudent(year, otherClass, student);

        teacherAppService.createFruitAdjustment(
                teacher.getId(),
                new CreateFruitAdjustmentRequest(student.getId(), year.getYearValue(), -1, LocalDate.of(2035, 3, 14), "사유")
        );

        assertEquals(-1L, fruitAdjustmentRepository.sumAmount(
                year.getId(), student.getId(), com.church.qt.domain.fruit.FruitType.TOTAL,
                LocalDate.of(2035, 1, 1), LocalDate.of(2035, 12, 31)
        ));

        TeacherFruitAdjustmentResponse adjustment = teacherAppService.getFruitAdjustments(teacher.getId(), year.getYearValue())
                .stream()
                .findFirst()
                .orElseThrow();
        assertEquals("열매차감학생", adjustment.studentName());
        assertEquals(-1, adjustment.amount());
        assertEquals("사유", adjustment.reason());
        assertEquals("fruit_adjustment_teacher_name", adjustment.adjustedBy());
    }

    @Test
    @DisplayName("교사는 태도 열매를 추가하고 추가·차감 이력을 함께 조회할 수 있다")
    void createAttitudeAddition_andGetFruitHistory() {
        Teacher teacher = saveTeacher("fruit_history_teacher", TeacherRole.TEACHER, true, false);
        Year year = saveYear(2036);
        saveYearTeacher(year, teacher);
        YearClass yearClass = saveYearClass(year, "열매이력반");
        Student student = saveStudent("열매이력학생");
        saveYearStudent(year, student, "6");
        saveYearClassStudent(year, yearClass, student);

        teacherAppService.createFruitAdjustment(teacher.getId(),
                new CreateFruitAdjustmentRequest(student.getId(), year.getYearValue(), 3, LocalDate.of(2036, 3, 14), "칭찬"));
        teacherAppService.createFruitAdjustment(teacher.getId(),
                new CreateFruitAdjustmentRequest(student.getId(), year.getYearValue(), -1, LocalDate.of(2036, 3, 15), "차감 사유"));

        assertEquals(3L, fruitAdjustmentRepository.sumAmount(
                year.getId(), student.getId(), com.church.qt.domain.fruit.FruitType.ATTITUDE,
                LocalDate.of(2036, 1, 1), LocalDate.of(2036, 12, 31)
        ));
        List<TeacherFruitAdjustmentResponse> history = teacherAppService.getFruitAdjustments(teacher.getId(), year.getYearValue());
        assertEquals(2, history.size());
        assertTrue(history.stream().anyMatch(item -> "ATTITUDE".equals(item.type()) && item.amount() == 3 && "칭찬".equals(item.reason())));
        assertTrue(history.stream().anyMatch(item -> "TOTAL".equals(item.type()) && item.amount() == -1 && "차감 사유".equals(item.reason())));
    }

    @Test
    @DisplayName("교사는 회의록을 작성하고 목록 및 상세 조회할 수 있다")
    void meetingNote_createAndRead_success() {
        Teacher teacher = saveTeacher("meeting_teacher", TeacherRole.TEACHER, true, false);

        TeacherMeetingNoteDetailResponse created = teacherAppService.createMeetingNote(
                teacher.getId(),
                new CreateTeacherMeetingNoteRequest("주일 회의", "# 안건\n- 학생 심방\n- 반 운영")
        );

        assertEquals("주일 회의", created.title());
        assertTrue(created.noteId() != null && created.noteId() > 0);

        List<TeacherMeetingNoteListItemResponse> items = teacherAppService.getMeetingNotes(teacher.getId());

        assertEquals(1, items.size());
        assertEquals(created.noteId(), items.get(0).noteId());
        assertEquals("meeting_teacher_name", items.get(0).authorName());
        assertTrue(items.get(0).preview().contains("안건"));

        TeacherMeetingNoteDetailResponse detail = teacherAppService.getMeetingNote(teacher.getId(), created.noteId());
        assertEquals("# 안건\n- 학생 심방\n- 반 운영", detail.content());
        assertTrue(detail.canEdit());
        assertTrue(detail.canDelete());
    }

    @Test
    @DisplayName("회의록 작성 시 제목과 내용은 필수다")
    void meetingNote_create_requiresTitleAndContent() {
        Teacher teacher = saveTeacher("meeting_teacher_required", TeacherRole.TEACHER, true, false);

        IllegalArgumentException titleException = assertThrows(
                IllegalArgumentException.class,
                () -> teacherAppService.createMeetingNote(
                        teacher.getId(),
                        new CreateTeacherMeetingNoteRequest(" ", "내용")
                )
        );
        assertEquals("제목을 입력하세요.", titleException.getMessage());

        IllegalArgumentException contentException = assertThrows(
                IllegalArgumentException.class,
                () -> teacherAppService.createMeetingNote(
                        teacher.getId(),
                        new CreateTeacherMeetingNoteRequest("제목", " ")
                )
        );
        assertEquals("내용을 입력하세요.", contentException.getMessage());
        assertEquals(0, meetingNoteRepository.count());
    }

    @Test
    @DisplayName("회의록 작성자와 전도사는 회의록을 수정할 수 있다")
    void meetingNote_update_allowedForAuthorAndPastor() {
        Teacher author = saveTeacher("meeting_author", TeacherRole.TEACHER, true, false);
        Teacher pastor = saveTeacher("meeting_pastor", TeacherRole.PASTOR, true, false);

        TeacherMeetingNoteDetailResponse created = teacherAppService.createMeetingNote(
                author.getId(),
                new CreateTeacherMeetingNoteRequest("원본 제목", "원본 내용")
        );

        TeacherMeetingNoteDetailResponse updatedByAuthor = teacherAppService.updateMeetingNote(
                author.getId(),
                created.noteId(),
                new CreateTeacherMeetingNoteRequest("작성자 수정", "작성자 내용")
        );
        assertEquals("작성자 수정", updatedByAuthor.title());
        assertEquals("작성자 내용", updatedByAuthor.content());

        TeacherMeetingNoteDetailResponse updatedByPastor = teacherAppService.updateMeetingNote(
                pastor.getId(),
                created.noteId(),
                new CreateTeacherMeetingNoteRequest("전도사 수정", "전도사 내용")
        );
        assertEquals("전도사 수정", updatedByPastor.title());
        assertEquals("전도사 내용", updatedByPastor.content());
        assertTrue(updatedByPastor.canEdit());
        assertTrue(updatedByPastor.canDelete());
    }

    @Test
    @DisplayName("회의록은 작성자와 전도사가 아니면 수정하거나 삭제할 수 없다")
    void meetingNote_manage_deniedForNonAuthorNonPastor() {
        Teacher author = saveTeacher("meeting_owner", TeacherRole.TEACHER, true, false);
        Teacher otherTeacher = saveTeacher("meeting_other", TeacherRole.TEACHER, true, false);
        Teacher director = saveTeacher("meeting_director", TeacherRole.DIRECTOR, true, false);

        TeacherMeetingNoteDetailResponse created = teacherAppService.createMeetingNote(
                author.getId(),
                new CreateTeacherMeetingNoteRequest("제목", "내용")
        );

        IllegalArgumentException updateException = assertThrows(
                IllegalArgumentException.class,
                () -> teacherAppService.updateMeetingNote(
                        otherTeacher.getId(),
                        created.noteId(),
                        new CreateTeacherMeetingNoteRequest("수정 시도", "수정 내용")
                )
        );
        assertEquals("이 회의록을 수정하거나 삭제할 수 없습니다.", updateException.getMessage());

        IllegalArgumentException deleteException = assertThrows(
                IllegalArgumentException.class,
                () -> teacherAppService.deleteMeetingNote(director.getId(), created.noteId())
        );
        assertEquals("이 회의록을 수정하거나 삭제할 수 없습니다.", deleteException.getMessage());

        TeacherMeetingNoteDetailResponse detail = teacherAppService.getMeetingNote(otherTeacher.getId(), created.noteId());
        assertFalse(detail.canEdit());
        assertFalse(detail.canDelete());
    }

    @Test
    @DisplayName("회의록 작성자와 전도사는 회의록을 삭제할 수 있다")
    void meetingNote_delete_allowedForAuthorAndPastor() {
        Teacher author = saveTeacher("meeting_delete_author", TeacherRole.TEACHER, true, false);
        Teacher pastor = saveTeacher("meeting_delete_pastor", TeacherRole.PASTOR, true, false);

        TeacherMeetingNoteDetailResponse createdByAuthor = teacherAppService.createMeetingNote(
                author.getId(),
                new CreateTeacherMeetingNoteRequest("삭제 대상 1", "내용")
        );
        TeacherMeetingNoteDetailResponse createdByPastorTarget = teacherAppService.createMeetingNote(
                author.getId(),
                new CreateTeacherMeetingNoteRequest("삭제 대상 2", "내용")
        );

        teacherAppService.deleteMeetingNote(author.getId(), createdByAuthor.noteId());
        assertFalse(meetingNoteRepository.findById(createdByAuthor.noteId()).isPresent());

        teacherAppService.deleteMeetingNote(pastor.getId(), createdByPastorTarget.noteId());
        assertFalse(meetingNoteRepository.findById(createdByPastorTarget.noteId()).isPresent());
    }

    @Test
    @DisplayName("학생 목록은 초기화 당일부터 체크와 추가·차감을 집계한다")
    void getStudents_countsFromResetDateIncludingAdjustments() {
        Teacher teacher = saveTeacher("reset_counts_teacher", TeacherRole.TEACHER, true, true);
        Year year = saveYear(2035);
        Student student = saveStudent("초기화학생");
        Student emptyStudent = saveStudent("기록없는학생");
        saveYearStudent(year, student, "4");
        saveYearStudent(year, emptyStudent, "4");
        LocalDate reset = LocalDate.of(2035, 5, 10);
        for (LocalDate date : List.of(reset.minusDays(1), reset, reset.plusDays(1))) {
            devotionCheckRepository.save(DevotionCheck.builder().year(year).student(student)
                    .checkDate(date).qtChecked(true).attitudeCount(2).noteCount(3)
                    .checkedByTeacher(teacher).build());
            fruitAdjustmentRepository.save(com.church.qt.domain.fruit.FruitAdjustment.builder()
                    .year(year).student(student).adjustmentDate(date)
                    .fruitType(com.church.qt.domain.fruit.FruitType.ATTITUDE).amount(4)
                    .adjustedByTeacher(teacher).build());
            fruitAdjustmentRepository.save(com.church.qt.domain.fruit.FruitAdjustment.builder()
                    .year(year).student(student).adjustmentDate(date)
                    .fruitType(com.church.qt.domain.fruit.FruitType.TOTAL).amount(-1)
                    .adjustedByTeacher(teacher).build());
        }
        assertEquals(27, teacherAppService.getStudents(teacher.getId(), 2035).stream()
                .filter(item -> item.studentId().equals(student.getId())).findFirst().orElseThrow().totalCount());
        year.resetFruitCounts(reset);
        List<TeacherStudentListResponse> responses = teacherAppService.getStudents(teacher.getId(), 2035);
        TeacherStudentListResponse result = responses.stream()
                .filter(item -> item.studentId().equals(student.getId())).findFirst().orElseThrow();
        assertEquals(2, result.qtCount());
        assertEquals(12, result.attitudeCount());
        assertEquals(6, result.noteCount());
        assertEquals(-2, result.deductionCount());
        assertEquals(18, result.totalCount());
        var calendar = studentAppService.getStudentCalendar(student.getId(), 2035, 5, null, null);
        assertEquals(reset.toString(), calendar.summaryFrom());
        assertEquals(result.totalCount(), calendar.summary().totalCount());
        var previousRound = studentAppService.getStudentCalendar(student.getId(), 2035, 5,
                LocalDate.of(2035, 1, 1), reset.minusDays(1));
        assertEquals(9, previousRound.summary().totalCount());
        assertEquals(0, responses.stream().filter(item -> item.studentId().equals(emptyStudent.getId()))
                .findFirst().orElseThrow().totalCount());
    }

    @Test
    @DisplayName("열매 이력은 활성 학생만 날짜와 ID 역순으로 나누고 교사에게는 선택 연도만 표시한다")
    void fruitHistoryPages(@Autowired AdminService adminService) {
        Teacher admin = saveTeacher("page_admin", TeacherRole.ADMIN, true, true);
        Teacher teacher = saveTeacher("page_teacher", TeacherRole.TEACHER, true, true);
        Year year = saveYear(2040);
        Year previous = saveYear(2039);
        Student student = saveStudent("이력학생");
        Student hidden = saveStudent("미배정학생");
        saveYearStudent(year, student, "3");
        saveYearStudent(previous, student, "2");
        saveYearTeacher(year, teacher);
        for (int i = 0; i < 13; i++) {
            Year target = i == 11 ? previous : year;
            fruitAdjustmentRepository.save(FruitAdjustment.builder()
                    .year(target).student(i == 12 ? hidden : student).adjustedByTeacher(teacher)
                    .adjustmentDate(LocalDate.of(target.getYearValue(), 1, 1))
                    .fruitType(FruitType.TOTAL).amount(-1).reason("기록" + i).build());
        }

        var first = FruitAdjustmentPage.request(1);
        var second = FruitAdjustmentPage.request(2);
        var page = FruitAdjustmentPage.from(teacherAppService.getFruitAdjustments(teacher.getId(), 2040, first));
        assertEquals(10, page.items().size());
        assertEquals(11, page.totalCount());
        assertEquals(2, page.totalPages());
        assertEquals("기록10", page.items().getFirst().reason());
        var last = teacherAppService.getFruitAdjustments(teacher.getId(), 2040, second);
        assertEquals(1, last.getNumberOfElements());
        assertEquals("기록0", last.getContent().getFirst().reason());
        var allYears = adminService.getFruitAdjustments(admin.getId(), second);
        assertEquals(12, allYears.getTotalElements());
        assertEquals("기록11", allYears.getContent().getLast().reason());
        assertThrows(IllegalArgumentException.class, () -> FruitAdjustmentPage.request(0));
        adminService.cancelFruitAdjustment(admin.getId(), last.getContent().getFirst().id());
        assertEquals(1, teacherAppService.getFruitAdjustments(teacher.getId(), 2040, first).getTotalPages());
    }

    @Test
    @DisplayName("열매 페이지 API는 권한을 확인하고 빈 목록과 기존 배열 응답을 지원한다")
    void fruitPageEndpoints(@Autowired WebApplicationContext context) throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        saveTeacher("page_api_admin", TeacherRole.ADMIN, true, true);
        saveTeacher("page_api_teacher", TeacherRole.TEACHER, true, true);
        saveYear(2041);
        String admin = "Bearer " + teacherAppService.login(new TeacherLoginRequest("page_api_admin", "19900101")).accessToken();
        String teacher = "Bearer " + teacherAppService.login(new TeacherLoginRequest("page_api_teacher", "19900101")).accessToken();
        String adminPath = "/api/admin/fruit-adjustments";
        String teacherPath = "/api/teacher/fruit-adjustments";
        mvc.perform(get(adminPath + "/page").header("Authorization", admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalCount").value(0));
        mvc.perform(get(adminPath + "/page").header("Authorization", teacher))
                .andExpect(status().isBadRequest());
        mvc.perform(get(teacherPath + "/page?year=2041").header("Authorization", teacher))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.page").value(1)).andExpect(jsonPath("$.totalPages").value(1));
        mvc.perform(get(teacherPath + "?year=2041").header("Authorization", teacher))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(get("/app/teacher/fruit-adjustments?year=2041&page=2"))
                .andExpect(forwardedUrl("/app.html"));
    }

    private Teacher saveTeacher(String loginId, TeacherRole role, boolean active, boolean canCheckAllStudents) {
        return teacherRepository.save(Teacher.builder()
                .loginId(loginId)
                .passwordHash(passwordEncoder.encode("19900101"))
                .teacherName(loginId + "_name")
                .contactNumber("010-0000-0000")
                .role(role)
                .active(active)
                .canCheckAllStudents(canCheckAllStudents)
                .build());
    }

    private Student saveStudent(String name) {
        return studentRepository.save(Student.builder()
                .studentName(name)
                .contactNumber("010-1111-1111")
                .active(true)
                .build());
    }

    private Year saveYear(int yearValue) {
        return yearRepository.save(Year.builder()
                .yearValue(yearValue)
                .openToStudents(true)
                .openToTeachers(true)
                .active(true)
                .build());
    }

    private void saveYearTeacher(Year year, Teacher teacher) {
        yearTeacherRepository.save(YearTeacher.builder()
                .year(year)
                .teacher(teacher)
                .sortOrder(0)
                .active(true)
                .build());
    }

    private YearClass saveYearClass(Year year, String className) {
        return yearClassRepository.save(YearClass.builder()
                .year(year)
                .className(className)
                .sortOrder(1)
                .active(true)
                .build());
    }

    private void saveYearClassTeacher(YearClass yearClass, Teacher teacher) {
        yearClassTeacherRepository.save(YearClassTeacher.builder()
                .yearClass(yearClass)
                .teacher(teacher)
                .assignmentRole("HOMEROOM")
                .build());
    }

    private void saveYearStudent(Year year, Student student, String schoolGrade) {
        yearStudentRepository.save(YearStudent.builder()
                .year(year)
                .student(student)
                .schoolGrade(schoolGrade)
                .sortOrder(0)
                .active(true)
                .build());
    }

    private void saveYearClassStudent(Year year, YearClass yearClass, Student student) {
        yearClassStudentRepository.save(YearClassStudent.builder()
                .year(year)
                .yearClass(yearClass)
                .student(student)
                .build());
    }
}
