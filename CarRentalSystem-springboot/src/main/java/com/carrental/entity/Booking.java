package com.carrental.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "booking")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "pickup_loc", nullable = false, length = 64)
    private String pickupLoc;

    @NotBlank
    @Column(name = "return_loc", nullable = false, length = 64)
    private String returnLoc;

    @NotNull
    @Column(name = "pickup_date", nullable = false)
    private LocalDate pickupDate;

    @NotNull
    @Column(name = "return_date", nullable = false)
    private LocalDate returnDate;

    @NotBlank
    @Column(nullable = false, length = 64)
    private String name;

    @NotBlank
    @Column(nullable = false, length = 64)
    private String email;

    @NotNull
    @Column(name = "phone_no", nullable = false)
    private Long phoneNo;

    @Column(length = 64)
    private String car;

    @Column(name = "date_time", nullable = false)
    private LocalDateTime dateTime;

    /** confirmed | cancelled */
    @Column(length = 20)
    @Builder.Default
    private String status = "confirmed";

    @PrePersist
    public void prePersist() {
        if (dateTime == null) {
            dateTime = LocalDateTime.now();
        }
        if (status == null) {
            status = "confirmed";
        }
    }
}
