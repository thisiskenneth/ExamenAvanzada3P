package ec.edu.espe.examencortezkenneth.dto;

public class ReservationResponse {
    private final String reservationId;
    private final String roomCode;
    private final String status;

    public ReservationResponse(String reservationId, String roomCode, String status) {
        this.reservationId = reservationId;
        this.roomCode = roomCode;
        this.status = status;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public String getStatus() {
        return status;
    }
}
