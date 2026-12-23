package com.zhaoqing.tourism.controller;

import com.zhaoqing.tourism.entity.SysUser;
import com.zhaoqing.tourism.security.CurrentUser;
import com.zhaoqing.tourism.service.BookingService;
import com.zhaoqing.tourism.service.RouteService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final RouteService routeService;
    private final CurrentUser currentUser;

    public BookingController(BookingService bookingService, RouteService routeService, CurrentUser currentUser) {
        this.bookingService = bookingService;
        this.routeService = routeService;
        this.currentUser = currentUser;
    }

    @GetMapping("/new")
    @PreAuthorize("hasAuthority('booking:create')")
    public String newBooking(@RequestParam(required = false) Long routeId, Model model) {
        model.addAttribute("routes", routeService.findAll());
        model.addAttribute("selectedRouteId", routeId);
        model.addAttribute("minDate", LocalDate.now().toString());
        return "bookings/new";
    }

    @PostMapping
    @PreAuthorize("hasAuthority('booking:create')")
    public String create(@RequestParam Long routeId,
                         @RequestParam LocalDate travelDate,
                         @RequestParam Integer peopleCount,
                         @RequestParam String contactName,
                         @RequestParam String contactPhone,
                         @RequestParam(required = false) String remark) {
        SysUser user = currentUser.require();
        bookingService.create(user.getId(), routeId, travelDate, peopleCount, contactName, contactPhone, remark);
        return "redirect:/my?booked=true";
    }
}
