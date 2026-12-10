package com.church.qt.teacherapp;

import java.time.LocalDate;

public record CreateFruitAdjustmentRequest(
        Long studentId,
        Integer year,
        int amount,
        LocalDate date,
        String reason
) {
}
