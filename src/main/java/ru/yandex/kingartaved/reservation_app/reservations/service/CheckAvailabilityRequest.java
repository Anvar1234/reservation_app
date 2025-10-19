package ru.yandex.kingartaved.reservation_app.reservations.service;

import jakarta.validation.constraints.NotNull;
import org.aspectj.weaver.ast.Not;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;

public record CheckAvailabilityRequest(
        @NotNull
        Long roomId,
        @NotNull
        LocalDate startDate,
        @NotNull
        LocalDate endDate
) {
}
