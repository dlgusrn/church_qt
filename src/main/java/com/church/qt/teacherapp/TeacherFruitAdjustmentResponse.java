package com.church.qt.teacherapp;

import com.church.qt.domain.fruit.FruitAdjustment;
import java.time.LocalDate;

public record TeacherFruitAdjustmentResponse(
        Long id,
        String studentName,
        String type,
        int amount,
        LocalDate date,
        String reason,
        String adjustedBy
) {
    public static TeacherFruitAdjustmentResponse from(FruitAdjustment item) {
        return new TeacherFruitAdjustmentResponse(
                item.getId(),
                item.getStudent().getStudentName(),
                item.getFruitType().name(),
                item.getAmount(),
                item.getAdjustmentDate(),
                item.getReason(),
                item.getAdjustedByTeacher().getTeacherName()
        );
    }
}
