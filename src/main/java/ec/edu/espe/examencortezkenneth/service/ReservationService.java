package ec.edu.espe.examencortezkenneth.service;

import ec.edu.espe.examencortezkenneth.dto.ReservationResponse;
import ec.edu.espe.examencortezkenneth.model.RoomReservation;
import ec.edu.espe.examencortezkenneth.model.ReservationStatus;
import ec.edu.espe.examencortezkenneth.repository.ReservationRepository;

public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final UserPolicyClient userPolicyClient;

    public ReservationService(ReservationRepository reservationRepository, UserPolicyClient userPolicyClient) {
        this.reservationRepository = reservationRepository;
        this.userPolicyClient = userPolicyClient;
    }

    //Crear una reserva si cumple con las reglas del negocio
    public ReservationResponse createReservation(String roomCode, String email, int hours) {

        //Validaciones
        //Regla de negocio: roomCode no puede ser nulo ni vacío
        if (roomCode == null || roomCode.isEmpty()) {
            throw new IllegalArgumentException("Room code is required");
        }

        //Regla de negocio: email debe tener un formato válido
        if (email == null || email.isEmpty() || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email address");
        }

        //Regla de negocio: hours debe ser mayor a 0 y menor o igual a 8
        if (hours <= 0 || hours > 8) {
            throw new IllegalArgumentException("Hours out of allowed range");
        }

        //Regla de negocio: no se permite crear reservas para usuarios bloqueados por políticas institucionales
        if (userPolicyClient.isBlocked(email)) {
            throw new IllegalArgumentException("User blocked");
        }

        //Regla de negocio: no se puede crear una reserva si la sala ya se encuentra reservada
        if (reservationRepository.existsActiveReservationByRoomCode(roomCode)) {
            throw new IllegalArgumentException("Room already reserved");
        }

        RoomReservation reservation = new RoomReservation(roomCode, email, hours);

        RoomReservation saved = reservationRepository.save(reservation);

        return new ReservationResponse(saved.getId(), saved.getRoomCode(), ReservationStatus.CREATED.name());
    }
}
