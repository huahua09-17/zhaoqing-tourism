package com.zhaoqing.tourism.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.site")
public class SiteProperties {
    private String name = "肇庆文旅 · 山水砚都";
    private String author = "何宇华";
    private String course = "Web应用开发综合实践";
    private String studentId = "2520601502";
    private String className = "计算机科学与技术5班";
    private String teacher = "许亚菲";
    private String location = "科创楼103";

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public String getTeacher() { return teacher; }
    public void setTeacher(String teacher) { this.teacher = teacher; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}
