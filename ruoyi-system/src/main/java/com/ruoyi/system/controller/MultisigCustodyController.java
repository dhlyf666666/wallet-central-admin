package com.ruoyi.system.controller;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 多签与门限托管治理控制器（对接冷钱包 POLICY_QUORUM / ONCHAIN_MULTISIG / TSS_MPC 三种多签模式）
 */
@RestController
@RequestMapping("/wallet/multisig")
public class MultisigCustodyController extends BaseController
{
    @Value("${wallet.cold.url:${WALLET_COLD_URL:http://127.0.0.1:8099}}")
    private String coldWalletUrl;

    @Value("${wallet.cold.admin-token:${COLD_ADMIN_TOKEN:}}")
    private String coldAdminToken;

    @PreAuthorize("@ss.hasPermi('wallet:address:list')")
    @GetMapping("/config")
    public AjaxResult getConfig()
    {
        return proxyToCold("GET", "/cold/multisig/config", null, false);
    }

    @PreAuthorize("@ss.hasRole('admin')")
    @Log(title = "多签托管策略配置", businessType = BusinessType.UPDATE)
    @PutMapping("/config")
    public AjaxResult updateConfig(@RequestBody Map<String, Object> body)
    {
        return proxyToCold("PUT", "/cold/multisig/config", JSONObject.toJSONString(body), true);
    }

    @PreAuthorize("@ss.hasPermi('wallet:withdraw:list')")
    @GetMapping("/proposals")
    public AjaxResult listProposals(@RequestParam(value = "status", required = false) String status) throws Exception
    {
        String path = "/cold/multisig/proposals";
        if (status != null && !status.trim().isEmpty())
        {
            path += "?status=" + URLEncoder.encode(status.trim(), "UTF-8");
        }
        return proxyToCold("GET", path, null, false);
    }

    @PreAuthorize("@ss.hasPermi('wallet:withdraw:edit')")
    @Log(title = "多签提案密码学审批", businessType = BusinessType.UPDATE)
    @PostMapping("/proposals/{proposalId}/approve")
    public AjaxResult approveProposal(@PathVariable("proposalId") String proposalId,
                                      @RequestBody Map<String, String> body)
    {
        if (!proposalId.matches("^[0-9a-fA-F]{64}$"))
        {
            return error("非法的多签提案 ID 格式");
        }
        return proxyToCold("POST", "/cold/multisig/proposals/" + proposalId + "/approve",
                JSONObject.toJSONString(body), false);
    }

    @PreAuthorize("@ss.hasPermi('wallet:address:list')")
    @GetMapping("/onchain/account")
    public AjaxResult describeOnchainAccount(@RequestParam("chainType") String chainType) throws Exception
    {
        if (!chainType.matches("^[A-Za-z0-9_]{2,16}$"))
        {
            return error("非法的公链标识");
        }
        return proxyToCold("GET", "/cold/multisig/onchain/account?chainType="
                + URLEncoder.encode(chainType.trim(), "UTF-8"), null, false);
    }

    @PreAuthorize("@ss.hasPermi('wallet:address:list')")
    @GetMapping("/mpc/status")
    public AjaxResult getMpcStatus()
    {
        return proxyToCold("GET", "/cold/multisig/mpc/status", null, false);
    }

    private AjaxResult proxyToCold(String method, String path, String jsonBody, boolean attachAdminToken)
    {
        HttpURLConnection conn = null;
        try
        {
            String base = coldWalletUrl.endsWith("/")
                    ? coldWalletUrl.substring(0, coldWalletUrl.length() - 1) : coldWalletUrl;
            conn = (HttpURLConnection) new URL(base + path).openConnection();
            conn.setRequestMethod(method);
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("Accept", "application/json");
            if (attachAdminToken && coldAdminToken != null && !coldAdminToken.trim().isEmpty())
            {
                conn.setRequestProperty("X-Cold-Admin-Token", coldAdminToken.trim());
            }
            if (jsonBody != null)
            {
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                byte[] outBytes = jsonBody.getBytes(StandardCharsets.UTF_8);
                try (OutputStream os = conn.getOutputStream())
                {
                    os.write(outBytes);
                }
            }

            int status = conn.getResponseCode();
            InputStream is = (status >= 200 && status < 400) ? conn.getInputStream() : conn.getErrorStream();
            StringBuilder sb = new StringBuilder();
            if (is != null)
            {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8)))
                {
                    String line;
                    while ((line = br.readLine()) != null)
                    {
                        sb.append(line);
                    }
                }
            }
            JSONObject resp = JSONObject.parseObject(sb.toString());
            if (resp != null && Integer.valueOf(0).equals(resp.getInteger("code")))
            {
                return success(resp.get("data"));
            }
            return error(resp != null && resp.getString("message") != null
                    ? resp.getString("message") : ("冷钱包多签服务响应异常 HTTP " + status));
        }
        catch (Exception e)
        {
            return error("连接冷钱包多签治理接口失败: " + e.getMessage());
        }
        finally
        {
            if (conn != null)
            {
                conn.disconnect();
            }
        }
    }
}
