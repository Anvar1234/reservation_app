package ru.yandex.kingartaved.reservation_app.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.yandex.kingartaved.reservation_app.data.constant.ReservationStatusEnum;
import ru.yandex.kingartaved.reservation_app.data.model.Reservation;
import ru.yandex.kingartaved.reservation_app.data.model.ReservationEntity;
import ru.yandex.kingartaved.reservation_app.data.repository.ReservationRepository;

import java.util.List;

@Service
public class ReservationService {

    private final Logger logger = LoggerFactory.getLogger(ReservationService.class);
    private final ReservationRepository repository;

    public ReservationService(ReservationRepository repository) {
        this.repository = repository;
    }

    public Reservation getReservationById(Long id) {
        ReservationEntity entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Бронь с id = " + id + " не найдена"
                ));
        return toDomainReservation(entity);
    }

    public List<Reservation> findAllReservations() {

        List<ReservationEntity> allEntities = repository.findAll();

        return allEntities.stream()
                .map(this::toDomainReservation).toList();
    }

    public Reservation createReservation(
            Reservation reservationToCreate
    ) {
        if (reservationToCreate.status() != null) {
            throw new IllegalArgumentException("status должен быть пуст");
        }

        if(!reservationToCreate.endDate().isAfter(reservationToCreate.startDate())){
            throw new IllegalArgumentException("Дата старта должна быть минимум на 1 день раньше даты окончания");
        }

        var entity = new ReservationEntity(
                null, //проставится автоматически при сохранении в БД
                reservationToCreate.userId(),
                reservationToCreate.roomId(),
                reservationToCreate.startDate(),
                reservationToCreate.endDate(),
                ReservationStatusEnum.PENDING
        );

        ReservationEntity savedEntity = repository.save(entity);
        return toDomainReservation(savedEntity);
    }

    public Reservation updateReservation(
            Long id,
            Reservation reservationToUpdate
    ) {
        ReservationEntity entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Бронь с id = " + id + " не найдена"));


        if (entity.getStatus() != ReservationStatusEnum.PENDING) {
            throw new IllegalStateException("Нельзя изменить бронь с id = " + id + ": статус = " + entity.getStatus());
        }
        var updatedEntityToSave = new ReservationEntity(
                entity.getId(), //берем старый id
                reservationToUpdate.userId(),
                reservationToUpdate.roomId(),
                reservationToUpdate.startDate(),
                reservationToUpdate.endDate(),
                entity.getStatus() //берем старый PENDING
        );
        ReservationEntity updatedEntity = repository.save(updatedEntityToSave);
        return toDomainReservation(updatedEntity);
    }

    @Transactional
    public void cancelReservation(Long id) {

        repository.findById(id).ifPresentOrElse(
                entity -> {
                    repository.setStatus(id, ReservationStatusEnum.CANCELLED);
                    logger.info("Бронь с id = {} успешно отменена", id);
                },
                () -> {
                    throw new EntityNotFoundException("Бронь с id = " + id + " не найдена");
                }
        );
    }

    public Reservation approveReservation(Long id) {

        ReservationEntity entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Бронь с id = " + id + " не найдена"));

        if (entity.getStatus() != ReservationStatusEnum.PENDING) {
            throw new IllegalArgumentException("Нельзя подтвердить бронь с id = " + id + ": статус = " + entity.getStatus());
        }

        boolean isConflict = isReservationConflict(entity);

        if (isConflict) {
            throw new IllegalArgumentException("Бронь конфликтует с другой бронью");
        }

        entity.setStatus(ReservationStatusEnum.APPROVED);
        repository.save(entity);

        return toDomainReservation(entity);
    }

    private boolean isReservationConflict(
            ReservationEntity reservationEntity
    ) {
        for (ReservationEntity existingReservationEntity : repository.findAll()) {
            if (reservationEntity.getId().equals(existingReservationEntity.getId())) {
                continue;
            }
            if (!reservationEntity.getRoomId().equals(existingReservationEntity.getRoomId())) {
                continue;
            }
            if (!existingReservationEntity.getStatus().equals(ReservationStatusEnum.APPROVED)) {
                continue;
            }
            if (reservationEntity.getStartDate().isBefore(existingReservationEntity.getEndDate())
                    && existingReservationEntity.getStartDate().isBefore(reservationEntity.getEndDate())) {
                return true;
            }
        }
        return false;
    }

    private Reservation toDomainReservation(
            ReservationEntity entity
    ) {
        return new Reservation(
                entity.getId(),
                entity.getUserId(),
                entity.getRoomId(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getStatus()
        );
    }
}
