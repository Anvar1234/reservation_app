package ru.yandex.kingartaved.reservation_app.reservations.service;

public record ReservationSearchFilter(
        Long roomId,
        Long userId,
        Integer pageSize,
        Integer pageNumber
) {
}
