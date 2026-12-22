package com.ruoyi.common.utils.file;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import org.apache.poi.util.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.utils.StringUtils;

/**
 * 图片处理工具类
 *
 * @author ruoyi
 */
public class ImageUtils
{
    private static final Logger log = LoggerFactory.getLogger(ImageUtils.class);

    public static byte[] getImage(String imagePath)
    {
        InputStream is = getFile(imagePath);
        if (is == null)
        {
            return null;
        }
        try
        {
            return IOUtils.toByteArray(is);
        }
        catch (Exception e)
        {
            log.error("图片加载异常", e);
            return null;
        }
        finally
        {
            IOUtils.closeQuietly(is);
        }
    }

    public static InputStream getFile(String imagePath)
    {
        try
        {
            byte[] result = readFile(imagePath);
            if (result == null)
            {
                return null;
            }
            result = Arrays.copyOf(result, result.length);
            return new ByteArrayInputStream(result);
        }
        catch (Exception e)
        {
            log.error("获取图片异常", e);
        }
        return null;
    }

    /**
     * 读取受控本地图片文件为字节数据（禁止任意外部 HTTP 请求防 SSRF，并强制规范化路径防目录穿越）
     */
    public static byte[] readFile(String url)
    {
        if (StringUtils.isEmpty(url))
        {
            return null;
        }
        InputStream in = null;
        try
        {
            String trimmed = url.trim();
            if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("file:"))
            {
                log.warn("安全策略已拦截外部或伪协议图片地址读取（防 SSRF）: {}", trimmed);
                return null;
            }
            Path baseDir = Paths.get(RuoYiConfig.getProfile()).toAbsolutePath().normalize();
            String relative = StringUtils.substringAfter(trimmed, Constants.RESOURCE_PREFIX);
            while (relative.startsWith("/") || relative.startsWith("\\"))
            {
                relative = relative.substring(1);
            }
            if (StringUtils.isEmpty(relative))
            {
                return null;
            }
            Path resolved = baseDir.resolve(relative).normalize();
            if (!resolved.startsWith(baseDir))
            {
                log.warn("拦截图片目录穿越尝试: {}", url);
                return null;
            }
            in = new FileInputStream(resolved.toFile());
            return IOUtils.toByteArray(in);
        }
        catch (Exception e)
        {
            log.error("获取文件路径异常", e);
            return null;
        }
        finally
        {
            IOUtils.closeQuietly(in);
        }
    }
}
