package com.ruoyi.system.controller;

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
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.Withdraw;
import com.ruoyi.system.service.IWithdrawService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 提现Controller（受控状态机治理：禁止后台伪造出金单、篡改收款参数或清空链上哈希防双花）
 */
@RestController
@RequestMapping("/wallet/withdraw")
public class WithdrawController extends BaseController
{
    private static final long STATUS_SAVED = 0L;
    private static final long STATUS_WAIT_CANCEL = 4L;
    private static final long STATUS_BALANCE_NOT_ENOUGH = 6L;
    private static final int MAX_EXPORT_ROWS = 5000;

    @Autowired
    private IWithdrawService withdrawService;

    /**
     * 查询提现列表
     */
    @PreAuthorize("@ss.hasPermi('wallet:withdraw:list')")
    @GetMapping("/list")
    public TableDataInfo list(Withdraw withdraw)
    {
        startPage();
        List<Withdraw> list = withdrawService.selectWithdrawList(withdraw);
        return getDataTable(list);
    }

    /**
     * 导出提现列表（受最大导出行数保护）
     */
    @PreAuthorize("@ss.hasPermi('wallet:withdraw:export')")
    @Log(title = "提现", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Withdraw withdraw)
    {
        PageHelper.startPage(1, MAX_EXPORT_ROWS, false);
        List<Withdraw> list = withdrawService.selectWithdrawList(withdraw);
        ExcelUtil<Withdraw> util = new ExcelUtil<Withdraw>(Withdraw.class);
        util.exportExcel(response, list, "提现数据");
    }

    /**
     * 获取提现详细信息
     */
    @PreAuthorize("@ss.hasPermi('wallet:withdraw:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(withdrawService.selectWithdrawById(id));
    }

    /**
     * 新增提现（安全限制：提现出金指令必须经由受信任业务钩子验签拉取）
     */
    @PreAuthorize("@ss.hasPermi('wallet:withdraw:add')")
    @Log(title = "提现", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Withdraw withdraw)
    {
        return error("安全策略限制：提现出金指令必须经由受信任业务钩子（WithdrawLifecycleHook）验签拉取，禁止后台手工注入");
    }

    /**
     * 受控修改提现状态（仅允许对尚未上链广播的订单执行“标记待撤销”或“补足余额后重排”，严禁修改收款地址、金额、合约或清空哈希）
     */
    @PreAuthorize("@ss.hasPermi('wallet:withdraw:edit')")
    @Log(title = "提现状态治理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Withdraw req)
    {
        if (req == null || req.getId() == null || req.getStatus() == null)
        {
            return error("提现单 ID 与目标状态不能为空");
        }
        Withdraw existing = withdrawService.selectWithdrawById(req.getId());
        if (existing == null)
        {
            return error("提现单不存在");
        }
        if (StringUtils.isNotEmpty(existing.getHash()))
        {
            return error("安全策略限制：该提现单已存在链上交易哈希，严禁回退状态或修改参数（防止重复出金双花）");
        }
        // 校验核心出金要素未被篡改（兼容前端回传原值，拒绝任何与原记录不一致的篡改请求）
        if ((req.getAddress() != null && !Objects.equals(req.getAddress(), existing.getAddress()))
                || (req.getAmount() != null && existing.getAmount() != null && req.getAmount().compareTo(existing.getAmount()) != 0)
                || (req.getContract() != null && !Objects.equals(req.getContract(), existing.getContract()))
                || (req.getBizId() != null && !Objects.equals(req.getBizId(), existing.getBizId()))
                || (req.getTransactionType() != null && !Objects.equals(req.getTransactionType(), existing.getTransactionType()))
                || (req.getChainType() != null && !Objects.equals(req.getChainType(), existing.getChainType()))
                || StringUtils.isNotEmpty(req.getHash()))
        {
            return error("安全策略限制：严禁通过管理后台篡改提现收款地址、金额、合约、业务单号或伪造交易哈希");
        }

        Long currentStatus = existing.getStatus();
        Long targetStatus = req.getStatus();
        boolean allowedTransition =
                (Objects.equals(currentStatus, STATUS_SAVED) && Objects.equals(targetStatus, STATUS_WAIT_CANCEL))
                || (Objects.equals(currentStatus, STATUS_BALANCE_NOT_ENOUGH)
                        && (Objects.equals(targetStatus, STATUS_WAIT_CANCEL) || Objects.equals(targetStatus, STATUS_SAVED)));

        if (!allowedTransition)
        {
            return error(String.format("非法的状态流转（当前状态=%s -> 目标状态=%s）：仅允许对未上链订单标记待撤销(4)或余额不足重排(0)",
                    currentStatus, targetStatus));
        }

        Withdraw safeUpdate = new Withdraw();
        safeUpdate.setId(existing.getId());
        safeUpdate.setStatus(targetStatus);
        return toAjax(withdrawService.updateWithdraw(safeUpdate));
    }

    /**
     * 删除提现（安全限制：禁止物理删除提现账务审计记录）
     */
    @PreAuthorize("@ss.hasPermi('wallet:withdraw:remove')")
    @Log(title = "提现", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return error("安全策略限制：提现出金流水属于不可变财务审计账本，禁止物理删除");
    }
}
