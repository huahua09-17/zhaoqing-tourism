package com.zhaoqing.tourism.service;

import com.zhaoqing.tourism.entity.TourBooking;
import com.zhaoqing.tourism.entity.TravelRoute;
import com.zhaoqing.tourism.messaging.MessageBus;
import com.zhaoqing.tourism.repository.TourBookingRepository;
import com.zhaoqing.tourism.repository.TravelRouteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    private final TourBookingRepository bookingRepository;
    private final TravelRouteRepository routeRepository;
    private final MessageBus messageBus;

    public BookingService(TourBookingRepository bookingRepository,
                          TravelRouteRepository routeRepository,
                          MessageBus messageBus) {
        this.bookingRepository = bookingRepository;
        this.routeRepository = routeRepository;
        this.messageBus = messageBus;
    }

    @Transactional(readOnly = true)
    public List<TourBooking> listByUser(Long userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<TourBooking> listAll() {
        return bookingRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public TourBooking create(Long userId, Long routeId, LocalDate travelDate, Integer peopleCount,
                              String contactName, String contactPhone, String remark) {
        if (travelDate == null || travelDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("出行日期不能早于今天");
        }
        if (peopleCount == null || peopleCount < 1 || peopleCount > 50) {
            throw new IllegalArgumentException("出行人数须为 1-50 人");
        }
        TravelRoute route = routeRepository.findById(routeId)
                .orElseThrow(() -> new IllegalArgumentException("所选线路不存在"));
        TourBooking booking = new TourBooking();
        booking.setBookingNo("ZQ" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
        booking.setUserId(userId);
        booking.setRoute(route);
        booking.setTravelDate(travelDate);
        booking.setPeopleCount(peopleCount);
        booking.setContactName(contactName == null || contactName.isBlank() ? "游客" : contactName.trim());
        booking.setContactPhone(contactPhone == null || contactPhone.isBlank() ? "未填写" : contactPhone.trim());
        booking.setRemark(remark);
        booking.setStatus("PENDING");
        booking = bookingRepository.save(booking);

        messageBus.publish("booking.created", String.format(
                "{\"userId\":%d,\"bookingNo\":\"%s\",\"routeTitle\":\"%s\"}",
                userId, booking.getBookingNo(), route.getTitle()));
        return booking;
    }

    @Transactional
    public void updateStatus(Long id, String status) {
        TourBooking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("预约不存在"));
        booking.setStatus(status);
        bookingRepository.save(booking);
        messageBus.publish("booking." + status.toLowerCase(), String.format(
                "{\"userId\":%d,\"bookingNo\":\"%s\"}", booking.getUserId(), booking.getBookingNo()));
    }
}
