package com.church.qt.domain.fruit;

import com.church.qt.common.BaseTimeEntity;
import com.church.qt.domain.teacher.Teacher;
import com.church.qt.domain.year.Year;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(
    name = "fruit_resets",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_fruit_resets_year_date",
        columnNames = {"year_id", "reset_date"}
    )
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FruitReset extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "year_id", nullable = false)
    private Year year;

    @Column(name = "reset_date", nullable = false)
    private LocalDate resetDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reset_by_teacher_id", nullable = false)
    private Teacher resetByTeacher;

    @Builder
    public FruitReset(Year year, LocalDate resetDate, Teacher resetByTeacher) {
        this.year = year;
        this.resetDate = resetDate;
        this.resetByTeacher = resetByTeacher;
    }
}
