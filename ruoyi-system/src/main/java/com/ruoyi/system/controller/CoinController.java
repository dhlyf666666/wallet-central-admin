package com.ruoyi.system.controller;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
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
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.Coin;
import com.ruoyi.system.service.ICoinService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 币种配置 Controller（强化代币精度、区块确认数、最小归集额与合约地址强边界校验）
 */
@RestController
@RequestMapping("/wallet/coin")
public class CoinController extends BaseController
{
    private static final int MAX_EXPORT_ROWS = 5000;
    private static final Set<String> SUPPORTED_CHAINS = new HashSet<>(Arrays.asList(
            "BTC", "ETH", "BNB", "TRX", "SOL", "SUI", "APT", "TON",
            "XRP", "LTC", "DOGE", "POLYGON", "ARB", "OP", "BASE", "AVAX", "FIL", "ALEO"
    ));

    @Autowired
    private ICoinService coinService;

    @PreAuthorize("@ss.hasPermi('wallet:coin:list')")
    @GetMapping("/list")
    public TableDataInfo list(Coin coin)
    {
        startPage();
        List<Coin> list = coinService.selectCoinList(coin);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('wallet:coin:export')")
    @Log(title = "币种", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Coin coin)
    {
        PageHelper.startPage(1, MAX_EXPORT_ROWS, false);
        List<Coin> list = coinService.selectCoinList(coin);
        ExcelUtil<Coin> util = new ExcelUtil<Coin>(Coin.class);
        util.exportExcel(response, list, "币种数据");
    }

    @PreAuthorize("@ss.hasPermi('wallet:coin:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(coinService.selectCoinById(id));
    }

    @PreAuthorize("@ss.hasPermi('wallet:coin:add')")
    @Log(title = "币种", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Coin coin)
    {
        String validationErr = normalizeAndValidate(coin, null);
        if (validationErr != null)
        {
            return error(validationErr);
        }
        return toAjax(coinService.insertCoin(coin));
    }

    @PreAuthorize("@ss.hasPermi('wallet:coin:edit')")
    @Log(title = "币种", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Coin coin)
    {
        if (coin == null || coin.getId() == null)
        {
            return error("币种主键 ID 不能为空");
        }
        Coin existing = coinService.selectCoinById(coin.getId());
        if (existing == null)
        {
            return error("待修改的币种不存在");
        }
        // 已上线币种禁止在线篡改主链、币种类型、合约地址与精度（防止在途充提按错误 10^N 精度换算引发资损）
        if ((coin.getChainType() != null && !Objects.equals(coin.getChainType().trim().toUpperCase(), existing.getChainType()))
                || (coin.getType() != null && !Objects.equals(coin.getType().trim().toLowerCase(), existing.getType()))
                || (coin.getAddress() != null && !Objects.equals(coin.getAddress().trim(), existing.getAddress()))
                || (coin.getCoinDecimals() != null && !Objects.equals(coin.getCoinDecimals(), existing.getCoinDecimals())))
        {
            return error("安全策略限制：已生效币种禁止在线篡改公链、资产类型、合约地址或代币精度（仅允许调整确认数与最小归集阈值）");
        }

        coin.setChainType(existing.getChainType());
        coin.setType(existing.getType());
        coin.setAddress(existing.getAddress());
        coin.setCoinDecimals(existing.getCoinDecimals());
        if (StringUtils.isEmpty(coin.getCoinName()))
        {
            coin.setCoinName(existing.getCoinName());
        }
        if (coin.getCoinConfirm() == null)
        {
            coin.setCoinConfirm(existing.getCoinConfirm());
        }
        if (coin.getMinCollectAmount() == null)
        {
            coin.setMinCollectAmount(existing.getMinCollectAmount());
        }

        String validationErr = normalizeAndValidate(coin, existing);
        if (validationErr != null)
        {
            return error(validationErr);
        }
        return toAjax(coinService.updateCoin(coin));
    }

    @PreAuthorize("@ss.hasPermi('wallet:coin:remove')")
    @Log(title = "币种", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return error("安全策略限制：已配置币种关联历史充提与子账户余额核算，禁止物理删除");
    }

    private String normalizeAndValidate(Coin coin, Coin existing)
    {
        if (coin == null)
        {
            return "币种配置参数不能为空";
        }
        if (StringUtils.isEmpty(coin.getChainType()))
        {
            return "主链类型（chainType）不能为空";
        }
        String chain = coin.getChainType().trim().toUpperCase();
        if (!SUPPORTED_CHAINS.contains(chain))
        {
            return "不支持的主链类型: " + chain;
        }
        coin.setChainType(chain);

        if (StringUtils.isEmpty(coin.getCoinName()) || !coin.getCoinName().trim().matches("^[A-Za-z0-9._-]{1,32}$"))
        {
            return "币种名称（coinName）格式非法（仅允许 1~32 位字母、数字、点、下划线或连字符）";
        }
        coin.setCoinName(coin.getCoinName().trim());

        if (StringUtils.isEmpty(coin.getType()))
        {
            return "币种类型（type）不能为空（仅支持 main 或 token）";
        }
        String type = coin.getType().trim().toLowerCase();
        if (!"main".equals(type) && !"token".equals(type))
        {
            return "币种类型（type）非法，仅允许 main（主链原生币）或 token（合约代币）";
        }
        coin.setType(type);

        if (coin.getCoinDecimals() == null || coin.getCoinDecimals() < 0 || coin.getCoinDecimals() > 36)
        {
            return "币种精度（coinDecimals）必须介于 0 ~ 36 之间";
        }
        if (coin.getCoinConfirm() == null || coin.getCoinConfirm() < 1 || coin.getCoinConfirm() > 10000)
        {
            return "区块确认数（coinConfirm）必须介于 1 ~ 10000 之间（禁止 0 确认入账）";
        }
        if (coin.getMinCollectAmount() == null || coin.getMinCollectAmount().compareTo(BigDecimal.ZERO) <= 0)
        {
            return "最小归集数量（minCollectAmount）必须大于 0（防止粉尘交易消耗热钱包 Gas）";
        }

        String addr = coin.getAddress() == null ? "" : coin.getAddress().trim();
        if ("main".equals(type))
        {
            coin.setAddress(addr.isEmpty() ? "0" : addr);
            if (existing == null)
            {
                Coin query = new Coin();
                query.setChainType(chain);
                query.setType("main");
                List<Coin> sameMain = coinService.selectCoinList(query);
                if (sameMain != null && !sameMain.isEmpty())
                {
                    return "公链 " + chain + " 已存在主链原生币配置，禁止重复添加 main 类型币种";
                }
            }
        }
        else
        {
            if (addr.isEmpty() || "0".equals(addr) || !addr.matches("^[A-Za-z0-9:._-]{4,128}$"))
            {
                return "合约代币（token）必须提供合法的链上合约/代币标识（4~128 位）";
            }
            coin.setAddress(addr);
        }
        return null;
    }
}
