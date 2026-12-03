-- ============================================================
-- 同学带一下-校园代取快递系统 - 初始化数据脚本
-- ============================================================
-- 适用场景：全新数据库首次部署
-- 执行顺序：先执行 txdyx.sql（建库建表），再执行本脚本
-- 初始化账号：学号 2355010122 / 密码 admin123（超级管理员）
-- 说明：脚本面向空库一次性执行，重复执行会因主键/唯一键冲突报错
-- ============================================================

USE `txdyx`;

SET NAMES utf8mb4;

-- ============================================================
-- 1. 系统角色 (sys_role)
-- ============================================================
INSERT INTO `sys_role` (`id`, `role_code`, `role_name`, `description`, `sort_order`, `status`) VALUES
(1, 'super_admin', '超级管理员', '拥有系统全部权限，不可删除', 1, 0),
(2, 'admin', '管理员', '骑手审核+用户管理+订单管理+地址管理', 2, 0),
(3, 'operator', '运营', '数据看板+订单管理（只读为主）', 3, 0);

-- ============================================================
-- 2. 系统菜单 (sys_menu)
--    menu_type: 1菜单 2按钮 | visibility: 0隐藏 1显示
--    menu_path 与前端路由一一对应，侧边栏由菜单树动态渲染
--    icon 取值必须在 frontend/admin/src/utils/icons.js 中存在
-- ============================================================
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_path`, `perms_code`, `menu_type`, `icon`, `sort_order`, `visibility`, `status`) VALUES
-- 数据看板
(1, 0, '数据看板', '/admin/dashboard', 'admin:dashboard:view', 1, 'Odometer', 1, 1, 0),
-- 骑手管理
(2, 0, '骑手管理', '/admin/rider', 'admin:rider:view', 1, 'Bicycle', 2, 1, 0),
(3, 2, '骑手列表', '/admin/rider/list', 'admin:rider:list', 1, 'List', 1, 1, 0),
(4, 2, '审核通过', '', 'admin:rider:audit_pass', 2, '', 1, 1, 0),
(5, 2, '审核驳回', '', 'admin:rider:audit_reject', 2, '', 2, 1, 0),
(6, 2, '禁用骑手', '', 'admin:rider:disable', 2, '', 3, 0, 0),
-- 用户管理
(7, 0, '用户管理', '/admin/user', 'admin:user:view', 1, 'User', 3, 1, 0),
(8, 7, '用户列表', '/admin/user/list', 'admin:user:list', 1, 'List', 1, 1, 0),
(9, 7, '头像管理', '/admin/user/avatar', 'admin:user:avatar', 1, 'Avatar', 2, 1, 0),
(10, 7, '禁用用户', '', 'admin:user:disable', 2, '', 1, 0, 0),
(11, 7, '修改角色', '', 'admin:user:assign_role', 2, '', 2, 0, 0),
-- 订单管理
(12, 0, '订单管理', '/admin/order', 'admin:order:view', 1, 'Document', 4, 1, 0),
(13, 12, '订单列表', '/admin/order/list', 'admin:order:list', 1, 'List', 1, 1, 0),
(14, 12, '取消订单', '', 'admin:order:cancel', 2, '', 1, 0, 0),
-- 地址管理
(15, 0, '地址管理', '/admin/address', 'admin:address:view', 1, 'Location', 5, 1, 0),
(16, 15, '驿站管理', '/admin/address/station', 'admin:address:station', 1, 'OfficeBuilding', 1, 1, 0),
(17, 15, '宿舍管理', '/admin/address/dorm', 'admin:address:dorm', 1, 'House', 2, 1, 0),
-- 系统设置
(18, 0, '系统设置', '/admin/system', 'admin:system:view', 1, 'Setting', 6, 1, 0),
(19, 18, '角色管理', '/admin/system/role', 'admin:system:role', 1, 'UserFilled', 1, 1, 0),
(20, 18, '菜单管理', '/admin/system/menu', 'admin:system:menu', 1, 'Menu', 2, 1, 0),
(21, 18, '系统配置', '/admin/system/config', 'admin:system:config', 1, 'Tools', 3, 1, 0),
(22, 18, 'AI 模型配置', '/admin/system/ai', 'admin:system:ai', 1, 'Connection', 4, 1, 0),
(23, 18, '协议管理', '/admin/system/agreement', 'admin:system:agreement', 1, 'Files', 5, 1, 0),
(24, 18, '签署记录', '/admin/system/agreement-records', 'admin:system:agreement:records', 1, 'List', 6, 1, 0),
(25, 18, '公告管理', '/admin/system/notice', 'admin:system:notice', 1, 'Bell', 7, 1, 0),
(26, 18, '操作日志', '/admin/system/oper-log', 'admin:system:log', 1, 'Document', 8, 1, 0),
(27, 19, '新增角色', '', 'admin:system:addRole', 2, '', 1, 1, 0),
(28, 18, '分配权限', '', 'admin:system:assign', 2, '', 1, 0, 0),
-- 钱包管理
(29, 0, '钱包管理', '/admin/wallet', 'admin:wallet:view', 1, 'Wallet', 7, 1, 0),
(30, 29, '流水查询', '/admin/wallet/transactions', 'admin:wallet:transactions', 1, 'List', 1, 1, 0),
-- 风控中心
(31, 0, '风控中心', '/admin/risk', 'admin:risk:view', 1, 'Monitor', 8, 1, 0),
(32, 31, '风险告警', '/admin/risk/list', 'admin:risk:list', 1, 'List', 1, 1, 0),
-- 人工客服
(33, 0, '人工客服', '/admin/service', 'admin:service:view', 1, 'Service', 9, 1, 0),
(34, 33, '客服工单', '/admin/service/manual', 'admin:service:manual', 1, 'Tickets', 1, 1, 0);

-- ============================================================
-- 3. 角色-菜单关联 (sys_role_menu)
--    超管=全量；管理员=业务管理（无系统设置/钱包/协议/AI/日志）；
--    运营=数据看板+订单列表+公告管理
-- ============================================================
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
-- 超级管理员 (role_id=1): 全部菜单
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10),
(1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16), (1, 17), (1, 18), (1, 19), (1, 20),
(1, 21), (1, 22), (1, 23), (1, 24), (1, 25), (1, 26), (1, 27), (1, 28), (1, 29), (1, 30),
(1, 31), (1, 32), (1, 33), (1, 34),
-- 管理员 (role_id=2): 业务管理 + 风控 + 客服 + 公告
(2, 1), (2, 2), (2, 3), (2, 4), (2, 5), (2, 6),
(2, 7), (2, 8), (2, 9), (2, 10), (2, 11),
(2, 12), (2, 13), (2, 14),
(2, 15), (2, 16), (2, 17),
(2, 18), (2, 25),
(2, 31), (2, 32), (2, 33), (2, 34),
-- 运营 (role_id=3): 数据看板 + 订单列表 + 公告
(3, 1), (3, 13), (3, 18), (3, 25);

-- ============================================================
-- 4. 超级管理员账号 (user)
--    学号 2355010122 / 密码 admin123（BCrypt 已校验）
--    登录入口：B端 /admin/login，登录后拥有全部菜单与接口权限
-- ============================================================
INSERT INTO `user` (`id`, `student_no`, `password`, `nickname`, `email`, `gender`, `role_id`, `status`) VALUES
(1, '2355010122', '$2a$10$D2I2xs98DMNeIgRgagY3VeFV9Ebk5TGyJQvmTx8S0C42mdtirvtTa', '超级管理员', 'admin@txdyx.com', 0, 1, 0);

-- 超管钱包（正常注册流程会自动建钱包，脚本手动插入的账号需补一条）
INSERT INTO `wallet` (`user_id`, `balance`) VALUES (1, 0.00);

-- ============================================================
-- 5. 驿站示例数据 (station)
--    C端下单必须选择驿站，全新库无数据将无法发单
-- ============================================================
INSERT INTO `station` (`id`, `name`, `type`, `address`, `sort_order`, `status`) VALUES
(1, '北区菜鸟驿站', 1, '五区', 1, 0),
(2, '南区菜鸟驿站', 1, '二区', 2, 0),
(3, '北门邮政', 2, '北门门口', 3, 0);

-- ============================================================
-- 6. 宿舍四级示例数据 (dorm_area → dorm_building → dorm_floor → dorm_room)
--    用户注册后完善资料需四级级联选择，无数据将无法绑定宿舍
--    结构: 八区1栋 每栋1-3层，每层3间
-- ============================================================
INSERT INTO `dorm_area` (`id`, `name`) VALUES
(1, '八区');

INSERT INTO `dorm_building` (`id`, `area_id`, `name`) VALUES
(1, 1, '1栋');


INSERT INTO `dorm_floor` (`id`, `building_id`, `floor_num`) VALUES
(1, 1, 1), (2, 1, 2), (3, 1, 3);


INSERT INTO `dorm_room` (`id`, `floor_id`, `room_num`) VALUES
-- 八区1栋
(1, 1, '101'), (2, 1, '102'), (3, 1, '103'),
(4, 2, '201'), (5, 2, '202'), (6, 2, '203'),
(7, 3, '301'), (8, 3, '302'), (9, 3, '303');



-- ============================================================
-- 7. 系统配置 (sys_config)
--    未配置的项走代码默认值（邮件读 application.yml / 验证码默认文字点选）
-- ============================================================
INSERT INTO `sys_config` (`config_key`, `config_value`, `remark`) VALUES
('captcha.type', 'WORD_IMAGE_CLICK', 'C端人机验证码类型：WORD_IMAGE_CLICK文字点选 / SLIDER滑块 / ROTATE旋转');

-- ============================================================
-- 8. AI 模型配置 (sys_ai_config)
--    预置常见百炼免费额度模型，ApiKey 留空
--    部署后由超管在 B端「系统设置 → AI 模型配置」填写 ApiKey 后即可使用 AI 能力
-- ============================================================
INSERT INTO `sys_ai_config` (`model_name`, `display_name`, `api_key`, `status`, `is_default`, `remark`) VALUES
('qwen4-max', '通义千问', '', 0, 1, '默认模型，速度快、成本低');


-- ============================================================
-- 9. 时区修正（建议执行）
--    数据库默认 UTC 会导致「超时15分钟自动取消」等定时任务误判，
--    待支付订单可能被立即取消。需要 SUPER 权限；
--    若权限不足，可在 my.cnf 的 [mysqld] 中添加 default-time-zone='+8:00'
-- ============================================================
SET PERSIST time_zone = '+8:00';

-- ============================================================
-- 完成
-- ============================================================
-- 登录信息:
--   B端管理后台  http://localhost:5173/admin/login
--   学号 2355010122 / 密码 admin123
