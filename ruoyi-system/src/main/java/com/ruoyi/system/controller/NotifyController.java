package com.ruoyi.system.controller;

import java.net.InetAddress;
import java.net.URI;
import java.util.List;
import java.util.Objects;
import javax.servlet.http.HttpServletResponse;
import com.github.pagehelper.PageHelper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.Notify;
import com.ruoyi.system.service.INotifyService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 回调通知治理 Controller（封堵内网/冷钱包回显型 SSRF，仅允许对异常终止的已签名通知执行受控重推）
 */
@RestController
@RequestMapping("/wallet/notify")
public class NotifyController extends BaseController
{
    private static final int MAX_EXPORT_ROWS = 5000;

    @Autowired
    private INotifyService notifyService;

    @PreAuthorize("@ss.hasPermi('wallet:notify:list')")
    @GetMapping("/list")
    public TableDataInfo list(Notify notify)
    {
        startPage();
        List<Notify> list = notifyService.selectNotifyList(notify);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('wallet:notify:export')")
    @Log(title = "通知", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Notify notify)
    {
        PageHelper.startPage(1, MAX_EXPORT_ROWS, false);
        List<Notify> list = notifyService.selectNotifyList(notify);
        ExcelUtil<Notify> util = new ExcelUtil<Notify>(Notify.class);
        util.exportExcel(response, list, "通知数据");
    }

    @PreAuthorize("@ss.hasPermi('wallet:notify:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(notifyService.selectNotifyById(id));
    }

    @PreAuthorize("@ss.hasPermi('wallet:notify:add')")
    @Log(title = "通知", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Notify notify)
    {
        return error("安全策略限制：充值回调通知由到账钩子使用 HMAC-SHA256 签名自动生成，禁止后台手工伪造（防止内网 SSRF）");
    }

    /**
     * 受控重推失败通知：禁止修改目标 URL 与已签名载荷，且重推前再次校验目标 URL 非环回/私网/云元数据地址
     */
    @PreAuthorize("@ss.hasPermi('wallet:notify:edit')")
    @Log(title = "通知重试复位", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Notify req)
    {
        if (req == null || req.getId() == null)
        {
            return error("通知记录 ID 不能为空");
        }
        Notify existing = notifyService.selectNotifyById(req.getId());
        if (existing == null)
        {
            return error("通知记录不存在");
        }
        if ((req.getUrl() != null && !Objects.equals(req.getUrl(), existing.getUrl()))
                || (req.getNotifyPayload() != null && !Objects.equals(req.getNotifyPayload(), existing.getNotifyPayload())))
        {
            return error("安全策略限制：严禁篡改回调目标 URL 或已签名通知报文（仅允许对失败通知复位重试）");
        }
        if (!Objects.equals(existing.getStatus(), 2L) && !Objects.equals(existing.getStatus(), 3L))
        {
            return error("仅允许对推送异常(2)或异常终止(3)的通知记录执行重试复位");
        }
        if (!isSafeNotifyTarget(existing.getUrl()))
        {
            return error("安全拦截：该通知目标 URL 指向环回/内网/云元数据保留网段，已拒绝重推");
        }
        Notify reset = new Notify();
        reset.setId(existing.getId());
        return toAjax(notifyService.updateNotify(reset));
    }

    @PreAuthorize("@ss.hasPermi('wallet:notify:remove')")
    @Log(title = "通知", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return error("安全策略限制：回调审计记录禁止物理删除");
    }

    public static boolean isSafeNotifyTarget(String url)
    {
        if (url == null || url.trim().isEmpty())
        {
            return false;
        }
        String trimmed = url.trim();
        if ("local://hook/deposit/arrive".equals(trimmed))
        {
            return true;
        }
        try
        {
            URI uri = URI.create(trimmed);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (scheme == null || host == null)
            {
                return false;
            }
            String s = scheme.toLowerCase();
            String h = host.toLowerCase();
            if (!"http".equals(s) && !"https".equals(s))
            {
                return false;
            }
            if ("localhost".equals(h) || "metadata.google.internal".equals(h) || h.endsWith(".internal"))
            {
                return false;
            }
            InetAddress[] resolved = InetAddress.getAllByName(host);
            for (InetAddress addr : resolved)
            {
                if (addr.isLoopbackAddress()
                        || addr.isAnyLocalAddress()
                        || addr.isLinkLocalAddress()
                        || addr.isSiteLocalAddress()
                        || addr.isMulticastAddress())
                {
                    return false;
                }
                byte[] raw = addr.getAddress();
                if (raw.length == 4)
                {
                    int b0 = raw[0] & 0xFF;
                    int b1 = raw[1] & 0xFF;
                    // 拦截 CGNAT / 阿里云元数据 100.64.0.0/10 (含 100.100.100.200) 及 127.0.0.0/8
                    if (b0 == 127 || b0 == 0 || (b0 == 100 && b1 >= 64 && b1 <= 127))
                    {
                        return false;
                    }
                }
            }
            return true;
        }
        catch (Exception e)
        {
            return false;
        }
    }
}
