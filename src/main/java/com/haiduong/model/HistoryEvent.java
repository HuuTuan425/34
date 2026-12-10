package com.haiduong.model;

import jakarta.persistence.*;

/** Mốc lịch sử của tỉnh. */
@Entity
@Table(name = "history_events")
public class HistoryEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String period;

    @Column(nullable = false)
    private String title;

    @Column(length = 3000)
    private String content;

    private int sortOrder;

    protected HistoryEvent() {
    }

    public HistoryEvent(String period, String title, String content, int sortOrder) {
        this.period = period;
        this.title = title;
        this.content = content;
        this.sortOrder = sortOrder;
    }

    public Long getId() { return id; }
    public String getPeriod() { return period; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public int getSortOrder() { return sortOrder; }

    public void setPeriod(String period) { this.period = period; }
    public void setTitle(String title) { this.title = title; }
    public void setContent(String content) { this.content = content; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
