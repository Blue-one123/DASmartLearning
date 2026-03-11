package com.smartlearning.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "badges")
public class Badge {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 100)
    private String name; // Tên huy hiệu: "Nhà toán học", "Chiến binh chính tả"
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    private String icon; // URL icon huy hiệu
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BadgeType type;
    
    @Column(columnDefinition = "TEXT")
    private String criteria; // Tiêu chí đạt huy hiệu (JSON)
    
    @OneToMany(mappedBy = "badge", cascade = CascadeType.ALL)
    private Set<StudentBadge> studentBadges = new HashSet<>();
    
    public enum BadgeType {
        ACHIEVEMENT,  // Thành tích
        STREAK,       // Chuỗi ngày học
        MASTERY,      // Thành thạo môn học
        SOCIAL        // Tương tác xã hội
    }

    // Constructors
    public Badge() {
    }

    public Badge(Long id, String name, String description, String icon, BadgeType type, 
                 String criteria, Set<StudentBadge> studentBadges) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.type = type;
        this.criteria = criteria;
        this.studentBadges = studentBadges;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public BadgeType getType() {
        return type;
    }

    public void setType(BadgeType type) {
        this.type = type;
    }

    public String getCriteria() {
        return criteria;
    }

    public void setCriteria(String criteria) {
        this.criteria = criteria;
    }

    public Set<StudentBadge> getStudentBadges() {
        return studentBadges;
    }

    public void setStudentBadges(Set<StudentBadge> studentBadges) {
        this.studentBadges = studentBadges;
    }
}
