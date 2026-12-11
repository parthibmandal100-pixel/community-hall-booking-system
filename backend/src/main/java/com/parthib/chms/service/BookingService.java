package com.parthib.chms.service;

import com.parthib.chms.model.Booking;
import java.util.List;

/** Interface abstraction: controller depends on this contract, not implementation. */
public interface BookingService {
    List<Booking> getAllBookings();
    Booking createBooking(Booking booking);
    Booking cancelBooking(Long id);
}
