package com.church.qt.admin;

public record FruitRoundStudentResponse(
        Long studentId,
        String studentName,
        long qtCount,
        long noteCount,
        long attitudeCount,
        long deductionCount,
        long totalCount
) {
}
