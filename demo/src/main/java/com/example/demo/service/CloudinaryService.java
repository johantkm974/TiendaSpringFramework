package com.example.demo.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public CloudinaryService(
            @Value("${cloudinary.cloud-name}") String cloudName,
            @Value("${cloudinary.api-key}") String apiKey,
            @Value("${cloudinary.api-secret}") String apiSecret) {
        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret
        ));
    }

    public String subirImagen(MultipartFile file) throws IOException {
        Map<String, Object> result = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap("folder", "sistema_ventas")
        );
        return result.get("secure_url").toString();
    }

    public void eliminarImagen(String url) throws IOException {
        if (url != null && url.contains("cloudinary")) {
            String publicId = extraerPublicId(url);
            if (publicId != null) {
                cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            }
        }
    }

    private String extraerPublicId(String url) {
        try {
            String[] parts = url.split("/");
            int uploadIndex = -1;
            for (int i = 0; i < parts.length; i++) {
                if (parts[i].equals("upload")) {
                    uploadIndex = i;
                    break;
                }
            }
            if (uploadIndex == -1 || uploadIndex + 1 >= parts.length) return null;

            StringBuilder publicId = new StringBuilder();
            for (int i = uploadIndex + 1; i < parts.length; i++) {
                if (i > uploadIndex + 1) publicId.append("/");
                publicId.append(parts[i]);
            }
            String result = publicId.toString();
            int dotIndex = result.lastIndexOf('.');
            if (dotIndex > 0) {
                result = result.substring(0, dotIndex);
            }
            return result;
        } catch (Exception e) {
            return null;
        }
    }
}
