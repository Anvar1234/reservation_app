package ru.yandex.kingartaved.reservation_app.reservations.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ru.yandex.kingartaved.reservation_app.config.AppConfig;
import ru.yandex.kingartaved.reservation_app.reservations.data.constant.ReservationStatusEnum;
import ru.yandex.kingartaved.reservation_app.reservations.data.mapper.ReservationMapper;
import ru.yandex.kingartaved.reservation_app.reservations.data.model.Reservation;
import ru.yandex.kingartaved.reservation_app.reservations.data.model.ReservationEntity;
import ru.yandex.kingartaved.reservation_app.reservations.data.repository.ReservationRepository;

import java.util.List;

@RequiredArgsConstructor
@Service
public class ReservationService {

    private final static Logger logger = LoggerFactory.getLogger(ReservationService.class);
    private final ReservationRepository repository;
    private final ReservationMapper mapper;
    private final ReservationAvailabilityService availabilityService;

//    public ReservationService(
//            ReservationRepository repository,
//            ReservationMap mapper
//    ) {
//        this.repository = repository;
//        this.mapper = mapper;
//    }

    public Reservation getReservationById(Long id) {
        ReservationEntity entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Бронь с id = " + id + " не найдена"
                ));
        return mapper.toDomain(entity);
    }

    public List<Reservation> searchAllByFilter(
            ReservationSearchFilter filter
    ) {
        int pageSize = filter.pageSize() != null ?
                filter.pageSize() : AppConfig.DEFAULT_PAGE_SIZE;

        int pageNumber = filter.pageNumber() != null ?
                filter.pageNumber() : AppConfig.DEFAULT_PAGE_NUMBER;

        Pageable pageable = Pageable
                .ofSize(pageSize)
                .withPage(pageNumber);

        List<ReservationEntity> allEntities = repository.searchAllByFilter(
                filter.roomId(),
                filter.userId(),
                pageable
        );

        return allEntities.stream()
                .map(mapper::toDomain)
                .toList();
    }

    public Reservation createReservation(
            Reservation reservationToCreate
    ) {
        if (reservationToCreate.status() != null) {
            throw new IllegalArgumentException("status должен быть пуст");
        }

        if (!reservationToCreate.endDate().isAfter(reservationToCreate.startDate())) {
            throw new IllegalArgumentException("Дата старта должна быть минимум на 1 день раньше даты окончания");
        }

        var entityToSave = mapper.toEntity(reservationToCreate);
        entityToSave.setStatus(ReservationStatusEnum.PENDING);

        ReservationEntity savedEntity = repository.save(entityToSave);
        return mapper.toDomain(savedEntity);
    }

    public Reservation updateReservation(
            Long id,
            Reservation reservationToUpdate
    ) {
        ReservationEntity reservationEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Бронь с id = " + id + " не найдена"));

        if (reservationEntity.getStatus() != ReservationStatusEnum.PENDING) {
            throw new IllegalStateException("Нельзя изменить бронь с id = " + id + ": статус = " + reservationEntity.getStatus());
        }
        if (!reservationToUpdate.endDate().isAfter(reservationToUpdate.startDate())) {
            throw new IllegalArgumentException("Дата старта должна быть минимум на 1 день раньше даты окончания");
        }

        ReservationEntity reservationToSave = mapper.toEntity(reservationToUpdate);
        reservationToSave.setId(reservationEntity.getId());
        reservationToSave.setStatus(ReservationStatusEnum.PENDING);

        ReservationEntity updatedReservation = repository.save(reservationToSave);

        return mapper.toDomain(updatedReservation);
    }

    @Transactional
    public void cancelReservation(Long id) {

        ReservationEntity entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Бронь с id = " + id + " не найдена"));
        if (entity.getStatus() == ReservationStatusEnum.APPROVED) {
            throw new IllegalStateException("Нельзя отменить бронь. Пожалуйста, свяжитесь с менеджером.");
        }
        if (entity.getStatus() == ReservationStatusEnum.CANCELLED) {
            throw new IllegalStateException("Нельзя отменить бронь, она была отменена ранее");
        }

        repository.setStatus(id, ReservationStatusEnum.CANCELLED);
        logger.info("Бронь с id = {} успешно отменена", id);
    }

    public Reservation approveReservation(Long id) {

        ReservationEntity reservationEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Бронь с id = " + id + " не найдена"));

        if (reservationEntity.getStatus() != ReservationStatusEnum.PENDING) {
            throw new IllegalArgumentException("Нельзя подтвердить бронь с id = " + id + ": статус = " + reservationEntity.getStatus());
        }

        boolean isAvailableToApprove = availabilityService.isReservationAvailable(
                reservationEntity.getRoomId(),
                reservationEntity.getStartDate(),
                reservationEntity.getEndDate()
        );

        if (!isAvailableToApprove) {
            throw new IllegalArgumentException("Бронь конфликтует с другой бронью");
        }

        reservationEntity.setStatus(ReservationStatusEnum.APPROVED);
        repository.save(reservationEntity);

        return mapper.toDomain(reservationEntity);
    }

//    private boolean isReservationConflict(
//            Long roomId,
//            LocalDate startDate,
//            LocalDate endDate
//    ) {
//        List<Long> conflictingReservationIds = repository.findConflictReservationIds(
//                roomId,
//                startDate,
//                endDate,
//                ReservationStatusEnum.APPROVED
//        );
//
//        if (conflictingReservationIds.isEmpty()) {
//            return false;
//        }
//        logger.info("Найдены конфликтующие брони: {}", conflictingReservationIds);
//        return true;
////    }
//
//    private Reservation toDomainReservation(
//            ReservationEntity entity
//    ) {
//        return new Reservation(
//                entity.getId(),
//                entity.getUserId(),
//                entity.getRoomId(),
//                entity.getStartDate(),
//                entity.getEndDate(),
//                entity.getStatus()
//        );
//    }
}
