package com.learning.concurrency_core.resource;

import com.learning.concurrency_core.dto.request.SeatBookingRequest;
import com.learning.concurrency_core.entity.Seat;
import com.learning.concurrency_core.repository.SeatRepository;
import com.learning.concurrency_core.service.SeatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/seat")
public class SeatController {

    private final SeatService seatService;

    private final SeatRepository repo;

    @PostMapping("/book/optimistic")
    public String bookOptimistic(@RequestBody SeatBookingRequest req) {
        return seatService.retryBookSeat(req);
    }

    @PostMapping("/book/pessimistic")
    public String bookPessimistic(@RequestBody SeatBookingRequest req) throws InterruptedException {
        return seatService.bookSeatPessimistic(req);
    }

    @GetMapping("/addSeat/{n}")
    public String  addSeats(@PathVariable Integer n)
    {
        repo.deleteAll();   // delete existing seats

        for (int i = 1; i <= n; i++) {
            repo.save(
                    Seat.builder()
                            .seatNumber(i)
                            .booked(false)
                            .updatedBy("SYSTEM")
                            .build()
            );
        }
        return n + " seats created successfully!";

    }
}
