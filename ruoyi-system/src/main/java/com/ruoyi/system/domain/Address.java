package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 托管充值地址对象 address（零私钥架构：仅存储公开地址、BIP-44/SLIP-0010 派生路径与公钥指纹）
 */
public class Address extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private Long id;

    /** 链上公开地址 */
    @Excel(name = "公开地址")
    private String address;

    /** BIP-44 / SLIP-0010 HD 派生路径 */
    @Excel(name = "HD 派生路径")
    private String hdPath;

    /** 公钥 SHA-256 指纹 */
    @Excel(name = "公钥指纹")
    private String keyFingerprint;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date ctime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date mtime;

    /** 主链类型 */
    @Excel(name = "主链类型")
    private String chainType;

    public void setId(Long id) { this.id = id; }
    public Long getId() { return id; }

    public void setAddress(String address) { this.address = address; }
    public String getAddress() { return address; }

    public void setHdPath(String hdPath) { this.hdPath = hdPath; }
    public String getHdPath() { return hdPath; }

    public void setKeyFingerprint(String keyFingerprint) { this.keyFingerprint = keyFingerprint; }
    public String getKeyFingerprint() { return keyFingerprint; }

    public void setCtime(Date ctime) { this.ctime = ctime; }
    public Date getCtime() { return ctime; }

    public void setMtime(Date mtime) { this.mtime = mtime; }
    public Date getMtime() { return mtime; }

    public void setChainType(String chainType) { this.chainType = chainType; }
    public String getChainType() { return chainType; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("address", getAddress())
            .append("hdPath", getHdPath())
            .append("keyFingerprint", getKeyFingerprint())
            .append("ctime", getCtime())
            .append("mtime", getMtime())
            .append("chainType", getChainType())
            .toString();
    }
}
