package com.zhaoqing.tourism.controller;

import com.zhaoqing.tourism.entity.TravelRoute;
import com.zhaoqing.tourism.service.RouteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/routes")
public class RouteController {

    private final RouteService routeService;

    public RouteController(RouteService routeService) {
        this.routeService = routeService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("routes", routeService.findAll());
        return "routes/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        TravelRoute route = routeService.findById(id);
        if (route == null) {
            throw new IllegalArgumentException("该线路不存在");
        }
        model.addAttribute("route", route);
        model.addAttribute("spots", routeService.spotsOf(id));
        return "routes/detail";
    }
}
