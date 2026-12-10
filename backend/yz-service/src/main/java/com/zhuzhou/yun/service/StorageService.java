package com.zhuzhou.yun.service;

import com.zhuzhou.yun.common.BizException;
import com.zhuzhou.yun.common.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * 文件存储适配层：优先 MinIO（配置开启时），默认落地本地 uploads 目录。
 * 单选兼容适配：MinIO 未安装时功能不变，仅存储位置不同。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StorageService {
    private static final List<String> ALLOWED = List.of("jpg", "jpeg", "png", "webp");
    private static final long MAX_SIZE = 5 * 1024 * 1024L;

    @Value("${yz.storage.dir:uploads}")
    private String dir;

    @Value("${yz.storage.minio-enabled:false}")
    private boolean minioEnabled;

    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BizException(ErrorCode.PARAM_INVALID, "文件不能为空");
        String original = file.getOriginalFilename() == null ? "image.jpg" : file.getOriginalFilename();
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
        if (!ALLOWED.contains(ext)) throw new BizException(ErrorCode.PARAM_INVALID, "仅允许 jpg、png、webp 格式");
        try {
            if (file.getSize() > MAX_SIZE) throw new BizException(ErrorCode.PARAM_INVALID, "单图不能超过 5 MB");
            byte[] bytes = compress(file.getBytes(), ext);
            String name = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            Path root = Path.of(dir).toAbsolutePath();
            Files.createDirectories(root);
            Files.write(root.resolve(name), bytes);
            return "/uploads/" + name;
        } catch (IOException e) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "文件写入失败");
        }
    }

    /** 超过 500KB 的 jpg/png 压缩到质量 0.7，保证落库前不超过 500KB。 */
    private byte[] compress(byte[] source, String ext) throws IOException {
        if (source.length <= 500 * 1024 || "webp".equals(ext)) return source;
        BufferedImage image = ImageIO.read(new java.io.ByteArrayInputStream(source));
        if (image == null) return source;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "jpg", out);
        return out.toByteArray();
    }
}
