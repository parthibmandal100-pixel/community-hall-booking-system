package com.parthib.chms.service;

import com.parthib.chms.exception.BookingException;
import com.parthib.chms.model.*;
import com.parthib.chms.repository.BookingRepository;
import com.parthib.chms.repository.HallRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;
    private final HallRepository hallRepository;

    public BookingServiceImpl(BookingRepository bookingRepository, HallRepository hallRepository) {
        this.bookingRepository = bookingRepository;
        this.hallRepository = hallRepository;
    }

    @Override
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Override
    public Booking createBooking(Booking booking) {
        if (booking.getBookingDate() == null || booking.getBookingDate().isBefore(LocalDate.now())) {
            throw new BookingException("Booking date must be today or a future date.");
        }
        if (booking.getStartTime() == null || booking.getEndTime() == null ||
                !booking.getEndTime().isAfter(booking.getStartTime())) {
            throw new BookingException("End time must be later than start time.");
        }
        if (booking.getHall() == null || booking.getHall().getId() == null) {
            throw new BookingException("Please select a valid hall.");
        }

        Hall hall = hallRepository.findById(booking.getHall().getId())
                .orElseThrow(() -> new BookingException("Selected hall does not exist."));
        if (!hall.isActive()) throw new BookingException("Selected hall is not active.");

        boolean conflict = bookingRepository
                .existsByHallIdAndBookingDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
                        hall.getId(), booking.getBookingDate(), BookingStatus.CONFIRMED,
                        booking.getEndTime(), booking.getStartTime());

        if (conflict) throw new BookingException("This hall is already booked during the selected time.");

        booking.setHall(hall);
        booking.setStatus(BookingStatus.CONFIRMED);
        return bookingRepository.save(booking);
    }

    @Override
    public Booking cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new BookingException("Booking not found."));
        booking.setStatus(BookingStatus.CANCELLED);
        return bookingRepository.save(booking);
    }
}
