
package com.fixmyneed.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.fixmyneed.entity.Booking;
import com.fixmyneed.entity.User;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByCustomer(User customer);

    List<Booking> findByProvider(User provider);

    List<Booking> findByProviderAndBookingStatus(
            User provider, String bookingStatus);

    List<Booking> findByCustomerAndBookingStatus(
            User customer, String bookingStatus);
}
