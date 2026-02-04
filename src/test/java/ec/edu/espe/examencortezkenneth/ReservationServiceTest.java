package ec.edu.espe.examencortezkenneth;

import ec.edu.espe.examencortezkenneth.dto.ReservationResponse;
import ec.edu.espe.examencortezkenneth.model.RoomReservation;
import ec.edu.espe.examencortezkenneth.repository.ReservationRepository;
import ec.edu.espe.examencortezkenneth.service.ReservationService;
import ec.edu.espe.examencortezkenneth.service.UserPolicyClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ReservationServiceTest {

    private ReservationRepository reservationRepository;
    private UserPolicyClient userPolicyClient;
    private ReservationService reservationService;

    @BeforeEach
    public void setup() {
        reservationRepository = Mockito.mock(ReservationRepository.class);
        userPolicyClient = Mockito.mock(UserPolicyClient.class);
        reservationService = new ReservationService(reservationRepository, userPolicyClient);
    }

    //Kenneth Cortez
    @Test
    void createReservation_validData_shouldSaveAndReturnResponse() {
        //Arrange
        String roomCode = "LAB-101";
        String email = "kacortez@espe.edu.ec";
        int hours = 2;

        when(userPolicyClient.isBlocked(email)).thenReturn(false);
        when(reservationRepository.existsActiveReservationByRoomCode(roomCode)).thenReturn(false);
        when(reservationRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        //Act
        ReservationResponse response = reservationService.createReservation(roomCode, email, hours);

        //Assert
        assertNotNull(response);
        assertEquals(roomCode, response.getRoomCode());
        assertEquals("CREATED", response.getStatus());

        verify(userPolicyClient).isBlocked(email);
        verify(reservationRepository).existsActiveReservationByRoomCode(roomCode);
        verify(reservationRepository).save(any(RoomReservation.class));
    }

    //Kenneth Cortez
    @Test
    void createReservation_invalidEmail_shouldThrow_andNotCallDependencies() {
        //Arrange
        String roomCode = "EXA-101";
        String invalidEmail = "kacortez-espe.edu.ec";
        int hours = 4;

        //Act + Assert
        assertThrows(IllegalArgumentException.class, () -> reservationService
                .createReservation(roomCode, invalidEmail, hours));

        //No debe llamar a ninguna dependencia porque falla la validacion
        verifyNoInteractions(reservationRepository, userPolicyClient);
    }

    //Kenneth Cortez
    @Test
    void createReservation_hoursOutOfAllowedRange_shouldThrow_andNotCallDependencies() {
        //Arrange
        String roomCode = "EXA-101";
        String email = "kacortez@espe.edu.ec";
        int hours = 9;

        //Act + Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> reservationService.createReservation(roomCode, email, hours));

        assertEquals("Hours out of allowed range", exception.getMessage());

        verifyNoInteractions(reservationRepository, userPolicyClient);
    }

//    @Test
//    void createReservation_roomAlreadyReserved_shouldThrow_andNotSave() {
//        //Arrange
//        String roomCode = "EXA-101";
//        String email = "kacortez@espe.edu.ec";
//        int hours = 2;
//
//        when(userPolicyClient.isBlocked(email)).thenReturn(false);
//        when(reservationRepository.existsActiveReservationByRoomCode(roomCode)).thenReturn(true);
//
//        //Act + Assert
//        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
//                () -> reservationService.createReservation(roomCode, email, hours));
//
//        assertEquals("Room already reserved", exception.getMessage());
//
//        verify(userPolicyClient).isBlocked(email);
//        verify(reservationRepository).existsActiveReservationByRoomCode(roomCode);
//        verify(reservationRepository, never()).save(any());
//    }
}
