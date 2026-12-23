package com.zhaoqing.tourism.controller;

import com.zhaoqing.tourism.dto.GuideResponse;
import com.zhaoqing.tourism.entity.GuideConversation;
import com.zhaoqing.tourism.entity.SysUser;
import com.zhaoqing.tourism.security.CurrentUser;
import com.zhaoqing.tourism.service.GuideService;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/guide")
public class GuideController {

    private final GuideService guideService;
    private final CurrentUser currentUser;

    public GuideController(GuideService guideService, CurrentUser currentUser) {
        this.guideService = guideService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public String chatPage(Model model) {
        SysUser user = currentUser.get().orElse(null);
        model.addAttribute("history", user != null
                ? guideService.history(null, user.getId())
                : guideService.history("guest", null));
        model.addAttribute("knowledge", guideService.listKnowledge());
        model.addAttribute("quickQuestions", List.of(
                "第一次来肇庆去哪玩？", "七星岩门票多少钱？", "推荐一条亲子路线",
                "肇庆有什么必吃美食？", "什么时候来肇庆最好？"));
        return "guide/chat";
    }

    @ResponseBody
    @PostMapping(value = "/ask", produces = MediaType.APPLICATION_JSON_VALUE)
    public GuideResponse askPost(@RequestParam String question,
                                 @RequestParam(required = false) String sessionId) {
        return guideService.ask(question, sessionId, currentUser.get().orElse(null));
    }

    @ResponseBody
    @GetMapping(value = "/ask", produces = MediaType.APPLICATION_JSON_VALUE)
    public GuideResponse askGet(@RequestParam String question,
                                @RequestParam(required = false) String sessionId) {
        return guideService.ask(question, sessionId, currentUser.get().orElse(null));
    }
}
