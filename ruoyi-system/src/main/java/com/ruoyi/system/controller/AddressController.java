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
import com.ruoyi.system.domain.Address;
import com.ruoyi.system.service.IAddressService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 托管充值地址只读审计 Controller（禁止后台伪造、修改公链属性或物理删除已派生托管地址）
 */
@RestController
@RequestMapping("/wallet/address")
public class AddressController extends BaseController
{
    private static final int MAX_EXPORT_ROWS = 5000;

    @Autowired
    private IAddressService addressService;

    @PreAuthorize("@ss.hasPermi('wallet:address:list')")
    @GetMapping("/list")
    public TableDataInfo list(Address address)
    {
        startPage();
        List<Address> list = addressService.selectAddressList(address);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('wallet:address:export')")
    @Log(title = "地址", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Address address)
    {
        PageHelper.startPage(1, MAX_EXPORT_ROWS, false);
        List<Address> list = addressService.selectAddressList(address);
        ExcelUtil<Address> util = new ExcelUtil<Address>(Address.class);
        util.exportExcel(response, list, "地址数据");
    }

    @PreAuthorize("@ss.hasPermi('wallet:address:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(addressService.selectAddressById(id));
    }

    @PreAuthorize("@ss.hasPermi('wallet:address:add')")
    @Log(title = "地址", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Address address)
    {
        return error("安全策略限制：托管地址统一由冷钱包 Keystore V3 (/cold/address/allocate) 按 BIP-44/SLIP-0010 确定性派生");
    }

    @PreAuthorize("@ss.hasPermi('wallet:address:edit')")
    @Log(title = "地址", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Address address)
    {
        return error("安全策略限制：已派生托管充值地址的公链属性与派生路径不可篡改");
    }

    @PreAuthorize("@ss.hasPermi('wallet:address:remove')")
    @Log(title = "地址", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return error("安全策略限制：严禁物理删除已分配托管充值地址（防止后续链上充值漏账与无法归集）");
    }
}
