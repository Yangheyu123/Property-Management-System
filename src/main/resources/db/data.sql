insert into sys_role(role_code, role_name, description) values
('ADMIN', '系统管理员', '拥有全部管理权限'),
('PROPERTY', '物业人员', '负责报修、投诉、收费等业务'),
('OWNER', '业主', '查看个人房屋和服务记录'),
('FINANCE', '财务专员', '负责账单生成和缴费登记'),
('MAINTAINER', '维修人员', '负责报修派单和现场处理');

insert into sys_permission(permission_code, permission_name, permission_type, path) values
('dashboard:view', '数据看板', 'MENU', '/dashboard'),
('system:user', '用户管理', 'MENU', '/system/users'),
('system:role', '角色管理', 'MENU', '/system/roles'),
('base:community', '小区管理', 'MENU', '/base/communities'),
('base:house', '房屋管理', 'MENU', '/base/houses'),
('service:repair', '报修管理', 'MENU', '/service/repairs'),
('service:complaint', '投诉建议', 'MENU', '/service/complaints'),
('finance:fee', '费用项目', 'MENU', '/finance/fee-items'),
('finance:bill', '账单管理', 'MENU', '/finance/bills'),
('finance:payment', '缴费记录', 'MENU', '/finance/payments');

insert into sys_user(username, password, nickname, phone, email, role_id, enabled) values
('admin', 'admin123', '系统管理员', '13800000001', 'admin@example.com', 1, 1),
('property', '123456', '物业客服', '13800000002', 'service@example.com', 2, 1),
('owner', '123456', '演示业主', '13800000003', 'owner@example.com', 3, 1),
('finance', '123456', '财务专员', '13800000004', 'finance@example.com', 4, 1),
('repair', '123456', '维修主管', '13800000005', 'repair@example.com', 5, 1),
('security', '123456', '安保值班', '13800000006', 'security@example.com', 2, 1),
('disabled', '123456', '停用账号', '13800000007', 'disabled@example.com', 2, 0);

insert into biz_community(name, address, manager, phone, building_count) values
('云澜花园', '杭州市滨江区春晓路 66 号', '周敏', '0571-88000001', 3),
('星河湾小区', '杭州市西湖区文三路 188 号', '陈凯', '0571-88000002', 2),
('江南里', '杭州市上城区望江东路 99 号', '罗嘉', '0571-88000003', 2),
('湖畔名邸', '杭州市余杭区良睦路 288 号', '叶宁', '0571-88000004', 2);

insert into biz_building(community_id, name, floors, unit_count) values
(1, '1 栋', 18, 2),
(1, '2 栋', 24, 2),
(1, '3 栋', 20, 2),
(2, 'A 座', 26, 3),
(2, 'B 座', 18, 2),
(3, '南苑 1 栋', 16, 2),
(3, '北苑 2 栋', 22, 2),
(4, '湖景 1 栋', 28, 2),
(4, '湖景 2 栋', 30, 2);

insert into biz_house(building_id, room_no, area, status) values
(1, '1-101', 89.50, 'OCCUPIED'),
(1, '1-102', 92.20, 'VACANT'),
(1, '1-1201', 108.30, 'OCCUPIED'),
(2, '2-801', 96.80, 'OCCUPIED'),
(2, '2-1801', 120.00, 'OCCUPIED'),
(3, '3-501', 88.00, 'RENTED'),
(3, '3-1602', 116.40, 'VACANT'),
(4, 'A-1208', 76.80, 'RENTED'),
(4, 'A-1806', 101.20, 'OCCUPIED'),
(5, 'B-602', 84.60, 'OCCUPIED'),
(5, 'B-1501', 118.90, 'VACANT'),
(6, '南1-702', 93.40, 'OCCUPIED'),
(6, '南1-1001', 106.50, 'RENTED'),
(7, '北2-1103', 99.90, 'OCCUPIED'),
(7, '北2-2101', 128.00, 'VACANT'),
(8, '湖1-902', 112.80, 'OCCUPIED'),
(8, '湖1-2602', 142.60, 'OCCUPIED'),
(9, '湖2-1205', 90.70, 'RENTED'),
(9, '湖2-2001', 135.20, 'OCCUPIED'),
(9, '湖2-2802', 151.00, 'VACANT');

insert into biz_owner(name, phone, id_card, gender) values
('林婉清', '13910001001', '330102199402121245', '女'),
('沈知远', '13910001002', '330102199003081239', '男'),
('许亦航', '13910001003', '330102198806171231', '男'),
('唐沐雪', '13910001004', '330102199608231244', '女'),
('顾承安', '13910001005', '330102198912141232', '男'),
('韩若宁', '13910001006', '330102199501071245', '女'),
('陆景行', '13910001007', '330102198706091238', '男'),
('秦舒雅', '13910001008', '330102199707191249', '女'),
('江明澈', '13910001009', '330102199111301231', '男'),
('程予安', '13910001010', '330102199305201245', '女'),
('苏念北', '13910001011', '330102198811111233', '男'),
('梁语桐', '13910001012', '330102199912021248', '女'),
('何嘉树', '13910001013', '330102199210151236', '男'),
('温南枝', '13910001014', '330102199604181247', '女'),
('赵启铭', '13910001015', '330102198803221237', '男');

insert into biz_owner_house(owner_id, house_id, relation_type) values
(1, 1, 'OWNER'),
(2, 5, 'OWNER'),
(3, 8, 'TENANT'),
(4, 3, 'OWNER'),
(5, 4, 'OWNER'),
(6, 6, 'TENANT'),
(7, 9, 'OWNER'),
(8, 10, 'OWNER'),
(9, 12, 'OWNER'),
(10, 13, 'TENANT'),
(11, 14, 'OWNER'),
(12, 16, 'OWNER'),
(13, 17, 'OWNER'),
(14, 18, 'TENANT'),
(15, 19, 'OWNER');

insert into biz_repair(owner_name, phone, house_address, category, content, status, handler, appointment_time, finish_time, evaluate_score, evaluate_content) values
('林婉清', '13910001001', '云澜花园 1 栋 1-101', '水电维修', '厨房水龙头漏水，需要上门检修。', 'ASSIGNED', '李师傅', current_timestamp, null, null, null),
('沈知远', '13910001002', '云澜花园 2 栋 2-1801', '公共设施', '18 楼走廊照明灯不亮。', 'PROCESSING', '王师傅', current_timestamp, null, null, null),
('许亦航', '13910001003', '星河湾小区 A 座 A-1208', '门禁故障', '单元门门禁刷卡无反应。', 'PENDING', null, null, null, null, null),
('唐沐雪', '13910001004', '云澜花园 1 栋 1-1201', '电梯问题', '电梯运行时有异响，请安排检查。', 'DONE', '赵师傅', current_timestamp, current_timestamp, 5, '处理及时'),
('顾承安', '13910001005', '云澜花园 2 栋 2-801', '下水管道', '卫生间地漏反味明显。', 'PENDING', null, null, null, null, null),
('韩若宁', '13910001006', '云澜花园 3 栋 3-501', '墙面渗水', '雨后阳台墙面有水痕。', 'ASSIGNED', '孙师傅', current_timestamp, null, null, null),
('陆景行', '13910001007', '星河湾小区 A 座 A-1806', '公共设施', '地下车库出口指示灯损坏。', 'PROCESSING', '王师傅', current_timestamp, null, null, null),
('秦舒雅', '13910001008', '星河湾小区 B 座 B-602', '门窗维修', '客厅窗户锁扣松动。', 'DONE', '李师傅', current_timestamp, current_timestamp, 4, '已修好'),
('江明澈', '13910001009', '江南里 南苑 1 栋 南1-702', '网络弱电', '入户弱电箱接口松动。', 'RATED', '钱师傅', current_timestamp, current_timestamp, 5, '服务专业'),
('程予安', '13910001010', '江南里 南苑 1 栋 南1-1001', '空调排水', '空调外机排水影响楼下。', 'PENDING', null, null, null, null, null),
('苏念北', '13910001011', '江南里 北苑 2 栋 北2-1103', '照明维修', '楼道感应灯延迟严重。', 'ASSIGNED', '赵师傅', current_timestamp, null, null, null),
('梁语桐', '13910001012', '湖畔名邸 湖景 1 栋 湖1-902', '停车设施', '车位地锁无法升起。', 'PROCESSING', '孙师傅', current_timestamp, null, null, null);

insert into biz_complaint(owner_name, phone, content, status, reply, handler) values
('林婉清', '13910001001', '地下车库夜间噪声较大，希望加强巡查。', 'REPLIED', '已安排安保增加 22 点后的巡查频次。', '物业客服'),
('沈知远', '13910001002', '楼道堆放杂物影响通行。', 'PROCESSING', null, '物业客服'),
('许亦航', '13910001003', '快递柜周边卫生需要及时清理。', 'PENDING', null, null),
('唐沐雪', '13910001004', '小区北门晚高峰车辆排队较长。', 'PROCESSING', null, '安保值班'),
('顾承安', '13910001005', '绿化带有枯枝未及时清理。', 'REPLIED', '园区保洁已完成清理，并安排每周巡检。', '物业客服'),
('韩若宁', '13910001006', '电梯广告音量偏大。', 'PENDING', null, null),
('陆景行', '13910001007', '儿童活动区设备需要维护。', 'REPLIED', '已联系维保单位本周内完成检查。', '物业客服'),
('秦舒雅', '13910001008', '宠物管理提醒不够明显。', 'CLOSED', '已增设文明养宠提示牌。', '物业客服'),
('江明澈', '13910001009', '地下室潮湿气味明显。', 'PROCESSING', null, '物业客服'),
('程予安', '13910001010', '垃圾分类点早晨清运时间偏晚。', 'PENDING', null, null);

insert into biz_fee_item(name, charge_type, unit_price, description, enabled) values
('物业费', '按面积/月', 2.80, '住宅物业服务费', 1),
('停车费', '按车位/月', 300.00, '固定车位月租', 1),
('水费', '按用量', 4.20, '代收水费', 1),
('电费', '按用量', 0.62, '代收电费', 1),
('电梯维护费', '按户/月', 35.00, '公共电梯维保分摊', 1),
('装修保证金', '一次性', 2000.00, '装修施工保证金', 0);

insert into biz_bill(owner_name, house_address, fee_item, amount, bill_month, status, due_date, paid_time) values
('林婉清', '云澜花园 1 栋 1-101', '物业费', 250.60, '2026-07', 'UNPAID', '2026-07-31', null),
('沈知远', '云澜花园 2 栋 2-1801', '物业费', 336.00, '2026-07', 'PAID', '2026-07-31', current_timestamp),
('许亦航', '星河湾小区 A 座 A-1208', '停车费', 300.00, '2026-07', 'UNPAID', '2026-07-31', null),
('唐沐雪', '云澜花园 1 栋 1-1201', '物业费', 303.24, '2026-07', 'PAID', '2026-07-31', current_timestamp),
('顾承安', '云澜花园 2 栋 2-801', '物业费', 271.04, '2026-07', 'UNPAID', '2026-07-31', null),
('韩若宁', '云澜花园 3 栋 3-501', '物业费', 246.40, '2026-07', 'UNPAID', '2026-07-31', null),
('陆景行', '星河湾小区 A 座 A-1806', '物业费', 283.36, '2026-07', 'PAID', '2026-07-31', current_timestamp),
('秦舒雅', '星河湾小区 B 座 B-602', '停车费', 300.00, '2026-07', 'PAID', '2026-07-31', current_timestamp),
('江明澈', '江南里 南苑 1 栋 南1-702', '物业费', 261.52, '2026-07', 'UNPAID', '2026-07-31', null),
('程予安', '江南里 南苑 1 栋 南1-1001', '水费', 86.40, '2026-07', 'PAID', '2026-07-31', current_timestamp),
('苏念北', '江南里 北苑 2 栋 北2-1103', '物业费', 279.72, '2026-07', 'UNPAID', '2026-07-31', null),
('梁语桐', '湖畔名邸 湖景 1 栋 湖1-902', '电梯维护费', 35.00, '2026-07', 'PAID', '2026-07-31', current_timestamp),
('何嘉树', '湖畔名邸 湖景 1 栋 湖1-2602', '物业费', 399.28, '2026-07', 'UNPAID', '2026-07-31', null),
('温南枝', '湖畔名邸 湖景 2 栋 湖2-1205', '停车费', 300.00, '2026-07', 'UNPAID', '2026-07-31', null),
('赵启铭', '湖畔名邸 湖景 2 栋 湖2-2001', '物业费', 378.56, '2026-07', 'PAID', '2026-07-31', current_timestamp),
('林婉清', '云澜花园 1 栋 1-101', '水费', 72.80, '2026-06', 'PAID', '2026-06-30', current_timestamp),
('沈知远', '云澜花园 2 栋 2-1801', '停车费', 300.00, '2026-06', 'PAID', '2026-06-30', current_timestamp),
('许亦航', '星河湾小区 A 座 A-1208', '电费', 158.26, '2026-06', 'UNPAID', '2026-06-30', null);

insert into biz_payment(bill_id, payer, amount, pay_method, pay_time, remark) values
(2, '沈知远', 336.00, '微信', current_timestamp, '演示数据'),
(4, '唐沐雪', 303.24, '支付宝', current_timestamp, '物业费缴纳'),
(7, '陆景行', 283.36, '银行卡', current_timestamp, '线上缴费'),
(8, '秦舒雅', 300.00, '微信', current_timestamp, '停车费'),
(10, '程予安', 86.40, '现金', current_timestamp, '前台登记'),
(12, '梁语桐', 35.00, '微信', current_timestamp, '电梯维护费'),
(15, '赵启铭', 378.56, '支付宝', current_timestamp, '物业费缴纳'),
(16, '林婉清', 72.80, '微信', current_timestamp, '6 月水费'),
(17, '沈知远', 300.00, '银行卡', current_timestamp, '6 月停车费');

// [bug-data] fix(db): 修正初始化数据角色编码错误
