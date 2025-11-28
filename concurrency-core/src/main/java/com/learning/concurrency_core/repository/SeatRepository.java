package com.learning.concurrency_core.repository;

import com.learning.concurrency_core.entity.Seat;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;

import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

//    // 🔥 Optimistic Locking
//    @Lock(LockModeType.OPTIMISTIC)
//    @Query("SELECT s FROM Seat s WHERE s.id = :id")
//    Seat findSeatForOptimisticLock(@Param("id") Long id);

    @Lock(LockModeType.OPTIMISTIC)
    @Query("SELECT s FROM Seat s WHERE s.booked = false")
    List<Seat> findFirstUnbookedSeat(Pageable pageable);


    // 🔥 Pessimistic Locking
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Seat s WHERE s.id = :id")
    Seat findSeatForPessimisticLock(@Param("id") Long id);
}
