package com.church.qt.domain.fruit;

import com.church.qt.common.BaseTimeEntity;
import com.church.qt.domain.year.Year;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(
    name = "fruit_festivals",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_fruit_festivals_year_date",
        columnNames = {"year_id", "festival_date"}
    )
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FruitFestival extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "year_id", nullable = false)
    private Year year;

    @Column(name = "festival_date", nullable = false)
    private LocalDate festivalDate;

    @Builder
    public FruitFestival(Year year, LocalDate festivalDate) {
        this.year = year;
        this.festivalDate = festivalDate;
    }
}
