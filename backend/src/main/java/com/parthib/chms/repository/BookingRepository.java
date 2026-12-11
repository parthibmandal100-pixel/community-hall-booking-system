package com.parthib.chms.repository;

import com.parthib.chms.model.Booking;
import com.parthib.chms.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByStatusOrderByBookingDateAscStartTimeAsc(BookingStatus status);

    List<Booking> findByHallIdAndBookingDateAndStatus(Long hallId, LocalDate date, BookingStatus status);

    boolean existsByHallIdAndBookingDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
            Long hallId, LocalDate date, BookingStatus status, LocalTime requestedEnd, LocalTime requestedStart);
}
