package com.txdyx.common.util;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

/**
 * 缓存包装服务：Cache-Aside + 空值哨兵防穿透 + 互斥重建防击穿 + TTL 抖动防雪崩 + 版本号失效
 *
 * @author Alu
 * @date 2026-12-02
 */
@Component
@RequiredArgsConstructor
public class CacheService {

    private final RedisUtils redisUtils;

    /** 空值哨兵：区分“缓存了 null”与“未缓存” */
    public static final class NullValue implements Serializable {
        public static final NullValue INSTANCE = new NullValue();
    }

    private static final String LOCK_SUFFIX = ":lock";
    private static final Duration LOCK_TTL = Duration.ofSeconds(10);
    private static final Duration NULL_TTL = Duration.ofSeconds(60);

    /**
     * 通用读法：缓存命中直接返回；未命中加锁查库回填；未抢到锁的请求短暂自旋后兜底查库
     *
     * @param key    缓存 key
     * @param ttl    过期时间（自动附加随机抖动）
     * @param loader 查库逻辑（允许返回 null，会以哨兵短 TTL 缓存防穿透）
     */
    @SuppressWarnings("unchecked")
    public <T> T getOrLoad(String key, Duration ttl, Supplier<T> loader) {
        // 1. 读缓存
        Object cached = redisUtils.get(key);
        if (cached != null) {
            return cached instanceof NullValue ? null : (T) cached;
        }
        // 2. 未命中：抢互斥锁，防击穿
        Boolean locked = redisUtils.setIfAbsent(key + LOCK_SUFFIX, "1", LOCK_TTL);
        if (Boolean.TRUE.equals(locked)) {
            try {
                T value = loader.get();
                if (value == null) {
                    // 空值哨兵短 TTL，防穿透
                    redisUtils.set(key, NullValue.INSTANCE, NULL_TTL);
                } else {
                    redisUtils.set(key, value, withJitter(ttl));
                }
                return value;
            } finally {
                redisUtils.delete(key + LOCK_SUFFIX);
            }
        }
        // 3. 未抢到锁：自旋等待持锁者回填（至多 3 次 × 100ms），避免请求全打到数据库
        for (int i = 0; i < 3; i++) {
            sleepQuietly(100);
            Object v = redisUtils.get(key);
            if (v != null) {
                return v instanceof NullValue ? null : (T) v;
            }
        }
        // 4. 兜底：直接查库不缓存，保证可用性优先
        return loader.get();
    }

    /** 主动失效 */
    public void evict(String key) {
        redisUtils.delete(key);
    }

    /** 读取当前版本号（无则 0） */
    public long currentVersion(String verKey) {
        Object v = redisUtils.get(verKey);
        return v == null ? 0L : ((Number) v).longValue();
    }

    /** 版本号自增：写操作后调用，旧版本数据 key 全部失效（等 TTL 回收） */
    public void bumpVersion(String verKey) {
        redisUtils.increment(verKey);
    }

    /** 拼接带版本号的 key：baseKey + ":v" + 当前版本号 */
    public String versionedKey(String verKey, String baseKey) {
        return baseKey + ":v" + currentVersion(verKey);
    }

    /** TTL 附加随机抖动（至多 ttl 的 1/5，上限 60s），防雪崩 */
    private Duration withJitter(Duration ttl) {
        long jitterMs = Math.min(ttl.toMillis() / 5, 60_000);
        if (jitterMs <= 0) {
            return ttl;
        }
        return ttl.plusMillis(ThreadLocalRandom.current().nextLong(jitterMs));
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}