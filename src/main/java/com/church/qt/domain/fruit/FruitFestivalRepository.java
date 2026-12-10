package com.church.qt.domain.fruit;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FruitFestivalRepository extends JpaRepository<FruitFestival, Long> {
    List<FruitFestival> findByYearIdOrderByFestivalDateAsc(Long yearId);

    boolean existsByYearIdAndFestivalDate(Long yearId, LocalDate festivalDate);

    Optional<FruitFestival> findByYearIdAndFestivalDate(Long yearId, LocalDate festivalDate);
}
