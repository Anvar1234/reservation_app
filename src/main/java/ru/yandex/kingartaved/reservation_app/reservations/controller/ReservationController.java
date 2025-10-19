package ru.yandex.kingartaved.reservation_app.reservations.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.yandex.kingartaved.reservation_app.reservations.data.model.Reservation;
import ru.yandex.kingartaved.reservation_app.reservations.service.ReservationSearchFilter;
import ru.yandex.kingartaved.reservation_app.reservations.service.ReservationService;

import java.util.List;

@RequiredArgsConstructor
@RequestMapping("api/v1/reservations")
@RestController
public class ReservationController {
    Logger logger = LoggerFactory.getLogger(ReservationController.class);
    private final ReservationService reservationService;

//    public ReservationController(ReservationService reservationService) {
//        this.reservationService = reservationService;
//    }

    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getReservationById(
            @PathVariable("id") Long id
    ) {
        logger.info("Вызван метод: getReservationById()");
        return ResponseEntity.status(HttpStatus.OK) //200
                .header("Content-Type", "application/json")
                .body(reservationService.getReservationById(id));
    }

    @GetMapping
    public ResponseEntity<List<Reservation>> getAllReservations(
            @RequestParam(name = "roomId", required = false) Long roomId,
            @RequestParam(name = "userId", required = false) Long userId,
            @RequestParam(name = "pageSize", required = false) Integer pageSize,
            @RequestParam(name = "pageNumber", required = false) Integer pageNumber
    ) {
        logger.info("Вызван метод: getAllReservations()");
        ReservationSearchFilter filter = new ReservationSearchFilter(
                roomId,
                userId,
                pageSize,
                pageNumber
        );
        return ResponseEntity.status(HttpStatus.OK)
                .body(reservationService.searchAllByFilter(filter));
    }

    @PostMapping()
    public ResponseEntity<Reservation> createReservation(
            @RequestBody @Valid Reservation reservationToCreate
    ) {
        logger.info("Вызван метод: createReservation()");
        return ResponseEntity.status(HttpStatus.CREATED) //201
                .body(reservationService.createReservation(reservationToCreate));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Reservation> updateReservation(
            @PathVariable("id") Long id,
            @RequestBody @Valid Reservation reservationToUpdate
    ) {
        logger.info("Вызван метод: updateReservation() с id = {}, reservationToUpdate = {}",
                id, reservationToUpdate);
        var updated = reservationService.updateReservation(id, reservationToUpdate);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}/cancel")
    public ResponseEntity<Void> deleteReservation(
            @PathVariable("id") Long id
    ) {
        logger.info("Вызван метод: deleteReservation() с id = {}", id);
        reservationService.cancelReservation(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Reservation> approveReservation(
            @PathVariable("id") Long id
    ) {
        logger.info("Вызван метод: approveReservation() с id = {}", id);
        var approved = reservationService.approveReservation(id);
        return ResponseEntity.ok(approved);
    }
}
