package com.dorm.util;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redis謫堺ｽ懷ｷ･蜈ｷ邀ｻ 窶・蟆∬｣・edisTemplate蟶ｸ逕ｨ謫堺ｽ・
 */
@Component
public class RedisUtil {

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisUtil(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /** 隶ｾ鄂ｮ郛灘ｭ假ｼ亥ｸｦ霑・悄譌ｶ髣ｴ/遘抵ｼ・*/
    public void set(String key, Object value, long timeoutSeconds) {
        redisTemplate.opsForValue().set(key, value, timeoutSeconds, TimeUnit.SECONDS);
    }

    /** 闔ｷ蜿也ｼ灘ｭ・*/
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    /** 闔ｷ蜿門ｭ礼ｬｦ荳ｲ郛灘ｭ・*/
    public String getString(String key) {
        Object val = redisTemplate.opsForValue().get(key);
        return val != null ? val.toString() : null;
    }

    /** 蛻髯､郛灘ｭ・*/
    public Boolean delete(String key) {
        return redisTemplate.delete(key);
    }

    /** 蛻､譁ｭkey譏ｯ蜷ｦ蟄伜惠 */
    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    /** 隶ｾ鄂ｮ霑・悄譌ｶ髣ｴ */
    public Boolean expire(String key, long timeoutSeconds) {
        return redisTemplate.expire(key, timeoutSeconds, TimeUnit.SECONDS);
    }

    /** 閾ｪ蠅・*/
    public Long increment(String key) {
        return redisTemplate.opsForValue().increment(key);
    }

    /** 闔ｷ蜿門黄菴呵ｿ・悄譌ｶ髣ｴ/遘・*/
    public Long getExpire(String key) {
        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
    }
}
