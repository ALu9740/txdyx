package com.txdyx.common.util;

import cn.hutool.core.util.IdUtil;
import com.txdyx.common.exception.BusinessException;
import io.minio.*;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.concurrent.TimeUnit;

/**
 * MinIO 对象存储工具
 *
 * @author Alu
 * @date 2026-10-09
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MinioUtils {

    private final MinioClient minioClient;

    @Value("${minio.bucket-name}")
    private String bucketName;

    /**
     * 上传文件，返回对象名（存库的是对象名，不是完整 URL）
     *
     * @param dir 模块子目录，如 avatar/order/photo
     */
    public String upload(MultipartFile file, String dir) {
        try {
            ensureBucket();
            String original = file.getOriginalFilename();
            String suffix = original != null && original.contains(".")
                    ? original.substring(original.lastIndexOf('.')) : "";
            // 雪花 ID 做对象名，避免重名互相覆盖
            String objectName = dir + "/" + IdUtil.getSnowflakeNextIdStr() + suffix;
            try (InputStream in = file.getInputStream()) {
                minioClient.putObject(PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectName)
                        .stream(in, file.getSize(), -1)
                        .contentType(file.getContentType())
                        .build());
            }
            return objectName;
        } catch (Exception e) {
            log.error("[MinIO] 上传失败", e);
            throw new BusinessException("文件上传失败，请稍后重试");
        }
    }

    /**
     * 获取临时访问 URL（默认 1 小时有效）
     */
    public String getPreviewUrl(String objectName) {
        try {
            return minioClient.getPresignedObjectUrl(
                    io.minio.GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucketName)
                            .object(objectName)
                            .expiry(1, TimeUnit.HOURS)
                            .build());
        } catch (Exception e) {
            log.error("[MinIO] 获取预签名URL失败: {}", objectName, e);
            throw new BusinessException("获取文件访问链接失败");
        }
    }

    public void delete(String objectName) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucketName).object(objectName).build());
        } catch (Exception e) {
            log.error("[MinIO] 删除失败: {}", objectName, e);
            throw new BusinessException("文件删除失败");
        }
    }

    /**
     * 惰性初始化：首次使用时才检查/创建 bucket，避免启动阶段阻塞
     */
    private void ensureBucket() throws Exception {
        boolean exists = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(bucketName).build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            log.info("[MinIO] 创建 bucket: {}", bucketName);
        }
    }
}