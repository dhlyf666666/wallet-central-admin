-- =============================================
-- 中心化钱包后台扩展 SQL：主链字典 + 钱包管理动态菜单与权限
-- =============================================

-- 1. 主链类型字典（前端所有 wallet 页面均依赖 dicts: ['chain']）
DELETE FROM sys_dict_data WHERE dict_type = 'chain';
DELETE FROM sys_dict_type WHERE dict_type = 'chain';

INSERT INTO sys_dict_type VALUES (100, '主链类型', 'chain', '0', 'admin', sysdate(), '', null, '中心化钱包支持的主链列表');

INSERT INTO sys_dict_data VALUES (100,  1, 'ETH',     'ETH',     'chain', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, 'Ethereum 主网');
INSERT INTO sys_dict_data VALUES (101,  2, 'BNB',     'BNB',     'chain', '', 'warning', 'N', '0', 'admin', sysdate(), '', null, 'BNB Smart Chain');
INSERT INTO sys_dict_data VALUES (102,  3, 'TRX',     'TRX',     'chain', '', 'danger',  'N', '0', 'admin', sysdate(), '', null, 'TRON 主网');
INSERT INTO sys_dict_data VALUES (103,  4, 'BTC',     'BTC',     'chain', '', 'warning', 'N', '0', 'admin', sysdate(), '', null, 'Bitcoin 主网');
INSERT INTO sys_dict_data VALUES (104,  5, 'SOL',     'SOL',     'chain', '', 'success', 'N', '0', 'admin', sysdate(), '', null, 'Solana 主网');
INSERT INTO sys_dict_data VALUES (105,  6, 'SUI',     'SUI',     'chain', '', 'primary', 'N', '0', 'admin', sysdate(), '', null, 'Sui Network');
INSERT INTO sys_dict_data VALUES (106,  7, 'APT',     'APT',     'chain', '', 'info',    'N', '0', 'admin', sysdate(), '', null, 'Aptos 主网');
INSERT INTO sys_dict_data VALUES (107,  8, 'TON',     'TON',     'chain', '', 'primary', 'N', '0', 'admin', sysdate(), '', null, 'The Open Network');
INSERT INTO sys_dict_data VALUES (108,  9, 'XRP',     'XRP',     'chain', '', 'default', 'N', '0', 'admin', sysdate(), '', null, 'XRP Ledger');
INSERT INTO sys_dict_data VALUES (109, 10, 'LTC',     'LTC',     'chain', '', 'info',    'N', '0', 'admin', sysdate(), '', null, 'Litecoin 主网');
INSERT INTO sys_dict_data VALUES (110, 11, 'DOGE',    'DOGE',    'chain', '', 'warning', 'N', '0', 'admin', sysdate(), '', null, 'Dogecoin 主网');
INSERT INTO sys_dict_data VALUES (111, 12, 'POLYGON', 'POLYGON', 'chain', '', 'primary', 'N', '0', 'admin', sysdate(), '', null, 'Polygon PoS (ChainId 137)');
INSERT INTO sys_dict_data VALUES (112, 13, 'ARB',     'ARB',     'chain', '', 'primary', 'N', '0', 'admin', sysdate(), '', null, 'Arbitrum One (ChainId 42161)');
INSERT INTO sys_dict_data VALUES (113, 14, 'OP',      'OP',      'chain', '', 'danger',  'N', '0', 'admin', sysdate(), '', null, 'Optimism (ChainId 10)');
INSERT INTO sys_dict_data VALUES (114, 15, 'BASE',    'BASE',    'chain', '', 'primary', 'N', '0', 'admin', sysdate(), '', null, 'Base Mainnet (ChainId 8453)');
INSERT INTO sys_dict_data VALUES (115, 16, 'AVAX',    'AVAX',    'chain', '', 'danger',  'N', '0', 'admin', sysdate(), '', null, 'Avalanche C-Chain (ChainId 43114)');
INSERT INTO sys_dict_data VALUES (116, 17, 'FIL',     'FIL',     'chain', '', 'info',    'N', '0', 'admin', sysdate(), '', null, 'Filecoin 主网');
INSERT INTO sys_dict_data VALUES (117, 18, 'ALEO',    'ALEO',    'chain', '', 'default', 'N', '0', 'admin', sysdate(), '', null, 'Aleo Network');

-- 2. 钱包管理菜单与按钮权限（同时移除模板自带的外部官网链接菜单）
DELETE FROM sys_menu WHERE menu_id = 4;
DELETE FROM sys_menu WHERE menu_id >= 2000 AND menu_id < 2200;

-- 一级目录：钱包管理（排在最前 order_num = 0）
INSERT INTO sys_menu VALUES ('2000', '钱包管理', '0', '0', 'wallet', null, '', '', 1, 0, 'M', '0', '0', '', 'money', 'admin', sysdate(), '', null, '中心化热钱包业务管理目录');

-- 二级菜单（9个核心模块）
INSERT INTO sys_menu VALUES ('2001', '钱包账户',   '2000', '1', 'account',     'wallet/account/index',     '', '', 1, 0, 'C', '0', '0', 'wallet:account:list',     'peoples', 'admin', sysdate(), '', null, '钱包账户列表');
INSERT INTO sys_menu VALUES ('2002', '充值地址',   '2000', '2', 'address',     'wallet/address/index',     '', '', 1, 0, 'C', '0', '0', 'wallet:address:list',     'Post',    'admin', sysdate(), '', null, '用户充值地址列表');
INSERT INTO sys_menu VALUES ('2003', '币种合约',   '2000', '3', 'coin',        'wallet/coin/index',        '', '', 1, 0, 'C', '0', '0', 'wallet:coin:list',        'star',    'admin', sysdate(), '', null, '主链币与代币合约配置');
INSERT INTO sys_menu VALUES ('2004', '充值记录',   '2000', '4', 'deposit',     'wallet/deposit/index',     '', '', 1, 0, 'C', '0', '0', 'wallet:deposit:list',     'logininfor', 'admin', sysdate(), '', null, '链上充值入账记录');
INSERT INTO sys_menu VALUES ('2005', '提现记录',   '2000', '5', 'withdraw',    'wallet/withdraw/index',    '', '', 1, 0, 'C', '0', '0', 'wallet:withdraw:list',    'guide',   'admin', sysdate(), '', null, '链上提现出金记录');
INSERT INTO sys_menu VALUES ('2006', '归集记录',   '2000', '6', 'collect',     'wallet/collect/index',     '', '', 1, 0, 'C', '0', '0', 'wallet:collect:list',     'nested',  'admin', sysdate(), '', null, '充值地址资金归集记录');
INSERT INTO sys_menu VALUES ('2007', '账户流水',   '2000', '7', 'transaction', 'wallet/transaction/index', '', '', 1, 0, 'C', '0', '0', 'wallet:transaction:list', 'list',    'admin', sysdate(), '', null, '钱包账户账变流水');
INSERT INTO sys_menu VALUES ('2008', '手续费转账', '2000', '8', 'transfer',    'wallet/transfer/index',    '', '', 1, 0, 'C', '0', '0', 'wallet:transfer:list',    'build',   'admin', sysdate(), '', null, '热钱包补充归集Gas记录');
INSERT INTO sys_menu VALUES ('2009', '回调通知',   '2000', '9', 'notify',      'wallet/notify/index',      '', '', 1, 0, 'C', '0', '0', 'wallet:notify:list',      'message', 'admin', sysdate(), '', null, '充值到账钩子通知记录');

-- 三级按钮权限
-- account
INSERT INTO sys_menu VALUES ('2010', '账户查询', '2001', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:account:query',  '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2011', '账户新增', '2001', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:account:add',    '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2012', '账户修改', '2001', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:account:edit',   '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2013', '账户删除', '2001', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:account:remove', '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2014', '账户导出', '2001', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:account:export', '#', 'admin', sysdate(), '', null, '');

-- address
INSERT INTO sys_menu VALUES ('2020', '地址查询', '2002', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:address:query',  '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2021', '地址新增', '2002', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:address:add',    '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2022', '地址修改', '2002', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:address:edit',   '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2023', '地址删除', '2002', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:address:remove', '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2024', '地址导出', '2002', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:address:export', '#', 'admin', sysdate(), '', null, '');

-- coin
INSERT INTO sys_menu VALUES ('2030', '币种查询', '2003', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:coin:query',  '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2031', '币种新增', '2003', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:coin:add',    '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2032', '币种修改', '2003', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:coin:edit',   '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2033', '币种删除', '2003', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:coin:remove', '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2034', '币种导出', '2003', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:coin:export', '#', 'admin', sysdate(), '', null, '');

-- deposit
INSERT INTO sys_menu VALUES ('2040', '充值查询', '2004', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:deposit:query',  '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2041', '充值新增', '2004', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:deposit:add',    '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2042', '充值修改', '2004', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:deposit:edit',   '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2043', '充值删除', '2004', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:deposit:remove', '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2044', '充值导出', '2004', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:deposit:export', '#', 'admin', sysdate(), '', null, '');

-- withdraw
INSERT INTO sys_menu VALUES ('2050', '提现查询', '2005', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:withdraw:query',  '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2051', '提现新增', '2005', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:withdraw:add',    '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2052', '提现修改', '2005', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:withdraw:edit',   '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2053', '提现删除', '2005', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:withdraw:remove', '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2054', '提现导出', '2005', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:withdraw:export', '#', 'admin', sysdate(), '', null, '');

-- collect
INSERT INTO sys_menu VALUES ('2060', '归集查询', '2006', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:collect:query',  '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2061', '归集新增', '2006', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:collect:add',    '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2062', '归集修改', '2006', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:collect:edit',   '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2063', '归集删除', '2006', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:collect:remove', '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2064', '归集导出', '2006', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:collect:export', '#', 'admin', sysdate(), '', null, '');

-- transaction
INSERT INTO sys_menu VALUES ('2070', '流水查询', '2007', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:transaction:query',  '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2071', '流水新增', '2007', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:transaction:add',    '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2072', '流水修改', '2007', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:transaction:edit',   '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2073', '流水删除', '2007', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:transaction:remove', '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2074', '流水导出', '2007', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:transaction:export', '#', 'admin', sysdate(), '', null, '');

-- transfer
INSERT INTO sys_menu VALUES ('2080', '手续费查询', '2008', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:transfer:query',  '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2081', '手续费新增', '2008', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:transfer:add',    '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2082', '手续费修改', '2008', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:transfer:edit',   '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2083', '手续费删除', '2008', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:transfer:remove', '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2084', '手续费导出', '2008', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:transfer:export', '#', 'admin', sysdate(), '', null, '');

-- notify
INSERT INTO sys_menu VALUES ('2090', '通知查询', '2009', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:notify:query',  '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2091', '通知新增', '2009', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:notify:add',    '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2092', '通知修改', '2009', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:notify:edit',   '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2093', '通知删除', '2009', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:notify:remove', '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES ('2094', '通知导出', '2009', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'wallet:notify:export', '#', 'admin', sysdate(), '', null, '');
