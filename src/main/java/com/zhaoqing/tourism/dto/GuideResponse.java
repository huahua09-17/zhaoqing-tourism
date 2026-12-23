package com.zhaoqing.tourism.dto;

import com.zhaoqing.tourism.entity.Attraction;

import java.util.ArrayList;
import java.util.List;

public class GuideResponse {

    private String answer;
    private String intent;
    private String intentLabel;
    private String source;
    private Attraction matchedSpot;
    private List<Attraction> recommendedSpots = new ArrayList<>();
    private List<String> quickQuestions = new ArrayList<>();

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public String getIntent() { return intent; }
    public void setIntent(String intent) { this.intent = intent; }
    public String getIntentLabel() { return intentLabel; }
    public void setIntentLabel(String intentLabel) { this.intentLabel = intentLabel; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public Attraction getMatchedSpot() { return matchedSpot; }
    public void setMatchedSpot(Attraction matchedSpot) { this.matchedSpot = matchedSpot; }
    public List<Attraction> getRecommendedSpots() { return recommendedSpots; }
    public void setRecommendedSpots(List<Attraction> recommendedSpots) { this.recommendedSpots = recommendedSpots; }
    public List<String> getQuickQuestions() { return quickQuestions; }
    public void setQuickQuestions(List<String> quickQuestions) { this.quickQuestions = quickQuestions; }
}
