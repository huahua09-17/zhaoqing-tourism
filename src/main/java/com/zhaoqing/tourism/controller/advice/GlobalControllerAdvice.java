package com.zhaoqing.tourism.controller.advice;

import com.zhaoqing.tourism.config.SiteProperties;
import com.zhaoqing.tourism.entity.SysUser;
import com.zhaoqing.tourism.repository.NotificationRepository;
import com.zhaoqing.tourism.security.CurrentUser;
import com.zhaoqing.tourism.service.ShopService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.ModelAndView;

import java.util.Optional;

@ControllerAdvice
public class GlobalControllerAdvice {

    private final SiteProperties site;
    private final CurrentUser currentUser;
    private final NotificationRepository notificationRepository;
    private final ShopService shopService;

    public GlobalControllerAdvice(SiteProperties site, CurrentUser currentUser,
                                  NotificationRepository notificationRepository,
                                  ShopService shopService) {
        this.site = site;
        this.currentUser = currentUser;
        this.notificationRepository = notificationRepository;
        this.shopService = shopService;
    }

    @ModelAttribute
    public void populateGlobal(Model model, HttpServletRequest request) {
        model.addAttribute("site", site);
        model.addAttribute("currentUri", request.getRequestURI());
        Optional<SysUser> user = currentUser.get();
        model.addAttribute("currentUser", user.orElse(null));
        model.addAttribute("unreadCount", user.map(u -> notificationRepository.countByUserIdAndReadFalse(u.getId())).orElse(0L));
        model.addAttribute("cartCount", user.map(u -> shopService.cartCount(u.getId())).orElse(0));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ModelAndView handleIllegalArgument(IllegalArgumentException ex) {
        ModelAndView mv = new ModelAndView("error/business");
        mv.addObject("errorTitle", "操作提示");
        mv.addObject("errorMessage", ex.getMessage());
        return mv;
    }
}
