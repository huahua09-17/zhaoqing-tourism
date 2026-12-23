package com.zhaoqing.tourism.controller;

import com.zhaoqing.tourism.entity.Attraction;
import com.zhaoqing.tourism.entity.TravelRoute;
import com.zhaoqing.tourism.service.AttractionService;
import com.zhaoqing.tourism.service.RouteService;
import com.zhaoqing.tourism.service.ShopService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class HomeController {

    private final AttractionService attractionService;
    private final RouteService routeService;
    private final ShopService shopService;

    public HomeController(AttractionService attractionService, RouteService routeService, ShopService shopService) {
        this.attractionService = attractionService;
        this.routeService = routeService;
        this.shopService = shopService;
    }

    @GetMapping({"/", "/index"})
    public String index(Model model) {
        List<Attraction> all = attractionService.findAll();
        Map<String, Long> categoryCounts = new LinkedHashMap<>();
        for (String category : List.of("自然风光", "历史人文", "城市休闲", "红色旅游", "岭南美食")) {
            categoryCounts.put(category, all.stream().filter(a -> category.equals(a.getCategory())).count());
        }
        model.addAttribute("featured", attractionService.featured());
        model.addAttribute("hot", attractionService.hot(6));
        model.addAttribute("routes", routeService.findAll());
        model.addAttribute("categoryCounts", categoryCounts);
        model.addAttribute("totalSpots", all.size());
        model.addAttribute("shopProducts", shopService.featuredProducts());
        return "index";
    }
}
