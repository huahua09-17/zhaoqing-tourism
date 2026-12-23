package com.zhaoqing.tourism.controller;

import com.zhaoqing.tourism.entity.ShopCart;
import com.zhaoqing.tourism.entity.ShopOrder;
import com.zhaoqing.tourism.entity.ShopProduct;
import com.zhaoqing.tourism.security.CurrentUser;
import com.zhaoqing.tourism.service.ShopService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/shop")
public class ShopController {

    private final ShopService shopService;
    private final CurrentUser currentUser;

    public ShopController(ShopService shopService, CurrentUser currentUser) {
        this.shopService = shopService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String category,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        List<ShopProduct> products = shopService.listProducts(category, keyword);
        Map<String, Long> categoryCounts = new LinkedHashMap<>();
        for (String c : List.of("肇庆裹蒸粽", "端砚与砚雕", "鼎湖山茶", "景区门票", "非遗手作",
                                "伴手礼盒", "时令鲜果", "汤料与药材", "肇庆风味", "地理标志农产", "古城文创")) {
            categoryCounts.put(c, (long) shopService.listProducts(c, null).size());
        }
        model.addAttribute("products", products);
        model.addAttribute("categories", categoryCounts);
        model.addAttribute("category", category == null ? "全部" : category);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("featured", shopService.featuredProducts());
        model.addAttribute("cartCount", currentUser.get().map(u -> shopService.cartCount(u.getId())).orElse(0));
        return "shop/list";
    }

    @GetMapping("/product/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("product", shopService.getProduct(id));
        model.addAttribute("recommend", shopService.featuredProducts());
        model.addAttribute("cartCount", currentUser.get().map(u -> shopService.cartCount(u.getId())).orElse(0));
        return "shop/detail";
    }

    @GetMapping("/cart")
    @PreAuthorize("hasAuthority('shop:buy')")
    public String cart(Model model) {
        List<ShopCart> items = shopService.cartItems(currentUser.require().getId());
        model.addAttribute("items", items);
        model.addAttribute("total", items.stream()
                .map(c -> c.getProduct().getPrice().multiply(BigDecimal.valueOf(c.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("cartCount", shopService.cartCount(currentUser.require().getId()));
        return "shop/cart";
    }

    @PostMapping("/cart/add/{productId}")
    @PreAuthorize("hasAuthority('shop:buy')")
    public String addToCart(@PathVariable Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            @RequestParam(required = false) String redirect) {
        shopService.addToCart(currentUser.require().getId(), productId, quantity);
        return "redirect:" + (redirect != null && redirect.startsWith("/shop") ? redirect : "/shop/cart") + "?added=true";
    }

    @PostMapping("/cart/{id}/quantity")
    @PreAuthorize("hasAuthority('shop:buy')")
    public String updateQuantity(@PathVariable Long id, @RequestParam int quantity) {
        shopService.updateCartQuantity(currentUser.require().getId(), id, quantity);
        return "redirect:/shop/cart";
    }

    @PostMapping("/cart/{id}/remove")
    @PreAuthorize("hasAuthority('shop:buy')")
    public String removeItem(@PathVariable Long id) {
        shopService.removeCartItem(currentUser.require().getId(), id);
        return "redirect:/shop/cart";
    }

    @GetMapping("/checkout")
    @PreAuthorize("hasAuthority('shop:buy')")
    public String checkoutForm(Model model) {
        List<ShopCart> items = shopService.cartItems(currentUser.require().getId());
        if (items.isEmpty()) return "redirect:/shop/cart?empty=true";
        model.addAttribute("items", items);
        model.addAttribute("total", items.stream()
                .map(c -> c.getProduct().getPrice().multiply(BigDecimal.valueOf(c.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("currentName", currentUser.require().getRealName());
        model.addAttribute("currentPhone", currentUser.require().getPhone());
        return "shop/checkout";
    }

    @PostMapping("/checkout")
    @PreAuthorize("hasAuthority('shop:buy')")
    public String checkout(@RequestParam String receiverName,
                           @RequestParam String receiverPhone,
                           @RequestParam String address,
                           @RequestParam(required = false) String remark) {
        ShopOrder order = shopService.checkout(currentUser.require().getId(), receiverName, receiverPhone, address, remark);
        return "redirect:/shop/orders?ordered=" + order.getOrderNo();
    }

    @GetMapping("/orders")
    @PreAuthorize("hasAuthority('shop:buy')")
    public String myOrders(Model model) {
        model.addAttribute("orders", shopService.myOrders(currentUser.require().getId()));
        model.addAttribute("cartCount", shopService.cartCount(currentUser.require().getId()));
        return "shop/orders";
    }
}
