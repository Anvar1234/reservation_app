package ru.yandex.kingartaved.reservation_app.data.model;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import ru.yandex.kingartaved.reservation_app.data.constant.ReservationStatusEnum;

import java.time.LocalDate;

//Прописываем правила валидации входящего в методы объекта
public record Reservation(
        @Null
        Long id,
        @NotNull
        Long userId,
        @NotNull
        Long roomId,
        @FutureOrPresent
        @NotNull
        LocalDate startDate,
        @FutureOrPresent
        @NotNull
        LocalDate endDate,
        //status при создании null, но при обновлении - не должен быть null, поэтому
        // валидацию будем проводить в бизнес-логике.
        ReservationStatusEnum status
) {
}
