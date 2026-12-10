package com.haiduong.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Góp ý / báo sai sót do người xem gửi. */
@Entity
@Table(name = "feedback")
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100)
    private String name;

    /** Email hoặc số điện thoại (không bắt buộc). */
    @Column(length = 150)
    private String contact;

    /** Trang người xem đang góp ý. */
    @Column(length = 300)
    private String pageUrl;

    @Column(nullable = false, length = 2000)
    private String message;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private boolean handled;

    protected Feedback() {
    }

    public Feedback(String name, String contact, String pageUrl, String message) {
        this.name = name;
        this.contact = contact;
        this.pageUrl = pageUrl;
        this.message = message;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getContact() { return contact; }
    public String getPageUrl() { return pageUrl; }
    public String getMessage() { return message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isHandled() { return handled; }

    public void toggleHandled() {
        this.handled = !this.handled;
    }
}
