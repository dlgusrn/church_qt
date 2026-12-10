package com.church.qt.admin;

import com.church.qt.domain.fruit.FruitFestival;
import java.time.LocalDate;

public record FruitFestivalResponse(Long id, LocalDate festivalDate) {
    public static FruitFestivalResponse from(FruitFestival festival) {
        return new FruitFestivalResponse(festival.getId(), festival.getFestivalDate());
    }
}
