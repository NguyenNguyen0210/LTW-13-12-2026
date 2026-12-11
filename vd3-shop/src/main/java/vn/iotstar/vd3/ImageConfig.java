package vn.iotstar.vd3;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
class ImageConfig {
    @Bean
    @Profile("demo")
    LocalImages localImages(@Value("${app.upload-dir:uploads}") String directory) throws IOException {
        Path path = Path.of(directory).toAbsolutePath().normalize();
        Files.createDirectories(path);
        return new LocalImages(path);
    }

    @Bean
    @Profile("!demo")
    ProductImages cloudImages(@Value("${CLOUDINARY_CLOUD_NAME:}") String cloud,
                              @Value("${CLOUDINARY_API_KEY:}") String key,
                              @Value("${CLOUDINARY_API_SECRET:}") String secret) {
        return new CloudImages(new Cloudinary(ObjectUtils.asMap("cloud_name", cloud, "api_key", key,
                "api_secret", secret, "secure", true)));
    }

    private record LocalImages(Path directory) implements ProductImages, WebMvcConfigurer {
        @Override
        public void addResourceHandlers(ResourceHandlerRegistry registry) {
            String location = directory.toUri().toString();
            registry.addResourceHandler("/uploads/**").addResourceLocations(location.endsWith("/") ? location : location + "/");
        }

        @Override
        public StoredImage upload(MultipartFile file) {
            try {
                byte[] bytes = file.getBytes();
                String key = UUID.randomUUID() + extension(bytes);
                Files.write(directory.resolve(key), bytes);
                return new StoredImage("/uploads/" + key, key);
            } catch (IOException exception) {
                throw new IllegalStateException("Không thể lưu ảnh.", exception);
            }
        }

        @Override
        public void delete(String key) {
            try {
                Files.deleteIfExists(directory.resolve(key));
            } catch (IOException exception) {
                throw new IllegalStateException("Không thể xóa ảnh.", exception);
            }
        }
    }

    private record CloudImages(Cloudinary client) implements ProductImages {
        @Override
        public StoredImage upload(MultipartFile file) {
            try {
                byte[] bytes = file.getBytes();
                extension(bytes);
                Map<?, ?> result = client.uploader().upload(bytes, ObjectUtils.asMap(
                        "resource_type", "image", "folder", "spring-security-vd3"));
                return new StoredImage((String) result.get("secure_url"), (String) result.get("public_id"));
            } catch (IOException | RuntimeException exception) {
                throw new IllegalArgumentException("Không thể tải ảnh lên Cloudinary.", exception);
            }
        }

        @Override
        public void delete(String key) {
            try {
                client.uploader().destroy(key, ObjectUtils.asMap("resource_type", "image", "invalidate", true));
            } catch (IOException exception) {
                throw new IllegalStateException("Không thể xóa ảnh Cloudinary.", exception);
            }
        }
    }

    private static String extension(byte[] bytes) {
        if (bytes.length >= 8 && (bytes[0] & 0xff) == 0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G') {
            return ".png";
        }
        if (bytes.length >= 3 && (bytes[0] & 0xff) == 0xff && (bytes[1] & 0xff) == 0xd8
                && (bytes[2] & 0xff) == 0xff) {
            return ".jpg";
        }
        throw new IllegalArgumentException("Vui lòng chọn ảnh PNG hoặc JPEG.");
    }
}
