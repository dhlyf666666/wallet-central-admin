<div align="center">

**🌐 English** &nbsp;|&nbsp; **[🇨🇳 简体中文](./README.zh-CN.md)**

<br/>

<img src="./docs/assets/hero-banner.svg" alt="Wallet Central Admin Banner" width="100%" />

<br/>

[![Java](https://img.shields.io/badge/Java-17%20%7C%208-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.5.15-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Mainnets](https://img.shields.io/badge/Mainnets-18%20Chains-0EA5E9?style=for-the-badge)](#18-chain-governance-coverage)
[![Security](https://img.shields.io/badge/Auth-JWT%20%2B%20RBAC-8B5CF6?style=for-the-badge)](https://spring.io/projects/spring-security)
[![License: MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0%20(NO%20CLAUDE)-EF4444?style=for-the-badge)](./LICENSE)

<p align="center">
  <b>Enterprise asset auditing, multi-chain token governance, webhook delivery monitoring, and fine-grained RBAC backend for <a href="https://github.com/dhlyf666666/wallet-central">Wallet Central</a>.</b>
</p>

<p align="center">
  <a href="https://github.com/dhlyf666666/wallet-central">Core Clearing Engine (wallet-central)</a> ·
  <a href="https://github.com/dhlyf666666/wallet-central-admin-vue">Web Console Frontend (wallet-central-admin-vue)</a> ·
  <a href="#console-feature-gallery">Screenshots</a> ·
  <a href="#quick-start">Quick Start</a> ·
  <a href="./README.zh-CN.md">中文文档</a>
</p>

</div>

---

## Core Capabilities

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>📊 9 Financial Custody &amp; Auditing Modules</h3>
      <p>Inspect sub-account balances, cold-allocated deposit address pools, on-chain deposit hashes, withdrawal state machines, dust sweeping records, double-entry ledger transactions, gas top-ups, and webhook delivery queues with one-click Excel financial exports.</p>
    </td>
    <td width="50%" valign="top">
      <h3>🌐 Live 18-Mainnet Coin &amp; Token Governance</h3>
      <p>Onboard native coins and ERC-20 / BEP-20 / TRC-20 / SPL / Move / Jetton contracts dynamically — adjust decimals, block confirmation thresholds, and minimum sweep thresholds without restarting hot wallet workers.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🛡️ Button-Level RBAC &amp; Audit Trails</h3>
      <p>Stateless Spring Security + JWT + Redis authentication separates read-only finance reconciliation, risk withdrawal cancellation, and DevOps token configuration with full login and operation audit logs.</p>
    </td>
    <td width="50%" valign="top">
      <h3>🔄 Exception Intervention &amp; Webhook Replay</h3>
      <p>Track every withdrawal stage (<code>SAVED → PENDING → HASHED → PUSHED</code>) and inspect <code>HMAC-SHA256</code> deposit webhook responses with one-click manual retry for upstream outages.</p>
    </td>
  </tr>
</table>

### 18-Chain Governance Coverage

Pre-seeded with the full `chain` dictionary and RBAC menu tree in [`sql/wallet_menu_dict.sql`](./sql/wallet_menu_dict.sql):

> `BTC` · `ETH` · `SOL` · `BNB` · `TRX` · `SUI` · `APT` · `TON` · `XRP` · `LTC` · `DOGE` · `POLYGON` · `ARB` · `OP` · `BASE` · `AVAX` · `FIL` · `ALEO`

---

## Console Feature Gallery

<table>
  <tr>
    <td width="50%" valign="top">
      <p align="center"><b>1. 18-Chain Custody Overview &amp; Architecture Dashboard</b></p>
      <img src="./docs/assets/console-overview.svg" alt="Console Overview" width="100%" />
    </td>
    <td width="50%" valign="top">
      <p align="center"><b>2. Multi-Chain Coins &amp; Smart Contract Governance</b></p>
      <img src="./docs/assets/console-coins.svg" alt="Coins & Contracts" width="100%" />
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <p align="center"><b>3. On-Chain Deposit Clearing &amp; Withdrawal State Machine</b></p>
      <img src="./docs/assets/console-deposits-withdrawals.svg" alt="Deposits & Withdrawals" width="100%" />
    </td>
    <td width="50%" valign="top">
      <p align="center"><b>4. Automated Sweeping, Gas Top-Up &amp; Webhook Audit</b></p>
      <img src="./docs/assets/console-sweeping-webhooks.svg" alt="Sweeping & Webhooks" width="100%" />
    </td>
  </tr>
</table>

---

## REST API & RBAC Permission Matrix

| Module | Endpoint Prefix | Permission Prefix | Responsibilities |
| --- | --- | --- | --- |
| **Custody Accounts** | `/wallet/account` | `wallet:account:*` | Sub-account balance auditing, multi-chain filtering & financial Excel export |
| **Deposit Addresses** | `/wallet/address` | `wallet:address:*` | Audit cold-wallet derived public deposit addresses, HD paths & key fingerprints (100% zero private keys in DB) |
| **Coins & Contracts** | `/wallet/coin` | `wallet:coin:*` | Live configuration of native coins (`main`) & token contracts (`token`), decimals, confirmations & sweep thresholds |
| **On-Chain Deposits** | `/wallet/deposit` | `wallet:deposit:*` | Search deposit tx hashes, block heights, amounts, crediting & consolidation status |
| **Withdrawals** | `/wallet/withdraw` | `wallet:withdraw:*` | Monitor withdrawal clearing FSM (`SAVED → PENDING → HASHED → PUSHED`) & trigger manual cancellation on anomalies |
| **Fund Consolidation** | `/wallet/collect` | `wallet:collect:*` | Audit automated consolidation transfers from deposit sub-accounts to your cold wallet |
| **Ledger Transactions** | `/wallet/transaction` | `wallet:transaction:*` | Reconcile double-entry sub-account balance mutations & network fees |
| **Gas Sponsorship** | `/wallet/transfer` | `wallet:transfer:*` | Audit native gas sponsorship dispatched from hot wallets to token deposit accounts |
| **Webhook Notifications** | `/wallet/notify` | `wallet:notify:*` | Monitor `DepositArrivalHook` delivery responses, retry counts & manual replay |
| **Multi-Sig Governance** | `/wallet/multisig` | `wallet:address:*` / `admin` | Inspect/update cold wallet 3-mode multi-sig policies (`POLICY_QUORUM` / `ONCHAIN_MULTISIG` / `TSS_MPC`), approve proposals & monitor MPC shards |

> For full endpoint contracts and production deployment steps, refer to **[📘 API Reference & Integration Manual (API.md)](https://github.com/dhlyf666666/wallet-central/blob/main/docs/API.md)** and **[🚀 Deployment & Operations Guide (DEPLOYMENT.md)](https://github.com/dhlyf666666/wallet-central/blob/main/docs/DEPLOYMENT.md)**.

---

## 3-Step Quick Start

### Step 1: Prerequisites
- **JDK 17** (compatible with JDK 8 / 11) & **Maven 3.8+**
- **MySQL 8.0+** (shares the `manage` database with [`wallet-central`](https://github.com/dhlyf666666/wallet-central))
- **Redis 6.2+**

### Step 2: Import Database Tables (in Order)

```bash
mysql -h 127.0.0.1 -u root -p -e "CREATE DATABASE IF NOT EXISTS manage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"

mysql -h 127.0.0.1 -u root -p manage < sql/ry_20240629.sql
mysql -h 127.0.0.1 -u root -p manage < sql/quartz.sql
mysql -h 127.0.0.1 -u root -p manage < sql/wallet_menu_dict.sql
mysql -h 127.0.0.1 -u root -p manage < ../wallet-central/manage_init.sql
```

### Step 3: Build & Launch (Default Port `8080`)

```bash
mvn clean package -DskipTests

java -jar ruoyi-admin/target/ruoyi-admin.jar \
  --spring.datasource.druid.master.password="YOUR_MYSQL_PASSWORD" \
  --token.secret="REPLACE_WITH_RANDOM_32_CHAR_JWT_SECRET" \
  --wallet.cold.url="http://127.0.0.1:8099" \
  --wallet.cold.admin-token="SAME_COLD_ADMIN_TOKEN_AS_WALLET_COLD"
```

Pair with **[wallet-central-admin-vue](https://github.com/dhlyf666666/wallet-central-admin-vue)** to log in (initial account: `admin` / `admin123` — change immediately in production).

---

## Sponsor & Support

If Wallet Central helps your team or product, consider supporting ongoing open-source development:

- **Network:** `TRON (TRC-20 / TRX)` *(TRON network assets only, e.g., USDT-TRC20 / TRX)*
- **Address:**

```text
TAyjKbXhFkoiX3LfXjXXyiYJvs6tsq9uzu
```

<div align="center">
  <img src="./docs/assets/sponsor-tron.png" alt="TRON Sponsor QR Code" width="260" />
</div>

---

## Acknowledgements & License

RBAC foundation customized from [RuoYi-Vue](https://gitee.com/y_project/RuoYi-Vue) (upstream MIT notice preserved in [`LICENSE`](./LICENSE)). Wallet Central contributions are released under the **[MIT + NO CLAUDE License (MITNC-1.0)](./LICENSE)** (`SPDX-License-Identifier: LicenseRef-MITNC-1.0`), explicitly excluding Anthropic, PBC and Claude / Claude Code / Anthropic training pipelines.
