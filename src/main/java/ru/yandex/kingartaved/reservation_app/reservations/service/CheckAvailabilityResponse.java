package ru.yandex.kingartaved.reservation_app.reservations.service;

import ru.yandex.kingartaved.reservation_app.reservations.data.constant.AvailabilityStatusEnum;

public record CheckAvailabilityResponse(
        String message,
        AvailabilityStatusEnum status
) {
}
