package com.church.qt.admin;

import java.time.LocalDate;

public record FruitRoundResponse(int roundNumber, LocalDate from, LocalDate to, boolean current) {
}
