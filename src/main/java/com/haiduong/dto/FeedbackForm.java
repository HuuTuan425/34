package com.haiduong.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Dữ liệu form góp ý. */
public class FeedbackForm {

    @Size(max = 100, message = "Tên tối đa 100 ký tự")
    private String name;

    @Size(max = 150, message = "Tối đa 150 ký tự")
    private String contact;

    @Size(max = 300)
    private String pageUrl;

    @NotBlank(message = "Vui lòng nhập nội dung góp ý")
    @Size(min = 10, max = 2000, message = "Nội dung từ 10 đến 2000 ký tự")
    private String message;

    /** Ô ẩn chống spam: người thật để trống, bot tự điền. */
    private String website;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public String getPageUrl() { return pageUrl; }
    public void setPageUrl(String pageUrl) { this.pageUrl = pageUrl; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
}
