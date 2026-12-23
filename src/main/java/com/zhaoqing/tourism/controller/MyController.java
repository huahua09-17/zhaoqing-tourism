package com.zhaoqing.tourism.controller;

import com.zhaoqing.tourism.entity.*;
import com.zhaoqing.tourism.security.CurrentUser;
import com.zhaoqing.tourism.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/my")
public class MyController {

    private final CurrentUser currentUser;
    private final FavoriteService favoriteService;
    private final CommentService commentService;
    private final BookingService bookingService;
    private final NotificationService notificationService;
    private final GuideService guideService;
    private final ShopService shopService;

    public MyController(CurrentUser currentUser, FavoriteService favoriteService,
                        CommentService commentService, BookingService bookingService,
                        NotificationService notificationService, GuideService guideService,
                        ShopService shopService) {
        this.currentUser = currentUser;
        this.favoriteService = favoriteService;
        this.commentService = commentService;
        this.bookingService = bookingService;
        this.notificationService = notificationService;
        this.guideService = guideService;
        this.shopService = shopService;
    }

    @GetMapping
    public String center(Model model) {
        SysUser user = currentUser.require();
        List<UserFavorite> favorites = favoriteService.listByUser(user.getId());
        List<AttractionComment> comments = commentService.listByUser(user.getId());
        List<TourBooking> bookings = bookingService.listByUser(user.getId());
        List<Notification> notifications = notificationService.listByUser(user.getId());
        List<GuideConversation> conversations = guideService.history(null, user.getId());
        model.addAttribute("favorites", favorites);
        model.addAttribute("comments", comments);
        model.addAttribute("bookings", bookings);
        model.addAttribute("notifications", notifications);
        model.addAttribute("conversations", conversations);
        model.addAttribute("shopOrders", shopService.myOrders(user.getId()));
        return "my/center";
    }

    @PostMapping("/notifications/read-all")
    public String markAllRead() {
        notificationService.markAllRead(currentUser.require().getId());
        return "redirect:/my";
    }
}
