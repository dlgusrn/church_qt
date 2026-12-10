package com.church.qt.domain.fruit;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FruitResetRepository extends JpaRepository<FruitReset, Long> {
    List<FruitReset> findByYearIdOrderByResetDateAsc(Long yearId);

    boolean existsByYearIdAndResetDate(Long yearId, LocalDate resetDate);

    List<FruitReset> findAllByOrderByResetDateAsc();

    boolean existsByResetDate(LocalDate resetDate);
}
