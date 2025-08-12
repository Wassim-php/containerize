package com.wassimcode;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final RestTemplate restTemplate;

    public void createReservation(ReservationRequest reservationRequest) {
        Reservation reservation = Reservation.builder()
                .reservedDate(reservationRequest.reservedDate())
                .name(reservationRequest.name())
                .build();

        reservationRepository.saveAndFlush(reservation);

        TicketResponse ticketResponse = restTemplate.getForObject(
                "http://TICKET-SERVICE/api/v1/tickets/res/{reservationId}", TicketResponse.class, reservation.getId());
        if (!ticketResponse.isReserved()) {
            throw new IllegalStateException("Not reserved");
        }
        reservationRepository.save(reservation);

    }

    public Reservation[] getAllReservations() {
        return reservationRepository.findAll().toArray(new Reservation[0]);
    }

    public Reservation getReservationById(Integer id) {
        System.out.println("Reservation with id: " + id + " has been requested");
        Reservation reservation = this.reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Reservation not found with id: " + id));
        return reservation;

    }
}
