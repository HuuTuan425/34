package com.haiduong.model;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Ảnh do quản trị viên tải lên, lưu thẳng trong CSDL (Render gói miễn phí xoá file trên đĩa mỗi lần khởi động lại).
 * Phục vụ tại /anh/{id}.
 */
@Entity
@Table(name = "stored_images")
public class StoredImage {

    /** Tối đa 3 MB mỗi ảnh. */
    public static final int MAX_BYTES = 3 * 1024 * 1024;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String contentType;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(nullable = false, length = MAX_BYTES + 1024)
    private byte[] data;

    @Column(length = 200)
    private String originalName;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected StoredImage() {
    }

    public StoredImage(String contentType, byte[] data, String originalName) {
        this.contentType = contentType;
        this.data = data;
        this.originalName = originalName;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getContentType() { return contentType; }
    public byte[] getData() { return data; }
    public String getOriginalName() { return originalName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
