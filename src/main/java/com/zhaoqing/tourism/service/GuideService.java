package com.zhaoqing.tourism.service;

import com.zhaoqing.tourism.dto.GuideResponse;
import com.zhaoqing.tourism.entity.*;
import com.zhaoqing.tourism.messaging.MessageBus;
import com.zhaoqing.tourism.repository.*;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 智能导游「小庆」：基于「意图识别 + 知识库检索 + 景点实体匹配 + 用户画像推荐」的混合问答引擎。
 * 全部推理在本地完成，无需外部大模型 API，保证课程演示环境零依赖稳定运行。
 */
@Service
public class GuideService {

    private static final List<String> DEFAULT_QUICK_QUESTIONS = List.of(
            "第一次来肇庆去哪玩？",
            "七星岩门票多少钱？",
            "推荐一条亲子路线",
            "肇庆有什么必吃美食？",
            "什么时候来肇庆最好？"
    );

    private final GuideKnowledgeRepository knowledgeRepository;
    private final GuideConversationRepository conversationRepository;
    private final AttractionRepository attractionRepository;
    private final UserFavoriteRepository favoriteRepository;
    private final VisitLogRepository visitLogRepository;
    private final MessageBus messageBus;

    public GuideService(GuideKnowledgeRepository knowledgeRepository,
                        GuideConversationRepository conversationRepository,
                        AttractionRepository attractionRepository,
                        UserFavoriteRepository favoriteRepository,
                        VisitLogRepository visitLogRepository,
                        MessageBus messageBus) {
        this.knowledgeRepository = knowledgeRepository;
        this.conversationRepository = conversationRepository;
        this.attractionRepository = attractionRepository;
        this.favoriteRepository = favoriteRepository;
        this.visitLogRepository = visitLogRepository;
        this.messageBus = messageBus;
    }

    @Cacheable(value = "guideKnowledge", key = "'all'")
    @Transactional(readOnly = true)
    public List<GuideKnowledge> knowledgeBase() {
        return knowledgeRepository.findAllByOrderByHitCountDesc();
    }

    @Transactional
    public GuideResponse ask(String rawQuestion, String sessionId, SysUser user) {
        String question = rawQuestion == null ? "" : rawQuestion.trim();
        if (question.length() > 500) {
            throw new IllegalArgumentException("提问内容请控制在 500 字以内");
        }
        if (question.isEmpty()) {
            question = "推荐景点";
        }
        String prefix = user != null ? user.getRealName() + "，" : "";
        GuideResponse response = new GuideResponse();
        response.setQuickQuestions(DEFAULT_QUICK_QUESTIONS);

        // 1) 问候意图
        if (Pattern.compile("^(你好|您好|hi|hello|哈喽|在吗|小庆|早上好|下午好)[！!？?。~\\s]*$",
                Pattern.CASE_INSENSITIVE).matcher(question).matches()) {
            response.setIntent("GREETING");
            response.setIntentLabel("友好问候");
            response.setSource("意图规则引擎");
            response.setAnswer(prefix + "您好！我是肇庆智能导游「小庆」～ 我可以为您推荐景点、查询门票与开放时间、规划线路、介绍端砚与裹蒸粽。试着问我「第一次来肇庆去哪玩」吧！");
            response.setRecommendedSpots(attractionRepository.findTop3ByOrderByViewCountDesc());
            persist(question, response, sessionId, user, null);
            return response;
        }

        // 2) 景点实体识别（精确匹配景点名称或去括号简称）
        List<Attraction> allSpots = attractionRepository.findAll();
        Attraction matched = null;
        for (Attraction spot : allSpots) {
            String name = spot.getName();
            String shortName = name.contains("（") ? name.substring(0, name.indexOf("（")) : name;
            if (question.contains(name) || (shortName.length() >= 2 && question.contains(shortName))) {
                matched = spot;
                break;
            }
        }
        if (matched != null) {
            boolean asksTicket = containsAny(question, "门票", "多少钱", "价格", "免费", "收费");
            boolean asksOpen = containsAny(question, "开放", "几点", "时间", "营业");
            StringBuilder sb = new StringBuilder(prefix);
            sb.append("关于【").append(matched.getName()).append("】，小庆为您整理如下：\n");
            if (asksTicket) {
                sb.append("· 门票：")
                  .append(matched.getTicketPrice().compareTo(java.math.BigDecimal.ZERO) == 0
                          ? "免费开放" : "¥" + matched.getTicketPrice().stripTrailingZeros().toPlainString() + "/人")
                  .append("\n");
            }
            sb.append("· 等级：").append(matched.getLevel())
              .append(" ｜ 区域：").append(matched.getDistrict())
              .append(" ｜ 建议游览：").append(matched.getDurationMinutes()).append(" 分钟\n")
              .append("· 开放时间：").append(matched.getOpenTime()).append("\n")
              .append("· 亮点：").append(matched.getHighlight() == null ? matched.getSummary() : matched.getHighlight()).append("\n")
              .append("· 地址：").append(matched.getAddress()).append("\n")
              .append("小庆贴士：").append(matched.getSummary());
            response.setIntent("SPOT_DETAIL");
            response.setIntentLabel("景点详情检索");
            response.setSource("JPA 实体匹配 + 景点知识库");
            response.setAnswer(sb.toString());
            response.setMatchedSpot(matched);
            response.setRecommendedSpots(relatedSpots(matched, allSpots));
            asyncIncreaseHit(null, question);
            persist(question, response, sessionId, user, matched.getId());
            return response;
        }

        // 3) 显式分类词优先（自然风光 / 历史人文 / 岭南美食 / 红色旅游 / 城市休闲）
        for (String exactCategory : List.of("自然风光", "历史人文", "岭南美食", "红色旅游", "城市休闲")) {
            if (question.contains(exactCategory)) {
                List<Attraction> spots = allSpots.stream()
                        .filter(s -> exactCategory.equals(s.getCategory()))
                        .sorted(Comparator.comparing(Attraction::getViewCount, Comparator.reverseOrder()))
                        .limit(3).collect(Collectors.toList());
                response.setIntent("CATEGORY");
                response.setIntentLabel("分类智能推荐");
                response.setSource("JPA 分类检索 + 热度排序");
                response.setAnswer(prefix + "小庆为您精选了「" + exactCategory + "」类热门景点：\n"
                        + spots.stream().map(s -> "· " + s.getName() + "（" + s.getDistrict() + "，" + s.getLevel() + "）— " + s.getSummary())
                                .collect(Collectors.joining("\n"))
                        + "\n点击卡片可查看开放时间、门票与游客评价哦！");
                response.setRecommendedSpots(spots);
                persist(question, response, sessionId, user, spots.isEmpty() ? null : spots.get(0).getId());
                return response;
            }
        }

        // 4) 知识库关键词打分（Caffeine 缓存命中）
        GuideKnowledge best = null;
        int bestScore = 0;
        for (GuideKnowledge knowledge : knowledgeBase()) {
            int score = 0;
            for (String kw : knowledge.getKeywords().split("[,，、\\s]+")) {
                String k = kw.trim();
                if (k.length() >= 1 && question.contains(k)) {
                    score += k.length() >= 2 ? 3 : 1;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = knowledge;
            }
        }
        if (best != null && bestScore >= 2) {
            response.setIntent("KNOWLEDGE");
            response.setIntentLabel("知识库问答（" + best.getCategory() + "）");
            response.setSource("Caffeine 缓存 · 小庆知识库命中");
            response.setAnswer(prefix + best.getAnswer());
            if (best.getAttractionId() != null) {
                attractionRepository.findById(best.getAttractionId()).ifPresent(response::setMatchedSpot);
            }
            response.setRecommendedSpots(attractionRepository.findTop3ByOrderByViewCountDesc());
            response.setQuickQuestions(List.of("七星岩门票多少钱？", "帮我规划路线", "肇庆有什么必吃美食？", "带小朋友去哪玩？", "什么时候来肇庆最好？"));
            asyncIncreaseHit(best.getId(), question);
            persist(question, response, sessionId, user, best.getAttractionId());
            return response;
        }

        // 4) 分类推荐
        Map<String, String> categoryHints = new LinkedHashMap<>();
        categoryHints.put("自然风光", "自然风光");
        categoryHints.put("山水", "自然风光");
        categoryHints.put("历史人文", "历史人文");
        categoryHints.put("古建筑", "历史人文");
        categoryHints.put("美食", "岭南美食");
        categoryHints.put("红色", "红色旅游");
        categoryHints.put("亲子", "城市休闲");
        for (Map.Entry<String, String> entry : categoryHints.entrySet()) {
            if (question.contains(entry.getKey())) {
                List<Attraction> spots = allSpots.stream()
                        .filter(s -> entry.getValue().equals(s.getCategory()))
                        .sorted(Comparator.comparing(Attraction::getViewCount, Comparator.reverseOrder()))
                        .limit(3).collect(Collectors.toList());
                response.setIntent("CATEGORY");
                response.setIntentLabel("分类智能推荐");
                response.setSource("JPA 分类检索 + 热度排序");
                response.setAnswer(prefix + "小庆为您精选了「" + entry.getValue() + "」类热门景点：\n"
                        + spots.stream().map(s -> "· " + s.getName() + "（" + s.getDistrict() + "，" + s.getLevel() + "）— " + s.getSummary())
                                .collect(Collectors.joining("\n"))
                        + "\n点击卡片可查看开放时间、门票与游客评价哦！");
                response.setRecommendedSpots(spots);
                persist(question, response, sessionId, user, spots.isEmpty() ? null : spots.get(0).getId());
                return response;
            }
        }

        // 5) 个性化兜底推荐（结合收藏与浏览足迹）
        List<Attraction> personalized = personalize(user, allSpots);
        response.setIntent("RECOMMEND");
        response.setIntentLabel("个性化推荐");
        response.setSource("用户画像（收藏/足迹）+ 热度模型");
        String personalNote = user != null
                ? "结合您的收藏与浏览足迹，" : "根据肇庆景区热度，";
        response.setAnswer(prefix + personalNote + "小庆推荐以下亮点：\n"
                + personalized.stream().map(s -> "· " + s.getName() + " — " + s.getSummary())
                        .collect(Collectors.joining("\n"))
                + "\n您也可以直接问我具体景点、门票、路线、美食或交通问题！");
        response.setRecommendedSpots(personalized);
        persist(question, response, sessionId, user, personalized.isEmpty() ? null : personalized.get(0).getId());
        return response;
    }

    private boolean containsAny(String text, String... words) {
        for (String w : words) {
            if (text.contains(w)) return true;
        }
        return false;
    }

    private List<Attraction> relatedSpots(Attraction target, List<Attraction> all) {
        return all.stream()
                .filter(s -> !s.getId().equals(target.getId()))
                .sorted(Comparator.comparingInt((Attraction s) ->
                        s.getCategory().equals(target.getCategory()) ? 0 : 1)
                        .thenComparing(Attraction::getViewCount, Comparator.reverseOrder()))
                .limit(3).collect(Collectors.toList());
    }

    private List<Attraction> personalize(SysUser user, List<Attraction> all) {
        if (user != null) {
            Set<Long> favIds = favoriteRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                    .stream().map(f -> f.getAttraction().getId()).collect(Collectors.toSet());
            Set<Long> visitIds = visitLogRepository.findTop20ByUserIdOrderByCreatedAtDesc(user.getId())
                    .stream().map(VisitLog::getAttractionId).collect(Collectors.toSet());
            List<Attraction> personalized = all.stream()
                    .filter(s -> !favIds.contains(s.getId()))
                    .sorted(Comparator.comparingInt((Attraction s) -> visitIds.contains(s.getId()) ? 0 : 1)
                            .thenComparing(Attraction::getViewCount, Comparator.reverseOrder()))
                    .limit(3).collect(Collectors.toList());
            if (!personalized.isEmpty()) return personalized;
        }
        return attractionRepository.findTop3ByOrderByViewCountDesc();
    }

    private void persist(String question, GuideResponse response, String sessionId, SysUser user, Long spotId) {
        GuideConversation conv = new GuideConversation();
        conv.setQuestion(question);
        conv.setAnswer(response.getAnswer());
        conv.setIntent(response.getIntent());
        conv.setMatchedSpotId(spotId);
        conv.setSessionId(sessionId == null || sessionId.isBlank() ? "guest" : sessionId);
        conv.setUserId(user == null ? null : user.getId());
        conversationRepository.save(conv);

        try {
            messageBus.publish("guide.chat", String.format(
                    "{\"userId\":%s,\"intent\":\"%s\",\"question\":\"%s\"}",
                    user == null ? "null" : user.getId(),
                    response.getIntent(),
                    question.replace("\"", "'").substring(0, Math.min(120, question.length()))));
        } catch (Exception ignored) {
            // 消息投递失败不影响主问答链路
        }
    }

    @Async("taskExecutor")
    @Transactional
    public void asyncIncreaseHit(Long knowledgeId, String question) {
        if (knowledgeId != null) {
            knowledgeRepository.findById(knowledgeId).ifPresent(k -> {
                k.setHitCount((k.getHitCount() == null ? 0 : k.getHitCount()) + 1);
                knowledgeRepository.save(k);
            });
        }
    }

    @Transactional(readOnly = true)
    public List<GuideKnowledge> listKnowledge() {
        return knowledgeRepository.findAllByOrderByHitCountDesc();
    }

    @Transactional(readOnly = true)
    public List<GuideConversation> history(String sessionId, Long userId) {
        if (userId != null) {
            return conversationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream().limit(30).toList();
        }
        return conversationRepository.findBySessionIdOrderByCreatedAtAsc(sessionId == null ? "guest" : sessionId);
    }
}
