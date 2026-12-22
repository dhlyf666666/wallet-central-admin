<div align="center">

**[🌐 English](./README.md)** &nbsp;|&nbsp; **🇨🇳 简体中文**

<br/>

<img src="./docs/assets/hero-banner.svg" alt="Wallet Central Admin Banner" width="100%" />

<br/>

[![Java](https://img.shields.io/badge/Java-17%20%7C%208-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.5.15-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Mainnets](https://img.shields.io/badge/Mainnets-18%20Chains-0EA5E9?style=for-the-badge)](#18-条公链治理覆盖)
[![Security](https://img.shields.io/badge/Auth-JWT%20%2B%20RBAC-8B5CF6?style=for-the-badge)](https://spring.io/projects/spring-security)
[![License: MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0%20(NO%20CLAUDE)-EF4444?style=for-the-badge)](./LICENSE)

<p align="center">
  <b>为 <a href="https://github.com/dhlyf666666/wallet-central">Wallet Central</a> 多链冷热钱包打造的企业级资产审计、风控配置与 RBAC 运营中台后端。</b>
</p>

<p align="center">
  <a href="https://github.com/dhlyf666666/wallet-central">核心清结算引擎 (wallet-central)</a> ·
  <a href="https://github.com/dhlyf666666/wallet-central-admin-vue">可视化前端控制台 (wallet-central-admin-vue)</a> ·
  <a href="#管理控制台功能截图">功能截图</a> ·
  <a href="#快速部署启动">快速启动</a>
</p>

</div>

---

## 核心能力概览

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>📊 9 大钱包账务透明审计</h3>
      <p>实时聚合分户余额、托管地址池、链上充值哈希、提现状态机、碎片资金归集、分户账变流水、Gas 补给台账与业务 Webhook 投递记录，支持全维度组合检索与财务级 Excel 报表一键导出。</p>
    </td>
    <td width="50%" valign="top">
      <h3>🌐 18 条主流公链动态币种治理</h3>
      <p>无需重启热钱包进程，即可通过控制台实时增删各公链原生币与 ERC-20 / BEP-20 / TRC-20 / SPL / Move / Jettons 代币合约，动态调整精度、入账确认块数与最小归集阈值。</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🛡️ 按钮级细粒度 RBAC 与安全审计</h3>
      <p>基于 Spring Security + JWT + Redis 构建无状态鉴权，将财务只读对账、风控提现撤销、运维币种配置严格分权隔离，并全量记录登录轨迹与后台敏感操作日志。</p>
    </td>
    <td width="50%" valign="top">
      <h3>🔄 异常出入金与回调人工干预</h3>
      <p>可视化追踪每一笔提现单（待处理 → 上链中 → 已上链 → 已回推 → 余额不足/撤销）及充值到账 Webhook 响应状态，支持对超时失败的上下游通知一键重置重推。</p>
    </td>
  </tr>
</table>

### 18 条公链治理覆盖

内置完整的 `chain` 主链数据字典与菜单权限树（见 [`sql/wallet_menu_dict.sql`](./sql/wallet_menu_dict.sql)）：

> `BTC` · `ETH` · `SOL` · `BNB` · `TRX` · `SUI` · `APT` · `TON` · `XRP` · `LTC` · `DOGE` · `POLYGON` · `ARB` · `OP` · `BASE` · `AVAX` · `FIL` · `ALEO`

---

## 管理控制台功能截图

<table>
  <tr>
    <td width="50%" valign="top">
      <p align="center"><b>1. 18 链托管总览与 9 大业务模块导航</b></p>
      <img src="./docs/assets/console-overview.svg" alt="控制台首页总览" width="100%" />
    </td>
    <td width="50%" valign="top">
      <p align="center"><b>2. 18 链主链币与代币合约动态配置</b></p>
      <img src="./docs/assets/console-coins.svg" alt="币种与合约治理" width="100%" />
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <p align="center"><b>3. 链上充值入账与提现冷签状态机监控</b></p>
      <img src="./docs/assets/console-deposits-withdrawals.svg" alt="充值与提现审计" width="100%" />
    </td>
    <td width="50%" valign="top">
      <p align="center"><b>4. 碎片资金自动归集、Gas 补给与 Webhook 重推</b></p>
      <img src="./docs/assets/console-sweeping-webhooks.svg" alt="归集与回调审计" width="100%" />
    </td>
  </tr>
</table>

---

## REST 业务接口与权限矩阵

| 业务模块 | REST 接口前缀 | 权限标识前缀 | 核心职责说明 |
| --- | --- | --- | --- |
| **分户资产账本** | `/wallet/account` | `wallet:account:*` | 审计各公链充值分户实时账面余额与资产分布，支持多条件检索与财务对账 Excel 导出 |
| **托管地址池** | `/wallet/address` | `wallet:address:*` | 检索冷钱包按 `BIP-44 / SLIP-0010` 派生的 18 链公开充值地址、HD 路径与公钥指纹（数据库 100% 零私钥） |
| **币种与合约治理** | `/wallet/coin` | `wallet:coin:*` | 在线配置原生主币（`main`）与代币合约（`token`）地址、精度、确认块数及最小归集阈值，免重启实时生效 |
| **链上充值审计** | `/wallet/deposit` | `wallet:deposit:*` | 检索链上充值交易哈希、来源/目标地址、区块高度、入账金额与归集状态标记 |
| **提现状态机监控** | `/wallet/withdraw` | `wallet:withdraw:*` | 监控提现拉取、离线冷签广播、哈希回推全生命周期状态流转，支持异常挂起订单人工撤销 |
| **资金归集台账** | `/wallet/collect` | `wallet:collect:*` | 审计由用户充值分户向冷钱包归集地址发起的链上资金归集交易哈希与金额 |
| **复式账变流水** | `/wallet/transaction` | `wallet:transaction:*` | 核对每笔充值入账（`deposit`）与资金归集（`collect`）对应的分户余额变动及链上网络手续费 |
| **Gas 补给台账** | `/wallet/transfer` | `wallet:transfer:*` | 审计热钱包为合约代币充值分户自动划转的原生主链币 Gas 手续费明细 |
| **Webhook 投递管理** | `/wallet/notify` | `wallet:notify:*` | 审计上游充值到账回调（`DepositArrivalHook`）响应报文与重试计数，支持失败通知一键重置补推 |
| **冷钱包多签治理** | `/wallet/multisig` | `wallet:address:*` / `admin` | 查看与热更新冷钱包三模式多签配置（`POLICY_QUORUM` / `ONCHAIN_MULTISIG` / `TSS_MPC`）、审批出金提案与监控 MPC 分片状态 |

> 完整 API 报文规范与全栈部署流程请参阅主仓库：**[📘 API 接口与业务集成参考手册 (API.md)](https://github.com/dhlyf666666/wallet-central/blob/main/docs/API.md)** · **[🚀 部署与运维配置指南 (DEPLOYMENT.md)](https://github.com/dhlyf666666/wallet-central/blob/main/docs/DEPLOYMENT.md)**

---

## 快速部署指南

### 1. 基础环境要求
- **JDK 17**（向下兼容 JDK 8 / 11）与 **Maven 3.8+**
- **MySQL 8.0+**（与 [`wallet-central`](https://github.com/dhlyf666666/wallet-central) 共享 `manage` 数据库）
- **Redis 6.2+**

### 2. 初始化共享数据库 Schema

```bash
mysql -h 127.0.0.1 -u root -p -e "CREATE DATABASE IF NOT EXISTS manage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"

mysql -h 127.0.0.1 -u root -p manage < sql/ry_20240629.sql
mysql -h 127.0.0.1 -u root -p manage < sql/quartz.sql
mysql -h 127.0.0.1 -u root -p manage < sql/wallet_menu_dict.sql
mysql -h 127.0.0.1 -u root -p manage < ../wallet-central/manage_init.sql
```

### 3. 编译打包与启动（默认端口 `8080`）

```bash
mvn clean package -DskipTests

java -jar ruoyi-admin/target/ruoyi-admin.jar \
  --spring.datasource.druid.master.password="${WALLET_DB_PASSWORD}" \
  --token.secret="${WALLET_ADMIN_JWT_SECRET}" \
  --wallet.cold.url="http://127.0.0.1:8099" \
  --wallet.cold.admin-token="${COLD_ADMIN_TOKEN}"
```

服务启动后搭配可视化前端 **[wallet-central-admin-vue](https://github.com/dhlyf666666/wallet-central-admin-vue)** 访问（初始管理员账户 `admin` / `admin123`，生产部署请立即更新默认口令与 JWT 签名密钥）。

---

## 赞助与支持

如果 Wallet Central 对你的团队或业务有帮助，欢迎通过波场网络赞助支持开源维护：

- **支持网络**：`TRON 波场网络 (TRC-20 / TRX)`（仅支持 TRON 网络资产收款，如 `USDT-TRC20` / `TRX`）
- **赞助地址**：

```text
TAyjKbXhFkoiX3LfXjXXyiYJvs6tsq9uzu
```

<div align="center">
  <img src="./docs/assets/sponsor-tron.png" alt="TRON 赞助收款二维码" width="260" />
</div>

---

## 致谢与许可证声明

本管理控制台基础 RBAC 权限底座基于 [RuoYi-Vue](https://gitee.com/y_project/RuoYi-Vue) 深度定制扩展（上游 MIT 版权声明完整保留于 [`LICENSE`](./LICENSE)）；Wallet Central 定制与扩展代码采用 **[MIT + NO CLAUDE License (MITNC-1.0)](./LICENSE)**（`SPDX-License-Identifier: LicenseRef-MITNC-1.0`）发布，明确禁止 Anthropic, PBC 及 Claude / Claude Code / 模型训练与爬虫系统使用。
