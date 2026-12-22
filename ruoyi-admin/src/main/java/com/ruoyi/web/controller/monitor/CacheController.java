package com.ruoyi.web.controller.monitor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysCache;

/**
 * 缓存监控
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/monitor/cache")
public class CacheController
{
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private static final Set<String> ALLOWED_CACHE_PREFIXES = Set.of(
            CacheConstants.LOGIN_TOKEN_KEY,
            CacheConstants.SYS_CONFIG_KEY,
            CacheConstants.SYS_DICT_KEY,
            CacheConstants.CAPTCHA_CODE_KEY,
            CacheConstants.REPEAT_SUBMIT_KEY,
            CacheConstants.RATE_LIMIT_KEY,
            CacheConstants.PWD_ERR_CNT_KEY
    );

    private final static List<SysCache> caches = new ArrayList<SysCache>();
    static
    {
        caches.add(new SysCache(CacheConstants.LOGIN_TOKEN_KEY, "用户信息"));
        caches.add(new SysCache(CacheConstants.SYS_CONFIG_KEY, "配置信息"));
        caches.add(new SysCache(CacheConstants.SYS_DICT_KEY, "数据字典"));
        caches.add(new SysCache(CacheConstants.CAPTCHA_CODE_KEY, "验证码"));
        caches.add(new SysCache(CacheConstants.REPEAT_SUBMIT_KEY, "防重提交"));
        caches.add(new SysCache(CacheConstants.RATE_LIMIT_KEY, "限流处理"));
        caches.add(new SysCache(CacheConstants.PWD_ERR_CNT_KEY, "密码错误次数"));
    }

    private static boolean isAllowedPrefix(String cacheName)
    {
        if (StringUtils.isEmpty(cacheName))
        {
            return false;
        }
        String normalized = cacheName.endsWith(":") ? cacheName : (cacheName + ":");
        return ALLOWED_CACHE_PREFIXES.contains(normalized);
    }

    private static boolean isAllowedKey(String cacheKey)
    {
        if (StringUtils.isEmpty(cacheKey) || cacheKey.contains("*"))
        {
            return false;
        }
        return ALLOWED_CACHE_PREFIXES.stream().anyMatch(cacheKey::startsWith);
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @GetMapping()
    public AjaxResult getInfo() throws Exception
    {
        Properties info = (Properties) redisTemplate.execute((RedisCallback<Object>) connection -> connection.info());
        Properties commandStats = (Properties) redisTemplate.execute((RedisCallback<Object>) connection -> connection.info("commandstats"));
        Object dbSize = redisTemplate.execute((RedisCallback<Object>) connection -> connection.dbSize());

        Map<String, Object> result = new HashMap<>(3);
        result.put("info", info);
        result.put("dbSize", dbSize);

        List<Map<String, String>> pieList = new ArrayList<>();
        if (commandStats != null)
        {
            commandStats.stringPropertyNames().forEach(key -> {
                Map<String, String> data = new HashMap<>(2);
                String property = commandStats.getProperty(key);
                data.put("name", StringUtils.removeStart(key, "cmdstat_"));
                data.put("value", StringUtils.substringBetween(property, "calls=", ",usec"));
                pieList.add(data);
            });
        }
        result.put("commandStats", pieList);
        return AjaxResult.success(result);
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @GetMapping("/getNames")
    public AjaxResult cache()
    {
        return AjaxResult.success(caches);
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @GetMapping("/getKeys/{cacheName}")
    public AjaxResult getCacheKeys(@PathVariable String cacheName)
    {
        if (!isAllowedPrefix(cacheName))
        {
            return AjaxResult.error("禁止跨命名空间扫描非管理台缓存键（保护钱包引擎区块游标与分布式锁）");
        }
        String prefix = cacheName.endsWith(":") ? cacheName : (cacheName + ":");
        Set<String> cacheKeys = redisTemplate.keys(prefix + "*");
        return AjaxResult.success(cacheKeys != null ? new TreeSet<>(cacheKeys) : new TreeSet<>());
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @GetMapping("/getValue/{cacheName}/{cacheKey}")
    public AjaxResult getCacheValue(@PathVariable String cacheName, @PathVariable String cacheKey)
    {
        if (!isAllowedPrefix(cacheName) || !isAllowedKey(cacheKey))
        {
            return AjaxResult.error("禁止读取非管理台白名单缓存键");
        }
        // 敏感会话令牌脱敏保护，防止普通监控员窃取超级管理员会话详情
        if (cacheKey.startsWith(CacheConstants.LOGIN_TOKEN_KEY))
        {
            return AjaxResult.success(new SysCache(cacheName, cacheKey, "[REDACTED SESSION PAYLOAD]"));
        }
        String cacheValue = redisTemplate.opsForValue().get(cacheKey);
        SysCache sysCache = new SysCache(cacheName, cacheKey, cacheValue);
        return AjaxResult.success(sysCache);
    }

    @PreAuthorize("@ss.hasRole('admin')")
    @DeleteMapping("/clearCacheName/{cacheName}")
    public AjaxResult clearCacheName(@PathVariable String cacheName)
    {
        if (!isAllowedPrefix(cacheName))
        {
            return AjaxResult.error("禁止清理非管理台白名单缓存命名空间（保护钱包引擎区块游标与分布式锁）");
        }
        String prefix = cacheName.endsWith(":") ? cacheName : (cacheName + ":");
        Collection<String> cacheKeys = redisTemplate.keys(prefix + "*");
        if (cacheKeys != null && !cacheKeys.isEmpty())
        {
            redisTemplate.delete(cacheKeys);
        }
        return AjaxResult.success();
    }

    @PreAuthorize("@ss.hasRole('admin')")
    @DeleteMapping("/clearCacheKey/{cacheKey}")
    public AjaxResult clearCacheKey(@PathVariable String cacheKey)
    {
        if (!isAllowedKey(cacheKey))
        {
            return AjaxResult.error("禁止删除非管理台白名单缓存键");
        }
        redisTemplate.delete(cacheKey);
        return AjaxResult.success();
    }

    /**
     * 仅清理管理中台自身的 6 类配置/字典/限流缓存（严格禁止 KEYS * 清空共享 Redis 中的钱包区块高度游标、地址池与 Redisson 分布式提现锁！）
     */
    @PreAuthorize("@ss.hasRole('admin')")
    @DeleteMapping("/clearCacheAll")
    public AjaxResult clearCacheAll()
    {
        for (String prefix : ALLOWED_CACHE_PREFIXES)
        {
            if (CacheConstants.LOGIN_TOKEN_KEY.equals(prefix))
            {
                continue;
            }
            Collection<String> cacheKeys = redisTemplate.keys(prefix + "*");
            if (cacheKeys != null && !cacheKeys.isEmpty())
            {
                redisTemplate.delete(cacheKeys);
            }
        }
        return AjaxResult.success();
    }
}
