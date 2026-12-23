package com.zhaoqing.tourism.controller;

import com.zhaoqing.tourism.entity.Attraction;
import com.zhaoqing.tourism.entity.GuideKnowledge;
import com.zhaoqing.tourism.entity.ShopProduct;
import com.zhaoqing.tourism.entity.TravelRoute;
import com.zhaoqing.tourism.security.CurrentUser;
import com.zhaoqing.tourism.service.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 文旅策划员工作台：与管理员共享内容服务，但仅开放内容运营与审核权限，
 * 无法访问用户管理、系统监控等管理员专属功能。
 */
@Controller
@RequestMapping("/curator")
@PreAuthorize("hasRole('CURATOR')")
public class CuratorController {

    private final AttractionService attractionService;
    private final RouteService routeService;
    private final CommentService commentService;
    private final BookingService bookingService;
    private final KnowledgeService knowledgeService;
    private final GuideService guideService;
    private final ShopService shopService;
    private final CurrentUser currentUser;

    public CuratorController(AttractionService attractionService, RouteService routeService,
                             CommentService commentService, BookingService bookingService,
                             KnowledgeService knowledgeService, GuideService guideService,
                             ShopService shopService, CurrentUser currentUser) {
        this.attractionService = attractionService;
        this.routeService = routeService;
        this.commentService = commentService;
        this.bookingService = bookingService;
        this.knowledgeService = knowledgeService;
        this.guideService = guideService;
        this.shopService = shopService;
        this.currentUser = currentUser;
    }

    @GetMapping({"", "/"})
    public String home(Model model) {
        model.addAttribute("spotCount", attractionService.findAll().size());
        model.addAttribute("routeCount", routeService.findAll().size());
        model.addAttribute("pendingComments", commentService.listByStatus("PENDING").size());
        model.addAttribute("pendingBookings", bookingService.listAll().stream()
                .filter(b -> "PENDING".equals(b.getStatus())).count());
        model.addAttribute("knowledgeCount", guideService.listKnowledge().size());
        model.addAttribute("productCount", shopService.allProducts().size());
        model.addAttribute("ctx", "/curator");
        return "curator/home";
    }

    @GetMapping("/attractions")
    public String attractions(Model model) {
        model.addAttribute("items", attractionService.findAll());
        model.addAttribute("ctx", "/curator");
        return "admin/attractions";
    }

    @GetMapping("/attractions/new")
    public String newAttraction(Model model) {
        model.addAttribute("spot", new Attraction());
        model.addAttribute("isEdit", false);
        model.addAttribute("ctx", "/curator");
        return "admin/attraction-form";
    }

    @GetMapping("/attractions/{id}/edit")
    public String editAttraction(@PathVariable Long id, Model model) {
        model.addAttribute("spot", attractionService.findById(id));
        model.addAttribute("isEdit", true);
        model.addAttribute("ctx", "/curator");
        return "admin/attraction-form";
    }

    @PostMapping("/attractions/save")
    public String saveAttraction(@RequestParam(required = false) Long id,
                                 @RequestParam String name, @RequestParam String district,
                                 @RequestParam String category, @RequestParam String level,
                                 @RequestParam String summary, @RequestParam String description,
                                 @RequestParam(required = false) String highlight,
                                 @RequestParam String address, @RequestParam String openTime,
                                 @RequestParam(defaultValue = "0") BigDecimal ticketPrice,
                                 @RequestParam(defaultValue = "120") Integer durationMinutes,
                                 @RequestParam(required = false) String bestSeason,
                                 @RequestParam(required = false) String tags,
                                 @RequestParam(required = false) String imageUrl,
                                 @RequestParam(defaultValue = "false") Boolean featured) {
        Attraction spot = id == null ? new Attraction() : attractionService.findById(id);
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
        return "redirect:/curator/attractions?saved=true";
    }

    @GetMapping("/routes")
    public String routes(Model model) {
        model.addAttribute("items", routeService.findAll());
        model.addAttribute("ctx", "/curator");
        return "admin/routes";
    }

    @GetMapping("/routes/new")
    public String newRoute(Model model) {
        model.addAttribute("route", new TravelRoute());
        model.addAttribute("isEdit", false);
        model.addAttribute("ctx", "/curator");
        return "admin/route-form";
    }

    @GetMapping("/routes/{id}/edit")
    public String editRoute(@PathVariable Long id, Model model) {
        model.addAttribute("route", routeService.findById(id));
        model.addAttribute("isEdit", true);
        model.addAttribute("ctx", "/curator");
        return "admin/route-form";
    }

    @PostMapping("/routes/save")
    public String saveRoute(@RequestParam(required = false) Long id,
                            @RequestParam String title, @RequestParam(required = false) String subtitle,
                            @RequestParam(defaultValue = "1") Integer days, @RequestParam String theme,
                            @RequestParam(defaultValue = "轻松") String difficulty,
                            @RequestParam(defaultValue = "0") BigDecimal price,
                            @RequestParam(required = false) String description,
                            @RequestParam(required = false) String highlights,
                            @RequestParam(required = false) String coverUrl) {
        TravelRoute route = id == null ? new TravelRoute() : routeService.findById(id);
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
        return "redirect:/curator/routes?saved=true";
    }

    @GetMapping("/comments")
    public String comments(Model model) {
        model.addAttribute("pending", commentService.listByStatus("PENDING"));
        model.addAttribute("approved", commentService.listByStatus("APPROVED"));
        model.addAttribute("ctx", "/curator");
        return "admin/comments";
    }

    @PostMapping("/comments/{id}/status")
    public String moderateComment(@PathVariable Long id, @RequestParam String status) {
        commentService.updateStatus(id, status);
        return "redirect:/curator/comments?moderated=true";
    }

    @GetMapping("/bookings")
    public String bookings(Model model) {
        model.addAttribute("items", bookingService.listAll());
        model.addAttribute("ctx", "/curator");
        return "admin/bookings";
    }

    @GetMapping("/knowledge")
    public String knowledge(Model model) {
        model.addAttribute("items", guideService.listKnowledge());
        model.addAttribute("ctx", "/curator");
        return "admin/knowledge";
    }

    @PostMapping("/knowledge/save")
    public String saveKnowledge(@RequestParam(required = false) Long id,
                                @RequestParam String category, @RequestParam String keywords,
                                @RequestParam String stdQuestion, @RequestParam String answer,
                                @RequestParam(required = false) Long attractionId) {
        GuideKnowledge k = new GuideKnowledge();
        k.setId(id);
        k.setCategory(category);
        k.setKeywords(keywords);
        k.setStdQuestion(stdQuestion);
        k.setAnswer(answer);
        k.setAttractionId(attractionId);
        knowledgeService.save(k);
        return "redirect:/curator/knowledge?saved=true";
    }

    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("items", shopService.allProducts());
        model.addAttribute("ctx", "/curator");
        return "admin/products";
    }

    @GetMapping("/products/new")
    public String newProduct(Model model) {
        model.addAttribute("product", new ShopProduct());
        model.addAttribute("isEdit", false);
        model.addAttribute("ctx", "/curator");
        return "admin/product-form";
    }

    @GetMapping("/products/{id}/edit")
    public String editProduct(@PathVariable Long id, Model model) {
        model.addAttribute("product", shopService.getProduct(id));
        model.addAttribute("isEdit", true);
        model.addAttribute("ctx", "/curator");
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
        return "redirect:/curator/products?saved=true";
    }
}
