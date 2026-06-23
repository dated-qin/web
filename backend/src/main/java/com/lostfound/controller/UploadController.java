package com.lostfound.controller;

import com.lostfound.common.Result;
import com.lostfound.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif");
    private static final long MAX_SIZE = 5 * 1024 * 1024; // 5MB

    private final Path uploadPath;

    public UploadController(@Value("${upload.path:./uploads/}") String uploadPath) {
        // 转为绝对路径，避免被解析到 Tomcat 临时目录
        this.uploadPath = Paths.get(uploadPath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadPath);
        } catch (IOException e) {
            throw new RuntimeException("无法创建上传目录: " + this.uploadPath, e);
        }
    }

    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择文件");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BusinessException("图片大小不能超过5MB");
        }

        // 检查扩展名
        String originalName = file.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf(".") + 1).toLowerCase();
        }
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new BusinessException("仅支持 jpg/png/gif 格式");
        }

        // 生成唯一文件名
        String newName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path dest = uploadPath.resolve(newName);
        file.transferTo(dest.toFile());

        Map<String, String> result = new HashMap<>();
        result.put("url", "/uploads/" + newName);
        return Result.success(result);
    }
}
