package com.zhaoqing.tourism.controller;

import com.zhaoqing.tourism.entity.Attraction;
import com.zhaoqing.tourism.entity.AttractionComment;
import com.zhaoqing.tourism.entity.SysUser;
import com.zhaoqing.tourism.security.CurrentUser;
import com.zhaoqing.tourism.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/attractions")
public class AttractionController {

    private final AttractionService attractionService;
    private final FavoriteService favoriteService;
    private final CommentService commentService;
    private final TrackingService trackingService;
    private final CurrentUser currentUser;

    public AttractionController(AttractionService attractionService, FavoriteService favoriteService,
                                CommentService commentService, TrackingService trackingService,
                                CurrentUser currentUser) {
        this.attractionService = attractionService;
        this.favoriteService = favoriteService;
        this.commentService = commentService;
        this.trackingService = trackingService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String category,
                       @RequestParam(required = false) String district,
                       Model model) {
        model.addAttribute("spots", attractionService.search(keyword, category, district));
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        model.addAttribute("district", district);
        model.addAttribute("categories", List.of("自然风光", "历史人文", "城市休闲", "红色旅游", "岭南美食"));
        model.addAttribute("districts", List.of("端州区", "鼎湖区", "高要区", "德庆县", "封开县", "广宁县", "四会市", "怀集县"));
        return "attractions/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, HttpServletRequest request, HttpSession session) {
        Attraction spot = attractionService.findById(id);
        if (spot == null) {
            throw new IllegalArgumentException("该景点不存在或已下架");
        }
        SysUser user = currentUser.get().orElse(null);
        trackingService.recordVisit(id, user == null ? null : user.getId(), session.getId());
        model.addAttribute("spot", spot);
        model.addAttribute("comments", commentService.listApproved(id));
        model.addAttribute("isFavorite", favoriteService.isFavorite(user == null ? null : user.getId(), id));
        model.addAttribute("related", attractionService.hot(4));
        return "attractions/detail";
    }

    @PostMapping("/{id}/favorite")
    @PreAuthorize("hasAuthority('favorite:manage')")
    public String toggleFavorite(@PathVariable Long id, HttpServletRequest request) {
        SysUser user = currentUser.require();
        favoriteService.toggle(user.getId(), id);
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null && referer.contains("/attractions/") ? referer : "/attractions/" + id);
    }

    @PostMapping("/{id}/comments")
    @PreAuthorize("hasAuthority('comment:create')")
    public String addComment(@PathVariable Long id,
                             @RequestParam String content,
                             @RequestParam(defaultValue = "5") Integer rating) {
        SysUser user = currentUser.require();
        commentService.publish(id, user, content, rating);
        return "redirect:/attractions/" + id + "?commented=true";
    }
}
