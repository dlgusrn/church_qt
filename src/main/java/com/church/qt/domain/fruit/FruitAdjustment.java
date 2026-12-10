package com.church.qt.domain.fruit;

import com.church.qt.common.BaseTimeEntity;
import com.church.qt.domain.student.Student;
import com.church.qt.domain.teacher.Teacher;
import com.church.qt.domain.year.Year;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "fruit_adjustments")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FruitAdjustment extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "year_id", nullable = false)
    private Year year;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Enumerated(EnumType.STRING)
    @Column(name = "fruit_type", nullable = false, length = 20)
    private FruitType fruitType;

    @Column(name = "amount", nullable = false)
    private Integer amount;

    @Column(name = "adjustment_date", nullable = false)
    private LocalDate adjustmentDate;

    @Column(name = "reason", length = 500)
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "adjusted_by_teacher_id", nullable = false)
    private Teacher adjustedByTeacher;

    @Builder
    public FruitAdjustment(
            Year year,
            Student student,
            FruitType fruitType,
            Integer amount,
            LocalDate adjustmentDate,
            String reason,
            Teacher adjustedByTeacher
    ) {
        this.year = year;
        this.student = student;
        this.fruitType = fruitType;
        this.amount = amount;
        this.adjustmentDate = adjustmentDate;
        this.reason = reason;
        this.adjustedByTeacher = adjustedByTeacher;
    }
}
