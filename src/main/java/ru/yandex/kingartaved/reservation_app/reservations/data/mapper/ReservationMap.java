//package ru.yandex.kingartaved.reservation_app.reservations.data.mapper;
//
//import org.springframework.stereotype.Component;
//import ru.yandex.kingartaved.reservation_app.reservations.data.model.Reservation;
//import ru.yandex.kingartaved.reservation_app.reservations.data.model.ReservationEntity;
//
//
////todo: сделать маппер используя мар.стракт
//@Component
//public class ReservationMap {
//
//    public Reservation toDomain(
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
//
//    public ReservationEntity toEntity(
//            Reservation reservation
//    ) {
//        return new ReservationEntity(
//                reservation.id(),
//                reservation.userId(),
//                reservation.roomId(),
//                reservation.startDate(),
//                reservation.endDate(),
//                reservation.status()
//        );
//    }
//}
