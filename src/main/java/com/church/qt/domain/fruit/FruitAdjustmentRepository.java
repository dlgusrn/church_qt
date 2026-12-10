package com.church.qt.domain.fruit;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FruitAdjustmentRepository extends JpaRepository<FruitAdjustment, Long> {
    @Query("select coalesce(sum(f.amount), 0L) from FruitAdjustment f where f.year.id = :yearId and f.student.id = :studentId and f.fruitType = :type and f.adjustmentDate between :from and :to")
    long sumAmount(
            @Param("yearId") Long yearId,
            @Param("studentId") Long studentId,
            @Param("type") FruitType type,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );

    @Query("select f from FruitAdjustment f join fetch f.student join fetch f.adjustedByTeacher where f.year.id = :yearId and f.fruitType = 'TOTAL' order by f.adjustmentDate desc, f.id desc")
    List<FruitAdjustment> findTotalAdjustmentsByYearId(@Param("yearId") Long yearId);

    @Query("select f from FruitAdjustment f join fetch f.student join fetch f.adjustedByTeacher where f.year.id = :yearId order by f.adjustmentDate desc, f.id desc")
    List<FruitAdjustment> findAdjustmentsByYearId(@Param("yearId") Long yearId);

    List<FruitAdjustment> findByYearIdAndStudentIdAndFruitTypeAndAdjustmentDateBetweenOrderByAdjustmentDateAsc(
            Long yearId,
            Long studentId,
            FruitType fruitType,
            LocalDate from,
            LocalDate to
    );

    @EntityGraph(attributePaths = {"student", "adjustedByTeacher"})
    @Query("""
            select f from FruitAdjustment f
            where (:yearId is null or f.year.id = :yearId)
              and f.student.active = true
              and exists (
                  select ys.id from YearStudent ys
                  where ys.year = f.year and ys.student = f.student and ys.active = true
              )
            order by f.adjustmentDate desc, f.id desc
            """)
    Page<FruitAdjustment> findVisibleAdjustments(@Param("yearId") Long yearId, Pageable pageable);
}
