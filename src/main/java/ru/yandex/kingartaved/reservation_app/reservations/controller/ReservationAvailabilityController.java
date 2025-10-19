package ru.yandex.kingartaved.reservation_app.reservations.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.kingartaved.reservation_app.reservations.data.constant.AvailabilityStatusEnum;
import ru.yandex.kingartaved.reservation_app.reservations.service.CheckAvailabilityRequest;
import ru.yandex.kingartaved.reservation_app.reservations.service.CheckAvailabilityResponse;
import ru.yandex.kingartaved.reservation_app.reservations.service.ReservationAvailabilityService;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/reservations/availability")
public class ReservationAvailabilityController {

    public static final Logger logger = LoggerFactory.getLogger(ReservationAvailabilityController.class);
    private final ReservationAvailabilityService availabilityService;

    @PostMapping("/check")
    public ResponseEntity<CheckAvailabilityResponse> checkAvailability(
            @RequestBody
            @Valid CheckAvailabilityRequest request
    ) {
        logger.info("Вызван метод checkAvailability: request={}", request);

        boolean isAvailable = availabilityService.isReservationAvailable(
                request.roomId(),
                request.startDate(),
                request.endDate()
        );

        String message = isAvailable
                ? "Бронь доступна"
                : "Бронь не доступна";

        AvailabilityStatusEnum status = isAvailable
                ? AvailabilityStatusEnum.AVAILABLE
                : AvailabilityStatusEnum.RESERVED;

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new CheckAvailabilityResponse(
                        message,
                        status
                ));
    }
}

