package com.church.qt.domain.fruit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public record FruitAdjustmentPage<T>(List<T> items, int page, int totalPages, long totalCount) {
    public static PageRequest request(int page) {
        if (page < 1) throw new IllegalArgumentException("페이지는 1 이상이어야 합니다.");
        return PageRequest.of(page - 1, 10);
    }

    public static <T> FruitAdjustmentPage<T> from(Page<T> result) {
        return new FruitAdjustmentPage<>(result.getContent(), result.getNumber() + 1,
                Math.max(1, result.getTotalPages()), result.getTotalElements());
    }
}
