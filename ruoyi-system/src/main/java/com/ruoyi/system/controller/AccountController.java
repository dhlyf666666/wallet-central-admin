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
import com.ruoyi.system.domain.Account;
import com.ruoyi.system.service.IAccountService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 托管账户只读审计 Controller（防止后台手工伪造账面余额触发热钱包 Gas 补给耗尽攻击）
 */
@RestController
@RequestMapping("/wallet/account")
public class AccountController extends BaseController
{
    private static final int MAX_EXPORT_ROWS = 5000;

    @Autowired
    private IAccountService accountService;

    @PreAuthorize("@ss.hasPermi('wallet:account:list')")
    @GetMapping("/list")
    public TableDataInfo list(Account account)
    {
        startPage();
        List<Account> list = accountService.selectAccountList(account);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('wallet:account:export')")
    @Log(title = "账户", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Account account)
    {
        PageHelper.startPage(1, MAX_EXPORT_ROWS, false);
        List<Account> list = accountService.selectAccountList(account);
        ExcelUtil<Account> util = new ExcelUtil<Account>(Account.class);
        util.exportExcel(response, list, "账户数据");
    }

    @PreAuthorize("@ss.hasPermi('wallet:account:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(accountService.selectAccountById(id));
    }

    @PreAuthorize("@ss.hasPermi('wallet:account:add')")
    @Log(title = "账户", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Account account)
    {
        return error("安全策略限制：托管子账户由链上扫块入账引擎自动建账，禁止后台手工新增");
    }

    @PreAuthorize("@ss.hasPermi('wallet:account:edit')")
    @Log(title = "账户", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Account account)
    {
        return error("安全策略限制：托管账户账面余额直接关联自动归集与热钱包 Gas 派发，严禁后台手工篡改");
    }

    @PreAuthorize("@ss.hasPermi('wallet:account:remove')")
    @Log(title = "账户", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return error("安全策略限制：托管账户账本记录禁止物理删除");
    }
}
