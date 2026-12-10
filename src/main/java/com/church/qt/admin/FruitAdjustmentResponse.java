package com.church.qt.admin;

import com.church.qt.domain.fruit.FruitAdjustment;
import java.time.LocalDate;

public record FruitAdjustmentResponse(
        Long id,
        String studentName,
        String type,
        int amount,
        LocalDate date,
        String reason,
        String adjustedBy
) {
    public static FruitAdjustmentResponse from(FruitAdjustment item) {
        return new FruitAdjustmentResponse(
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
