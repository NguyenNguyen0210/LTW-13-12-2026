package vn.iotstar.vd3;

import org.springframework.web.multipart.MultipartFile;

interface ProductImages {
    record StoredImage(String url, String key) {}

    StoredImage upload(MultipartFile file);
    void delete(String key);
}
