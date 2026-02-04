package ec.edu.espe.examencortezkenneth.repository;

import ec.edu.espe.examencortezkenneth.model.RoomReservation;

public interface ReservationRepository {
    RoomReservation save(RoomReservation reservation);
    boolean existsActiveReservationByRoomCode(String roomCode);
}
