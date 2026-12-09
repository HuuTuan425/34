package com.haiduong.model;

import jakarta.persistence.*;

/** Số liệu tổng quan (diện tích, dân số, ...). */
@Entity
@Table(name = "province_facts")
public class ProvinceFact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String label;

    @Column(name = "fact_value", nullable = false)
    private String value;

    private String note;

    private int sortOrder;

    protected ProvinceFact() {
    }

    public ProvinceFact(String label, String value, String note, int sortOrder) {
        this.label = label;
        this.value = value;
        this.note = note;
        this.sortOrder = sortOrder;
    }

    public Long getId() { return id; }
    public String getLabel() { return label; }
    public String getValue() { return value; }
    public String getNote() { return note; }
    public int getSortOrder() { return sortOrder; }
}
