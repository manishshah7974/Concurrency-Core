package com.learning.concurrency_core.entity;

import jakarta.persistence.*;
import lombok.*;
import org.jspecify.annotations.NonNull;

@Entity
@Table(name = "seats")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String updatedBy;

    private Integer seatNumber;

    private Boolean booked;

    // Enables Optimistic Locking
    @Version
    private Long version;
}
