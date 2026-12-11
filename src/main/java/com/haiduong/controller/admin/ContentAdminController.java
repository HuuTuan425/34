package com.haiduong.controller.admin;

import com.haiduong.service.ImageService;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

/**
 * Khung chung cho các trang quản trị nội dung (đặc sản, du lịch, nhân vật, lịch sử):
 * danh sách, thêm, sửa, xoá. Mỗi lớp con chỉ khai báo các trường dữ liệu và cách lưu.
 * Các đường dẫn nằm dưới /admin/** nên chỉ ADMIN truy cập được.
 */
public abstract class ContentAdminController<T> {

    /** Một ô nhập trong form. type: text | textarea | number | decimal | url | image (link + tải ảnh lên) */
    public record Field(String name, String label, String type, boolean required, String hint) {
        static Field text(String name, String label, boolean required) {
            return new Field(name, label, "text", required, null);
        }
    }

    /** Một dòng trong bảng danh sách. */
    public record Row(Long id, String title, String subtitle, String publicUrl) {
    }

    protected abstract String label();          // VD: "Đặc sản"

    protected abstract String basePath();       // VD: "/admin/dac-san"

    protected abstract List<Field> fields();

    protected abstract List<T> findAll();

    protected abstract Optional<T> findById(Long id);

    protected abstract T blank();

    protected abstract T save(T item);

    protected abstract void delete(Long id);

    protected abstract Row toRow(T item);

    /** Tên trường bắt buộc chính (để báo lỗi nếu bỏ trống). */
    protected abstract String titleField();

    protected abstract String titleOf(T item);

    /** false nếu mục chỉ được sửa, không thêm / xoá (VD: 12 huyện cố định). */
    protected boolean canCreateAndDelete() {
        return true;
    }

    private void requireCreateAndDelete() {
        if (!canCreateAndDelete()) {
            throw new ResponseStatusException(HttpStatus.METHOD_NOT_ALLOWED);
        }
    }

    private ImageService imageService;

    @Autowired
    void setImageService(ImageService imageService) {
        this.imageService = imageService;
    }

    @InitBinder("item")
    void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
    }

    /** Nạp sẵn đối tượng: trống khi thêm mới, lấy từ CSDL khi sửa. Form chỉ ghi đè các ô được gửi lên. */
    @ModelAttribute("item")
    public T item(@PathVariable(name = "id", required = false) Long id) {
        if (id == null) {
            return blank();
        }
        return findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping
    public String list(Model model) {
        common(model);
        model.addAttribute("rows", findAll().stream().map(this::toRow).toList());
        return "admin/content-list";
    }

    @GetMapping("/moi")
    public String createForm(Model model) {
        requireCreateAndDelete();
        common(model);
        model.addAttribute("formAction", basePath() + "/moi");
        return "admin/content-form";
    }

    @PostMapping("/moi")
    public String create(@ModelAttribute("item") T item, BindingResult result,
                         @RequestParam(name = "imageFile", required = false) MultipartFile imageFile,
                         Model model, RedirectAttributes redirect) {
        requireCreateAndDelete();
        return saveOrShowErrors(item, result, imageFile, model, redirect, basePath() + "/moi");
    }

    @GetMapping("/{id}/sua")
    public String editForm(@PathVariable Long id, Model model) {
        common(model);
        model.addAttribute("editing", true);
        model.addAttribute("formAction", basePath() + "/" + id + "/sua");
        return "admin/content-form";
    }

    @PostMapping("/{id}/sua")
    public String edit(@PathVariable Long id, @ModelAttribute("item") T item, BindingResult result,
                       @RequestParam(name = "imageFile", required = false) MultipartFile imageFile,
                       Model model, RedirectAttributes redirect) {
        model.addAttribute("editing", true);
        return saveOrShowErrors(item, result, imageFile, model, redirect, basePath() + "/" + id + "/sua");
    }

    @PostMapping("/{id}/xoa")
    public String remove(@PathVariable Long id, RedirectAttributes redirect) {
        requireCreateAndDelete();
        delete(id);
        redirect.addFlashAttribute("message", "Đã xoá.");
        return "redirect:" + basePath();
    }

    private String saveOrShowErrors(T item, BindingResult result, MultipartFile imageFile, Model model,
                                    RedirectAttributes redirect, String formAction) {
        String title = titleOf(item);
        if (title == null || title.isBlank()) {
            result.rejectValue(titleField(), "required", "Không được để trống");
        }
        String imageField = fields().stream().filter(f -> "image".equals(f.type())).map(Field::name).findFirst().orElse(null);
        if (!result.hasErrors() && imageField != null && imageFile != null && !imageFile.isEmpty()) {
            try {
                new BeanWrapperImpl(item).setPropertyValue(imageField, imageService.store(imageFile));
            } catch (IllegalArgumentException e) {
                result.rejectValue(imageField, "upload", e.getMessage());
            }
        }
        if (result.hasErrors()) {
            common(model);
            model.addAttribute("formAction", formAction);
            return "admin/content-form";
        }
        T saved = save(item);
        redirect.addFlashAttribute("message", "Đã lưu: " + titleOf(saved));
        return "redirect:" + basePath();
    }

    /** Nối các phần không rỗng bằng " · ". */
    protected static String joinNonNull(String... parts) {
        return java.util.Arrays.stream(parts).filter(x -> x != null && !x.isBlank())
                .collect(java.util.stream.Collectors.joining(" · "));
    }

    private void common(Model model) {
        model.addAttribute("label", label());
        model.addAttribute("basePath", basePath());
        model.addAttribute("fields", fields());
        model.addAttribute("canCreate", canCreateAndDelete());
        if (!model.containsAttribute("editing")) {
            model.addAttribute("editing", false);
        }
    }
}
