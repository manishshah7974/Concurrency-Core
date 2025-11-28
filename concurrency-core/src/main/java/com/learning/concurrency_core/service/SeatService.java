package com.learning.concurrency_core.service;

import com.learning.concurrency_core.dto.request.SeatBookingRequest;
import com.learning.concurrency_core.entity.Seat;
import com.learning.concurrency_core.repository.SeatRepository;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import org.hibernate.StaleStateException;
import org.springframework.data.domain.PageRequest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatService {

    static int x = 0;
    private final SeatRepository seatRepository;

    @Retryable(
            value = {
                    OptimisticLockException.class,
                    StaleStateException.class,
                    ObjectOptimisticLockingFailureException.class
            },
            maxAttempts = 5,
            backoff = @Backoff(delay = 2000, multiplier = 3, random = true)
    )
    @Transactional
    public String retryBookSeat(SeatBookingRequest req) {
        return bookSeatOptimistic(req);
    }

    @Transactional
    public String bookSeatOptimistic(SeatBookingRequest req) {
        SimpleDateFormat sdf = new SimpleDateFormat("mm:ss");

        System.out.println("Request Processed: " + req.getSeatId() + " " + sdf.format(new Date()));
        Seat seat = getNextAvailableSeat();

        if (seat == null) {
            return "No seats left";
        }

        if (seat.getBooked()) {
            throw new OptimisticLockException("Seat already booked");
        }

        seat.setBooked(true);
        seat.setUpdatedBy(req.getUpdatedBy());
        seatRepository.save(seat);

        return "Seat booked with Optimistic Lock [Seat Number]: " + seat.getSeatNumber() + " [Booked By]: " + seat.getUpdatedBy();
    }

    public Seat getNextAvailableSeat() {
        List<Seat> seats = seatRepository.findFirstUnbookedSeat(PageRequest.of(0, 1));
        if (seats.isEmpty()) {
            return null;
        }
        return seats.get(0);
    }

    // Pessimistic Lock Booking
    @Transactional
    public String bookSeatPessimistic(SeatBookingRequest req) throws InterruptedException {

        Seat seat = seatRepository.findSeatForPessimisticLock(req.getSeatId());
        if (x == 0) {
            Thread.sleep(10000L);
            x++;
        }

        if (seat.getBooked()) {
            return "Seat already booked!";
        }

        seat.setUpdatedBy(req.getUpdatedBy());
        seat.setBooked(true);
        seatRepository.save(seat);

        return "Seat booked with Pessimistic Lock!";
    }
}
