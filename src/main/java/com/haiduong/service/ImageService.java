package com.haiduong.service;

import com.haiduong.model.StoredImage;
import com.haiduong.repository.StoredImageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

/** Lưu và đọc ảnh tải lên. Chỉ nhận JPEG, PNG, WebP, GIF (kiểm tra theo nội dung file, không tin phần mở rộng). */
@Service
public class ImageService {

    private final StoredImageRepository repository;

    public ImageService(StoredImageRepository repository) {
        this.repository = repository;
    }

    /** Lưu ảnh, trả về đường dẫn dạng /anh/{id}. Ném IllegalArgumentException kèm lời nhắn tiếng Việt nếu không hợp lệ. */
    @Transactional
    public String store(MultipartFile file) {
        if (file.getSize() > StoredImage.MAX_BYTES) {
            throw new IllegalArgumentException("Ảnh quá lớn (tối đa 3 MB). Hãy thu nhỏ ảnh rồi tải lại.");
        }
        byte[] data;
        try {
            data = file.getBytes();
        } catch (IOException e) {
            throw new IllegalArgumentException("Không đọc được file ảnh.");
        }
        String type = detectType(data);
        if (type == null) {
            throw new IllegalArgumentException("Chỉ nhận ảnh JPG, PNG, WebP hoặc GIF.");
        }
        String name = file.getOriginalFilename();
        if (name != null && name.length() > 200) {
            name = name.substring(name.length() - 200);
        }
        return "/anh/" + repository.save(new StoredImage(type, data, name)).getId();
    }

    @Transactional(readOnly = true)
    public Optional<StoredImage> find(Long id) {
        return repository.findById(id).map(img -> {
            img.getData(); // nạp dữ liệu trong giao dịch
            return img;
        });
    }

    /** Nhận dạng ảnh theo "magic bytes". */
    static String detectType(byte[] d) {
        if (d == null || d.length < 12) {
            return null;
        }
        if ((d[0] & 0xFF) == 0xFF && (d[1] & 0xFF) == 0xD8 && (d[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        if ((d[0] & 0xFF) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G') {
            return "image/png";
        }
        if (d[0] == 'G' && d[1] == 'I' && d[2] == 'F' && d[3] == '8') {
            return "image/gif";
        }
        if (d[0] == 'R' && d[1] == 'I' && d[2] == 'F' && d[3] == 'F' && d[8] == 'W' && d[9] == 'E' && d[10] == 'B' && d[11] == 'P') {
            return "image/webp";
        }
        return null;
    }
}
