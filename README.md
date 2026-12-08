<div align="center">

# Wallet Central Admin

**Wallet Central 多链冷热钱包运维管理控制台后端**  
*Administration, Asset Auditing & RBAC Backend for Wallet Central*

[![Java](https://img.shields.io/badge/Java-17%20%7C%208-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.5.15-6DB33F?style=flat-square&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Blockchains](https://img.shields.io/badge/Blockchains-18%20Mainnets-1E90FF?style=flat-square)](#支持公链范围)
[![MyBatis](https://img.shields.io/badge/MyBatis-3.5-DC2626?style=flat-square)](https://mybatis.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-F59E0B?style=flat-square)](./LICENSE)

[核心引擎 (wallet-central)](https://github.com/dhlyf666666/wallet-central) •
[前端控制台 (wallet-central-admin-vue)](https://github.com/dhlyf666666/wallet-central-admin-vue) •
[功能模块](#功能模块) •
[快速启动](#快速启动)

</div>

---

## 项目简介

**Wallet Central Admin** 是 [Wallet Central](https://github.com/dhlyf666666/wallet-central) 开源多链冷热钱包清结算系统的**运维管理与财务审计后端**，提供对 **18 条主流公链**托管地址池、分户资产账本、主链币与代币合约配置、充值/提现/归集全生命周期流水、Gas 补给台账及业务钩子（Webhook）通知队列的可视化检索、报表导出与细粒度 RBAC 权限管控。

### 支持公链范围

内置完整的 `chain` 数据字典与币种治理能力，原生覆盖 18 条主流公链：

> `BTC` · `ETH` · `SOL` · `BNB` · `TRX` · `SUI` · `APT` · `TON` · `XRP` · `LTC` · `DOGE` · `POLYGON` · `ARB` · `OP` · `BASE` · `AVAX` · `FIL` · `ALEO`

---

## 功能模块

### 1. 钱包核心业务审计与配置（`com.ruoyi.system.controller.*`）

| 业务模块 | REST 接口前缀 | 权限标识前缀 | 核心职责 |
| --- | --- | --- | --- |
| **钱包账户** | `/wallet/account` | `wallet:account:*` | 查询各公链充值地址分户实时账面余额与币种资产分布，支持筛选与 Excel 导出 |
| **充值地址** | `/wallet/address` | `wallet:address:*` | 审计冷钱包分配的 18 条公链托管充值地址池记录 |
| **币种合约** | `/wallet/coin` | `wallet:coin:*` | 维护各公链原生币（`main`）及代币合约（`token`）地址、精度、确认块数与最小归集阈值 |
| **充值记录** | `/wallet/deposit` | `wallet:deposit:*` | 检索链上充值哈希、转入/转出地址、区块高度、入账状态与归集标记 |
| **提现记录** | `/wallet/withdraw` | `wallet:withdraw:*` | 监控提现单状态机（待处理、上链中、已上链、已回推、待撤销、余额不足）及异常干预 |
| **归集记录** | `/wallet/collect` | `wallet:collect:*` | 审计碎片充值分户向冷钱包归集地址的链上资金汇总交易 |
| **账户流水** | `/wallet/transaction` | `wallet:transaction:*` | 核对每笔充值（`deposit`）与归集（`collect`）触发的账变明细及链上手续费 |
| **手续费转账** | `/wallet/transfer` | `wallet:transfer:*` | 追踪热钱包为代币归集地址自动派发的主链 Gas 转账台账 |
| **回调通知** | `/wallet/notify` | `wallet:notify:*` | 监控充值到账钩子（`DepositArrivalHook`）投递状态、错误次数与响应报文，支持异常重推 |

### 2. 系统安全与运维治理

- **细粒度 RBAC 鉴权**：用户、部门、岗位、角色、动态菜单树与按钮级 `@PreAuthorize` 权限校验。
- **审计与可观测性**：JWT + Redis 无状态会话、登录日志、全量后台操作审计日志、Druid SQL 慢查询监控与 Redis 缓存监控。

---

## 工程目录结构

```text
wallet-central-admin/
├── ruoyi-admin/       # Web 服务启动入口 (RuoYiApplication)、系统管理控制器与全局配置
├── ruoyi-framework/   # Spring Security 认证鉴权、JWT 令牌、Druid 数据源与全局切面拦截
├── ruoyi-system/      # 钱包 9 大业务模块 (Controller / Service / Mapper) 与系统 RBAC 领域层
├── ruoyi-quartz/      # Quartz 定时任务调度模块
├── ruoyi-generator/   # 代码生成辅助模块
├── ruoyi-common/      # 通用响应封装、分页组件、Excel 报表导出与工具类
└── sql/
    ├── ry_20240629.sql       # 基础 RBAC 权限表结构与初始数据
    ├── quartz.sql            # Quartz 调度表结构
    └── wallet_menu_dict.sql  # 钱包管理动态菜单树、按钮权限与 18 条公链 chain 字典数据
```

---

## 快速启动

### 1. 环境准备

- **JDK 17**（兼容 JDK 8 / 11）与 **Maven 3.8+**
- **MySQL 8.0+**（与 [`wallet-central`](https://github.com/dhlyf666666/wallet-central) 共享 `manage` 数据库）
- **Redis 6.2+**

### 2. 初始化数据库

```bash
mysql -h 127.0.0.1 -u root -p -e "CREATE DATABASE IF NOT EXISTS manage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"

# 1. 导入管理后台系统表、Quartz 表与 18 链钱包菜单字典
mysql -h 127.0.0.1 -u root -p manage < sql/ry_20240629.sql
mysql -h 127.0.0.1 -u root -p manage < sql/quartz.sql
mysql -h 127.0.0.1 -u root -p manage < sql/wallet_menu_dict.sql

# 2. 导入钱包核心账务表与 18 链主链币种子（位于 wallet-central 仓库）
mysql -h 127.0.0.1 -u root -p manage < ../wallet-central/manage_init.sql
```

### 3. 修改配置并启动

1. 按本地环境检查 `ruoyi-admin/src/main/resources/application-druid.yml`（MySQL 数据源）与 `application.yml`（Redis 连接与 `token.secret`，**生产环境请务必更换随机高熵密钥**）。
2. 编译并运行：
   ```bash
   mvn clean package -DskipTests
   java -jar ruoyi-admin/target/ruoyi-admin.jar
   ```
3. 服务默认监听 `8080` 端口，初始管理员账号为 `admin` / `admin123`（生产部署后请立即修改默认密码）。

---

## 致谢与开源协议

本管理后台基础权限底座基于 [RuoYi-Vue](https://gitee.com/y_project/RuoYi-Vue) 定制扩展，遵循 **[MIT License](./LICENSE)** 开源协议。
