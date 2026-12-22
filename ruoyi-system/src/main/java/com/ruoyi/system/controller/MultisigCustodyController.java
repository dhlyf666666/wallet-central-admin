package com.ruoyi.system.controller;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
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
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 多签与门限托管治理控制器（强化审批人身份强绑定、门限下限与合约参数校验，全链路携带 X-Cold-Admin-Token）
 */
@RestController
@RequestMapping("/wallet/multisig")
public class MultisigCustodyController extends BaseController
{
    private static final Set<String> VALID_MODES = new HashSet<>(Arrays.asList(
            "SINGLE", "POLICY_QUORUM", "ONCHAIN_MULTISIG", "TSS_MPC"
    ));

    @Value("${wallet.cold.url:${WALLET_COLD_URL:http://127.0.0.1:8099}}")
    private String coldWalletUrl;

    @Value("${wallet.cold.admin-token:${COLD_ADMIN_TOKEN:}}")
    private String coldAdminToken;

    @PreAuthorize("@ss.hasPermi('wallet:address:list')")
    @GetMapping("/config")
    public AjaxResult getConfig()
    {
        return proxyToCold("GET", "/cold/multisig/config", null, true);
    }

    @PreAuthorize("@ss.hasRole('admin')")
    @Log(title = "多签托管策略配置", businessType = BusinessType.UPDATE)
    @PutMapping("/config")
    public AjaxResult updateConfig(@RequestBody Map<String, Object> body)
    {
        if (body == null || body.isEmpty())
        {
            return error("多签配置参数不能为空");
        }
        String mode = body.get("mode") != null ? String.valueOf(body.get("mode")).trim().toUpperCase() : null;
        if (mode != null && !mode.isEmpty() && !VALID_MODES.contains(mode))
        {
            return error("非法的多签托管模式: " + mode);
        }
        Integer threshold = toPositiveInt(body.get("threshold"));
        Integer totalSigners = toPositiveInt(body.get("totalSigners"));
        if (body.get("threshold") != null && (threshold == null || threshold < 1 || threshold > 20))
        {
            return error("门限值（threshold）必须介于 1 ~ 20 之间");
        }
        if (body.get("totalSigners") != null && (totalSigners == null || totalSigners < 1 || totalSigners > 20))
        {
            return error("总签署方数量（totalSigners）必须介于 1 ~ 20 之间");
        }
        if (threshold != null && totalSigners != null && threshold > totalSigners)
        {
            return error("门限值（threshold）不能大于总签署方数量（totalSigners）");
        }
        if (mode != null && !"SINGLE".equals(mode) && threshold != null && threshold < 2)
        {
            return error("多签/门限模式（" + mode + "）下门限值（threshold）不得低于 2（防止退化为单点签发）");
        }
        Object safeContractsObj = body.get("safeContracts");
        if (safeContractsObj instanceof Map<?, ?>)
        {
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) safeContractsObj).entrySet())
            {
                String chainKey = entry.getKey() == null ? "" : String.valueOf(entry.getKey()).trim();
                String contractVal = entry.getValue() == null ? "" : String.valueOf(entry.getValue()).trim();
                if (!chainKey.matches("^[A-Z0-9_]{2,16}$")
                        || (!contractVal.isEmpty() && !contractVal.matches("^[A-Za-z0-9:._-]{10,128}$")))
                {
                    return error("链上多签合约/账户地址参数格式非法: " + chainKey);
                }
            }
        }
        return proxyToCold("PUT", "/cold/multisig/config", JSONObject.toJSONString(body), true);
    }

    @PreAuthorize("@ss.hasPermi('wallet:withdraw:list')")
    @GetMapping("/proposals")
    public AjaxResult listProposals(@RequestParam(value = "status", required = false) String status) throws Exception
    {
        String path = "/cold/multisig/proposals";
        if (status != null && !status.trim().isEmpty())
        {
            String cleanStatus = status.trim();
            if (!cleanStatus.matches("^[A-Z_]{3,32}$"))
            {
                return error("非法的提案状态筛选参数");
            }
            path += "?status=" + URLEncoder.encode(cleanStatus, "UTF-8");
        }
        return proxyToCold("GET", path, null, true);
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
        if (body == null)
        {
            return error("审批签名参数不能为空");
        }
        String currentUsername = getUsername();
        String requestedApprover = body.get("approverId");
        if (StringUtils.isNotEmpty(requestedApprover) && !currentUsername.equals(requestedApprover.trim()))
        {
            return error("安全策略限制：多签审批人标识（approverId）必须与当前登录管理员账号（"
                    + currentUsername + "）严格一致，禁止代签或冒用他人审批席位");
        }
        String signatureHex = body.get("signatureHex");
        if (StringUtils.isEmpty(signatureHex) || !signatureHex.trim().matches("^[0-9a-fA-F]{128}$"))
        {
            return error("Ed25519 审批数字签名（signatureHex）格式非法，必须为 128 位十六进制字符串");
        }

        Map<String, String> verifiedBody = new LinkedHashMap<>();
        verifiedBody.put("approverId", currentUsername);
        verifiedBody.put("signatureHex", signatureHex.trim());
        return proxyToCold("POST", "/cold/multisig/proposals/" + proposalId + "/approve",
                JSONObject.toJSONString(verifiedBody), true);
    }

    @PreAuthorize("@ss.hasPermi('wallet:address:list')")
    @GetMapping("/onchain/account")
    public AjaxResult describeOnchainAccount(@RequestParam("chainType") String chainType) throws Exception
    {
        if (chainType == null || !chainType.trim().matches("^[A-Za-z0-9_]{2,16}$"))
        {
            return error("非法的公链标识");
        }
        return proxyToCold("GET", "/cold/multisig/onchain/account?chainType="
                + URLEncoder.encode(chainType.trim(), "UTF-8"), null, true);
    }

    @PreAuthorize("@ss.hasPermi('wallet:address:list')")
    @GetMapping("/mpc/status")
    public AjaxResult getMpcStatus()
    {
        return proxyToCold("GET", "/cold/multisig/mpc/status", null, true);
    }

    private Integer toPositiveInt(Object val)
    {
        if (val == null)
        {
            return null;
        }
        try
        {
            return Integer.valueOf(String.valueOf(val).trim());
        }
        catch (NumberFormatException e)
        {
            return null;
        }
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
