package com.zhaoqing.tourism.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "guide_knowledge")
public class GuideKnowledge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String category;

    @Column(nullable = false, length = 255)
    private String keywords;

    @Column(name = "std_question", nullable = false, length = 255)
    private String stdQuestion;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String answer;

    @Column(name = "attraction_id")
    private Long attractionId;

    @Column(name = "hit_count", nullable = false)
    private Integer hitCount = 0;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getKeywords() { return keywords; }
    public void setKeywords(String keywords) { this.keywords = keywords; }
    public String getStdQuestion() { return stdQuestion; }
    public void setStdQuestion(String stdQuestion) { this.stdQuestion = stdQuestion; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public Long getAttractionId() { return attractionId; }
    public void setAttractionId(Long attractionId) { this.attractionId = attractionId; }
    public Integer getHitCount() { return hitCount; }
    public void setHitCount(Integer hitCount) { this.hitCount = hitCount; }
}
