drop table if exists biz_payment;
drop table if exists biz_bill;
drop table if exists biz_fee_item;
drop table if exists biz_complaint;
drop table if exists biz_repair;
drop table if exists biz_owner_house;
drop table if exists biz_owner;
drop table if exists biz_house;
drop table if exists biz_building;
drop table if exists biz_community;
drop table if exists sys_user;
drop table if exists sys_role_permission;
drop table if exists sys_permission;
drop table if exists sys_role;

create table sys_role (
  id bigint primary key auto_increment comment '主键ID',
  role_code varchar(50) not null unique comment '角色编码',
  role_name varchar(100) not null comment '角色名称',
  description varchar(255) comment '角色说明',
  create_time datetime not null default current_timestamp comment '创建时间',
  update_time datetime not null default current_timestamp comment '更新时间',
  is_deleted tinyint not null default 0 comment '删除标记'
);

create table sys_permission (
  id bigint primary key auto_increment comment '主键ID',
  permission_code varchar(100) not null unique comment '权限编码',
  permission_name varchar(100) not null comment '权限名称',
  permission_type varchar(20) not null comment '权限类型',
  path varchar(255) comment '路径',
  create_time datetime not null default current_timestamp comment '创建时间',
  update_time datetime not null default current_timestamp comment '更新时间',
  is_deleted tinyint not null default 0 comment '删除标记'
);

create table sys_role_permission (
  id bigint primary key auto_increment comment '主键ID',
  role_id bigint not null comment '角色ID',
  permission_id bigint not null comment '权限ID',
  create_time datetime not null default current_timestamp comment '创建时间',
  update_time datetime not null default current_timestamp comment '更新时间',
  is_deleted tinyint not null default 0 comment '删除标记'
);

create table sys_user (
  id bigint primary key auto_increment comment '主键ID',
  username varchar(50) not null unique comment '账号',
  password varchar(100) not null comment '密码，实训演示环境使用明文',
  nickname varchar(100) not null comment '姓名',
  phone varchar(30) comment '手机号',
  email varchar(120) comment '邮箱',
  role_id bigint comment '角色ID',
  enabled tinyint not null default 1 comment '启用状态',
  create_time datetime not null default current_timestamp comment '创建时间',
  update_time datetime not null default current_timestamp comment '更新时间',
  is_deleted tinyint not null default 0 comment '删除标记'
);

create table biz_community (
  id bigint primary key auto_increment comment '主键ID',
  name varchar(120) not null comment '小区名称',
  address varchar(255) not null comment '地址',
  manager varchar(60) comment '物业负责人',
  phone varchar(30) comment '联系电话',
  building_count int not null default 0 comment '楼栋数量',
  create_time datetime not null default current_timestamp comment '创建时间',
  update_time datetime not null default current_timestamp comment '更新时间',
  is_deleted tinyint not null default 0 comment '删除标记'
);

create table biz_building (
  id bigint primary key auto_increment comment '主键ID',
  community_id bigint not null comment '小区ID',
  name varchar(80) not null comment '楼栋名称',
  floors int not null default 1 comment '楼层数',
  unit_count int not null default 1 comment '单元数',
  create_time datetime not null default current_timestamp comment '创建时间',
  update_time datetime not null default current_timestamp comment '更新时间',
  is_deleted tinyint not null default 0 comment '删除标记'
);

create table biz_house (
  id bigint primary key auto_increment comment '主键ID',
  building_id bigint not null comment '楼栋ID',
  room_no varchar(50) not null comment '房号',
  area decimal(10,2) not null default 0 comment '面积',
  status varchar(30) not null default 'VACANT' comment '状态：VACANT/OCCUPIED/RENTED',
  create_time datetime not null default current_timestamp comment '创建时间',
  update_time datetime not null default current_timestamp comment '更新时间',
  is_deleted tinyint not null default 0 comment '删除标记'
);

create table biz_owner (
  id bigint primary key auto_increment comment '主键ID',
  name varchar(80) not null comment '业主姓名',
  phone varchar(30) not null comment '手机号',
  id_card varchar(30) comment '身份证号',
  gender varchar(10) comment '性别',
  create_time datetime not null default current_timestamp comment '创建时间',
  update_time datetime not null default current_timestamp comment '更新时间',
  is_deleted tinyint not null default 0 comment '删除标记'
);

create table biz_owner_house (
  id bigint primary key auto_increment comment '主键ID',
  owner_id bigint not null comment '业主ID',
  house_id bigint not null comment '房屋ID',
  relation_type varchar(30) not null default 'OWNER' comment '关系类型',
  create_time datetime not null default current_timestamp comment '创建时间',
  update_time datetime not null default current_timestamp comment '更新时间',
  is_deleted tinyint not null default 0 comment '删除标记'
);

create table biz_repair (
  id bigint primary key auto_increment comment '主键ID',
  owner_name varchar(80) not null comment '报修人',
  phone varchar(30) not null comment '联系电话',
  house_address varchar(180) not null comment '房屋地址',
  category varchar(50) not null comment '报修类型',
  content varchar(500) not null comment '报修内容',
  status varchar(30) not null default 'PENDING' comment '状态',
  handler varchar(80) comment '处理人',
  appointment_time datetime comment '预约时间',
  finish_time datetime comment '完成时间',
  evaluate_score int comment '评价分数',
  evaluate_content varchar(255) comment '评价内容',
  create_time datetime not null default current_timestamp comment '创建时间',
  update_time datetime not null default current_timestamp comment '更新时间',
  is_deleted tinyint not null default 0 comment '删除标记'
);

create table biz_complaint (
  id bigint primary key auto_increment comment '主键ID',
  owner_name varchar(80) not null comment '投诉人',
  phone varchar(30) not null comment '联系电话',
  content varchar(500) not null comment '投诉内容',
  status varchar(30) not null default 'PENDING' comment '状态',
  reply varchar(500) comment '回复内容',
  handler varchar(80) comment '处理人',
  create_time datetime not null default current_timestamp comment '创建时间',
  update_time datetime not null default current_timestamp comment '更新时间',
  is_deleted tinyint not null default 0 comment '删除标记'
);

create table biz_fee_item (
  id bigint primary key auto_increment comment '主键ID',
  name varchar(80) not null comment '费用名称',
  charge_type varchar(50) not null comment '计费方式',
  unit_price decimal(10,2) not null default 0 comment '单价',
  description varchar(255) comment '说明',
  enabled tinyint not null default 1 comment '启用状态',
  create_time datetime not null default current_timestamp comment '创建时间',
  update_time datetime not null default current_timestamp comment '更新时间',
  is_deleted tinyint not null default 0 comment '删除标记'
);

create table biz_bill (
  id bigint primary key auto_increment comment '主键ID',
  owner_name varchar(80) not null comment '业主姓名',
  house_address varchar(180) not null comment '房屋地址',
  fee_item varchar(80) not null comment '费用项目',
  amount decimal(10,2) not null comment '应缴金额',
  bill_month varchar(20) not null comment '账单月份',
  status varchar(30) not null default 'UNPAID' comment '状态',
  due_date date comment '截止日期',
  paid_time datetime comment '缴费时间',
  create_time datetime not null default current_timestamp comment '创建时间',
  update_time datetime not null default current_timestamp comment '更新时间',
  is_deleted tinyint not null default 0 comment '删除标记'
);

create table biz_payment (
  id bigint primary key auto_increment comment '主键ID',
  bill_id bigint not null comment '账单ID',
  payer varchar(80) not null comment '缴费人',
  amount decimal(10,2) not null comment '缴费金额',
  pay_method varchar(50) not null comment '支付方式',
  pay_time datetime not null comment '支付时间',
  remark varchar(255) comment '备注',
  create_time datetime not null default current_timestamp comment '创建时间',
  update_time datetime not null default current_timestamp comment '更新时间',
  is_deleted tinyint not null default 0 comment '删除标记'
);

create index idx_user_role on sys_user(role_id);
create index idx_building_community on biz_building(community_id);
create index idx_house_building_status on biz_house(building_id, status);
create index idx_owner_phone on biz_owner(phone);
create index idx_repair_status on biz_repair(status);
create index idx_complaint_status on biz_complaint(status);
create index idx_bill_status_month on biz_bill(status, bill_month);
create index idx_payment_bill on biz_payment(bill_id);

// [refactor-schema] refactor(db): 补充字段注释与索引优化
