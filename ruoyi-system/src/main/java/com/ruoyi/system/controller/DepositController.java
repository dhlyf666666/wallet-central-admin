package com.ruoyi.system.controller;

import java.util.List;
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
import com.ruoyi.system.domain.Deposit;
import com.ruoyi.system.service.IDepositService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 充值流水只读审计 Controller（链上客观入账凭证不可由后台手工伪造、篡改或物理删除）
 */
@RestController
@RequestMapping("/wallet/deposit")
public class DepositController extends BaseController
{
    private static final int MAX_EXPORT_ROWS = 5000;

    @Autowired
    private IDepositService depositService;

    @PreAuthorize("@ss.hasPermi('wallet:deposit:list')")
    @GetMapping("/list")
    public TableDataInfo list(Deposit deposit)
    {
        startPage();
        List<Deposit> list = depositService.selectDepositList(deposit);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('wallet:deposit:export')")
    @Log(title = "充值", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Deposit deposit)
    {
        PageHelper.startPage(1, MAX_EXPORT_ROWS, false);
        List<Deposit> list = depositService.selectDepositList(deposit);
        ExcelUtil<Deposit> util = new ExcelUtil<Deposit>(Deposit.class);
        util.exportExcel(response, list, "充值数据");
    }

    @PreAuthorize("@ss.hasPermi('wallet:deposit:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(depositService.selectDepositById(id));
    }

    @PreAuthorize("@ss.hasPermi('wallet:deposit:add')")
    @Log(title = "充值", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Deposit deposit)
    {
        return error("安全策略限制：充值入账记录必须经由链上区块扫描确认生成，禁止后台手工伪造");
    }

    @PreAuthorize("@ss.hasPermi('wallet:deposit:edit')")
    @Log(title = "充值", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Deposit deposit)
    {
        return error("安全策略限制：链上充值入账记录属于不可变审计凭证，禁止后台手工篡改");
    }

    @PreAuthorize("@ss.hasPermi('wallet:deposit:remove')")
    @Log(title = "充值", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return error("安全策略限制：链上充值入账记录禁止物理删除");
    }
}
