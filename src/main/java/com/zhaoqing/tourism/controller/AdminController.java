package com.zhaoqing.tourism.controller;

import com.zhaoqing.tourism.aspect.AccessLogAspect;
import com.zhaoqing.tourism.entity.*;
import com.zhaoqing.tourism.repository.SysRoleRepository;
import com.zhaoqing.tourism.repository.SysUserRepository;
import com.zhaoqing.tourism.security.CurrentUser;
import com.zhaoqing.tourism.service.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final DashboardService dashboardService;
    private final AttractionService attractionService;
    private final RouteService routeService;
    private final CommentService commentService;
    private final BookingService bookingService;
    private final KnowledgeService knowledgeService;
    private final GuideService guideService;
    private final ShopService shopService;
    private final SysUserRepository userRepository;
    private final SysRoleRepository roleRepository;
    private final CurrentUser currentUser;
    private final AccessLogAspect accessLogAspect;

    public AdminController(DashboardService dashboardService, AttractionService attractionService,
                           RouteService routeService, CommentService commentService,
                           BookingService bookingService, KnowledgeService knowledgeService,
                           GuideService guideService, ShopService shopService,
                           SysUserRepository userRepository,
                           SysRoleRepository roleRepository, CurrentUser currentUser,
                           AccessLogAspect accessLogAspect) {
        this.dashboardService = dashboardService;
        this.attractionService = attractionService;
        this.routeService = routeService;
        this.commentService = commentService;
        this.bookingService = bookingService;
        this.knowledgeService = knowledgeService;
        this.guideService = guideService;
        this.shopService = shopService;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.currentUser = currentUser;
        this.accessLogAspect = accessLogAspect;
    }

    @GetMapping({"", "/"})
    public String dashboard(Model model) {
        model.addAllAttributes(dashboardService.overview());
        model.addAttribute("topAttractions", dashboardService.topAttractions());
        model.addAttribute("requestCount", accessLogAspect.getRequestCount());
        model.addAttribute("avgMillis", String.format("%.1f", accessLogAspect.getAvgMillis()));
        model.addAttribute("ctx", "/admin");
        model.addAttribute("panelTitle", "系统管理控制台");
        return "admin/dashboard";
    }

    @GetMapping("/attractions")
    public String attractions(Model model) {
        model.addAttribute("items", attractionService.findAll());
        model.addAttribute("ctx", "/admin");
        return "admin/attractions";
    }

    @GetMapping("/attractions/new")
    public String newAttraction(Model model) {
        model.addAttribute("spot", new Attraction());
        model.addAttribute("isEdit", false);
        model.addAttribute("ctx", "/admin");
        return "admin/attraction-form";
    }

    @GetMapping("/attractions/{id}/edit")
    public String editAttraction(@PathVariable Long id, Model model) {
        Attraction spot = attractionService.findById(id);
        if (spot == null) throw new IllegalArgumentException("景点不存在");
        model.addAttribute("spot", spot);
        model.addAttribute("isEdit", true);
        model.addAttribute("ctx", "/admin");
        return "admin/attraction-form";
    }

    @PostMapping("/attractions/save")
    public String saveAttraction(@RequestParam(required = false) Long id,
                                 @RequestParam String name,
                                 @RequestParam String district,
                                 @RequestParam String category,
                                 @RequestParam String level,
                                 @RequestParam String summary,
                                 @RequestParam String description,
                                 @RequestParam(required = false) String highlight,
                                 @RequestParam String address,
                                 @RequestParam String openTime,
                                 @RequestParam(defaultValue = "0") BigDecimal ticketPrice,
                                 @RequestParam(defaultValue = "120") Integer durationMinutes,
                                 @RequestParam(required = false) String bestSeason,
                                 @RequestParam(required = false) String tags,
                                 @RequestParam(required = false) String imageUrl,
                                 @RequestParam(defaultValue = "false") Boolean featured) {
        Attraction spot = id == null ? new Attraction() : attractionService.findById(id);
        if (spot == null) throw new IllegalArgumentException("景点不存在");
        spot.setName(name.trim());
        spot.setDistrict(district);
        spot.setCategory(category);
        spot.setLevel(level);
        spot.setSummary(summary);
        spot.setDescription(description);
        spot.setHighlight(highlight);
        spot.setAddress(address);
        spot.setOpenTime(openTime);
        spot.setTicketPrice(ticketPrice);
        spot.setDurationMinutes(durationMinutes);
        spot.setBestSeason(bestSeason);
        spot.setTags(tags);
        spot.setImageUrl(imageUrl == null || imageUrl.isBlank() ? "/images/real/spot-01.jpg" : imageUrl);
        spot.setFeatured(featured);
        if (id == null) spot.setCreatedBy(currentUser.require().getId());
        attractionService.save(spot);
        return "redirect:/admin/attractions?saved=true";
    }

    @PostMapping("/attractions/{id}/delete")
    public String deleteAttraction(@PathVariable Long id) {
        attractionService.delete(id);
        return "redirect:/admin/attractions?deleted=true";
    }

    @GetMapping("/routes")
    public String routes(Model model) {
        model.addAttribute("items", routeService.findAll());
        model.addAttribute("ctx", "/admin");
        return "admin/routes";
    }

    @GetMapping("/routes/new")
    public String newRoute(Model model) {
        model.addAttribute("route", new TravelRoute());
        model.addAttribute("isEdit", false);
        model.addAttribute("ctx", "/admin");
        return "admin/route-form";
    }

    @GetMapping("/routes/{id}/edit")
    public String editRoute(@PathVariable Long id, Model model) {
        TravelRoute route = routeService.findById(id);
        if (route == null) throw new IllegalArgumentException("线路不存在");
        model.addAttribute("route", route);
        model.addAttribute("isEdit", true);
        model.addAttribute("ctx", "/admin");
        return "admin/route-form";
    }

    @PostMapping("/routes/save")
    public String saveRoute(@RequestParam(required = false) Long id,
                            @RequestParam String title,
                            @RequestParam(required = false) String subtitle,
                            @RequestParam(defaultValue = "1") Integer days,
                            @RequestParam String theme,
                            @RequestParam(defaultValue = "轻松") String difficulty,
                            @RequestParam(defaultValue = "0") BigDecimal price,
                            @RequestParam(required = false) String description,
                            @RequestParam(required = false) String highlights,
                            @RequestParam(required = false) String coverUrl) {
        TravelRoute route = id == null ? new TravelRoute() : routeService.findById(id);
        if (route == null) throw new IllegalArgumentException("线路不存在");
        route.setTitle(title.trim());
        route.setSubtitle(subtitle);
        route.setDays(days);
        route.setTheme(theme);
        route.setDifficulty(difficulty);
        route.setPrice(price);
        route.setDescription(description);
        route.setHighlights(highlights);
        route.setCoverUrl(coverUrl == null || coverUrl.isBlank() ? "/images/real/route-01.jpg" : coverUrl);
        if (id == null) route.setCreatedBy(currentUser.require().getId());
        routeService.save(route);
        return "redirect:/admin/routes?saved=true";
    }

    @PostMapping("/routes/{id}/delete")
    public String deleteRoute(@PathVariable Long id) {
        routeService.delete(id);
        return "redirect:/admin/routes?deleted=true";
    }

    @GetMapping("/comments")
    public String comments(Model model) {
        model.addAttribute("pending", commentService.listByStatus("PENDING"));
        model.addAttribute("approved", commentService.listByStatus("APPROVED"));
        model.addAttribute("ctx", "/admin");
        return "admin/comments";
    }

    @PostMapping("/comments/{id}/status")
    public String moderateComment(@PathVariable Long id, @RequestParam String status) {
        commentService.updateStatus(id, status);
        return "redirect:/admin/comments?moderated=true";
    }

    @PostMapping("/comments/{id}/delete")
    public String deleteComment(@PathVariable Long id) {
        commentService.delete(id);
        return "redirect:/admin/comments?deleted=true";
    }

    @GetMapping("/bookings")
    public String bookings(Model model) {
        model.addAttribute("items", bookingService.listAll());
        model.addAttribute("ctx", "/admin");
        return "admin/bookings";
    }

    @PostMapping("/bookings/{id}/status")
    public String updateBooking(@PathVariable Long id, @RequestParam String status) {
        bookingService.updateStatus(id, status);
        return "redirect:/admin/bookings?updated=true";
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("items", userRepository.findAll());
        model.addAttribute("roles", roleRepository.findAll());
        model.addAttribute("ctx", "/admin");
        return "admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id) {
        userRepository.findById(id).ifPresent(u -> {
            u.setStatus("ACTIVE".equals(u.getStatus()) ? "DISABLED" : "ACTIVE");
            userRepository.save(u);
        });
        return "redirect:/admin/users?updated=true";
    }

    @PostMapping("/users/{id}/roles")
    public String changeRoles(@PathVariable Long id, @RequestParam List<Long> roleIds) {
        userRepository.findById(id).ifPresent(u -> {
            u.setRoles(roleRepository.findAllById(roleIds));
            userRepository.save(u);
        });
        return "redirect:/admin/users?updated=true";
    }

    @GetMapping("/knowledge")
    public String knowledge(Model model) {
        model.addAttribute("items", guideService.listKnowledge());
        model.addAttribute("ctx", "/admin");
        return "admin/knowledge";
    }

    @PostMapping("/knowledge/save")
    public String saveKnowledge(@RequestParam(required = false) Long id,
                                @RequestParam String category,
                                @RequestParam String keywords,
                                @RequestParam String stdQuestion,
                                @RequestParam String answer,
                                @RequestParam(required = false) Long attractionId) {
        GuideKnowledge k = new GuideKnowledge();
        k.setId(id);
        k.setCategory(category);
        k.setKeywords(keywords);
        k.setStdQuestion(stdQuestion);
        k.setAnswer(answer);
        k.setAttractionId(attractionId);
        knowledgeService.save(k);
        return "redirect:/admin/knowledge?saved=true";
    }

    @PostMapping("/knowledge/{id}/delete")
    public String deleteKnowledge(@PathVariable Long id) {
        knowledgeService.delete(id);
        return "redirect:/admin/knowledge?deleted=true";
    }

    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("items", shopService.allProducts());
        model.addAttribute("ctx", "/admin");
        return "admin/products";
    }

    @GetMapping("/products/new")
    public String newProduct(Model model) {
        model.addAttribute("product", new ShopProduct());
        model.addAttribute("isEdit", false);
        model.addAttribute("ctx", "/admin");
        return "admin/product-form";
    }

    @GetMapping("/products/{id}/edit")
    public String editProduct(@PathVariable Long id, Model model) {
        model.addAttribute("product", shopService.getProduct(id));
        model.addAttribute("isEdit", true);
        model.addAttribute("ctx", "/admin");
        return "admin/product-form";
    }

    @PostMapping("/products/save")
    public String saveProduct(@RequestParam(required = false) Long id,
                              @RequestParam String name,
                              @RequestParam String category,
                              @RequestParam String origin,
                              @RequestParam String summary,
                              @RequestParam(required = false) String description,
                              @RequestParam(defaultValue = "0") BigDecimal price,
                              @RequestParam(required = false) BigDecimal originalPrice,
                              @RequestParam(defaultValue = "0") Integer stock,
                              @RequestParam(required = false) String imageUrl,
                              @RequestParam(defaultValue = "ACTIVE") String status,
                              @RequestParam(defaultValue = "false") Boolean featured) {
        ShopProduct p = id == null ? new ShopProduct() : shopService.getProduct(id);
        p.setName(name.trim());
        p.setCategory(category);
        p.setOrigin(origin);
        p.setSummary(summary);
        p.setDescription(description);
        p.setPrice(price);
        p.setOriginalPrice(originalPrice);
        p.setStock(stock);
        p.setImageUrl(imageUrl == null || imageUrl.isBlank() ? "/images/real/shop/zongzi.jpg" : imageUrl);
        p.setStatus(status);
        p.setFeatured(featured);
        shopService.saveProduct(p);
        return "redirect:/admin/products?saved=true";
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id) {
        shopService.deleteProduct(id);
        return "redirect:/admin/products?deleted=true";
    }

    @GetMapping("/shop-orders")
    public String shopOrders(Model model) {
        model.addAttribute("items", shopService.allOrders());
        model.addAttribute("ctx", "/admin");
        return "admin/shop-orders";
    }

    @PostMapping("/shop-orders/{id}/status")
    public String updateShopOrder(@PathVariable Long id, @RequestParam String status) {
        shopService.updateOrderStatus(id, status);
        return "redirect:/admin/shop-orders?updated=true";
    }
}
