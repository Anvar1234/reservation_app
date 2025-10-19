package ru.yandex.kingartaved.reservation_app.reservations.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.yandex.kingartaved.reservation_app.reservations.data.constant.ReservationStatusEnum;
import ru.yandex.kingartaved.reservation_app.reservations.data.repository.ReservationRepository;

import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
@Service
public class ReservationAvailabilityService {

    private final ReservationRepository repository;

    public static final Logger logger = LoggerFactory.getLogger(ReservationAvailabilityService.class);

    public boolean isReservationAvailable(
            Long roomId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("Дата старта должна быть минимум на 1 день раньше даты окончания");
        }

        List<Long> conflictingReservationIds = repository.findConflictReservationIds(
                roomId,
                startDate,
                endDate,
                ReservationStatusEnum.APPROVED
        );

        if (conflictingReservationIds.isEmpty()) {
            return true;
        }
        logger.info("Найдены конфликтующие брони с id: {}", conflictingReservationIds);
        return false;
    }
}
