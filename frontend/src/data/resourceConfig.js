export const statusOptions = {
  house: [
    { label: '空置', value: 'VACANT' },
    { label: '已入住', value: 'OCCUPIED' },
    { label: '出租', value: 'RENTED' }
  ],
  repair: [
    { label: '待受理', value: 'PENDING' },
    { label: '已派单', value: 'ASSIGNED' },
    { label: '处理中', value: 'PROCESSING' },
    { label: '已完成', value: 'DONE' },
    { label: '已评价', value: 'RATED' }
  ],
  complaint: [
    { label: '待处理', value: 'PENDING' },
    { label: '处理中', value: 'PROCESSING' },
    { label: '已回复', value: 'REPLIED' },
    { label: '已关闭', value: 'CLOSED' }
  ],
  bill: [
    { label: '未缴费', value: 'UNPAID' },
    { label: '已缴费', value: 'PAID' },
    { label: '已取消', value: 'CANCELLED' }
  ],
  enabled: [
    { label: '启用', value: 1 },
    { label: '停用', value: 0 }
  ],
  gender: [
    { label: '男', value: '男' },
    { label: '女', value: '女' }
  ]
}

const text = (prop, label, options = {}) => ({ prop, label, type: 'text', ...options })
const number = (prop, label, options = {}) => ({ prop, label, type: 'number', ...options })
const select = (prop, label, options, extra = {}) => ({ prop, label, type: 'select', options, ...extra })
const date = (prop, label, type = 'date', options = {}) => ({ prop, label, type, ...options })

export const resources = {
  users: {
    title: '用户管理',
    subtitle: '维护系统登录账号、角色与启用状态',
    endpoint: 'users',
    keyword: '账号、姓名、手机号',
    columns: [
      text('username', '账号'),
      text('nickname', '姓名'),
      text('phone', '手机号'),
      text('role_name', '角色'),
      select('enabled', '状态', statusOptions.enabled)
    ],
    form: [
      text('username', '账号', { required: true }),
      text('password', '密码', { placeholder: '新增默认 123456' }),
      text('nickname', '姓名', { required: true }),
      text('phone', '手机号'),
      text('email', '邮箱'),
      select('role_id', '角色', [], { optionsResource: 'roles', labelField: 'role_name', valueField: 'id', required: true }),
      select('enabled', '状态', statusOptions.enabled, { default: 1 })
    ],
    filters: [select('enabled', '状态', statusOptions.enabled)]
  },
  roles: {
    title: '角色管理',
    subtitle: '维护系统角色和权限说明',
    endpoint: 'roles',
    keyword: '角色编码、角色名称',
    columns: [text('role_code', '编码'), text('role_name', '角色名称'), text('description', '说明')],
    form: [text('role_code', '编码', { required: true }), text('role_name', '角色名称', { required: true }), text('description', '说明')]
  },
  communities: {
    title: '小区管理',
    subtitle: '维护物业服务范围内的小区基础信息',
    endpoint: 'communities',
    keyword: '小区、地址、负责人',
    columns: [text('name', '小区名称'), text('address', '地址'), text('manager', '负责人'), text('phone', '电话'), number('building_count', '楼栋数')],
    form: [text('name', '小区名称', { required: true }), text('address', '地址', { required: true }), text('manager', '负责人'), text('phone', '电话'), number('building_count', '楼栋数', { default: 0 })]
  },
  buildings: {
    title: '楼栋管理',
    subtitle: '按小区维护楼栋、楼层与单元信息',
    endpoint: 'buildings',
    keyword: '楼栋名称',
    columns: [text('community_name', '所属小区'), text('name', '楼栋'), number('floors', '楼层'), number('unit_count', '单元数')],
    form: [
      select('community_id', '所属小区', [], { optionsResource: 'communities', labelField: 'name', valueField: 'id', required: true }),
      text('name', '楼栋', { required: true }),
      number('floors', '楼层', { default: 1 }),
      number('unit_count', '单元数', { default: 1 })
    ],
    filters: [select('community_id', '小区', [], { optionsResource: 'communities', labelField: 'name', valueField: 'id' })]
  },
  houses: {
    title: '房屋管理',
    subtitle: '维护房屋面积、状态和楼栋关系',
    endpoint: 'houses',
    keyword: '房号、状态',
    columns: [text('community_name', '小区'), text('building_name', '楼栋'), text('room_no', '房号'), number('area', '面积'), select('status', '状态', statusOptions.house)],
    form: [
      select('building_id', '所属楼栋', [], { optionsResource: 'buildings', labelField: 'name', valueField: 'id', required: true }),
      text('room_no', '房号', { required: true }),
      number('area', '面积', { default: 0 }),
      select('status', '状态', statusOptions.house, { default: 'VACANT' })
    ],
    filters: [select('building_id', '楼栋', [], { optionsResource: 'buildings', labelField: 'name', valueField: 'id' }), select('status', '状态', statusOptions.house)]
  },
  owners: {
    title: '业主管理',
    subtitle: '维护业主身份信息和联系方式',
    endpoint: 'owners',
    keyword: '姓名、手机号、证件号',
    columns: [text('name', '姓名'), text('phone', '手机号'), text('id_card', '身份证号'), select('gender', '性别', statusOptions.gender)],
    form: [text('name', '姓名', { required: true }), text('phone', '手机号', { required: true }), text('id_card', '身份证号'), select('gender', '性别', statusOptions.gender)]
  },
  ownerHouses: {
    title: '业主房屋关联',
    subtitle: '维护业主与房屋的产权或租住关系',
    endpoint: 'owner-houses',
    keyword: '关系类型',
    columns: [text('owner_name', '业主'), text('room_no', '房号'), text('relation_type', '关系')],
    form: [
      select('owner_id', '业主', [], { optionsResource: 'owners', labelField: 'name', valueField: 'id', required: true }),
      select('house_id', '房屋', [], { optionsResource: 'houses', labelField: 'room_no', valueField: 'id', required: true }),
      select('relation_type', '关系', [{ label: '产权人', value: 'OWNER' }, { label: '租户', value: 'TENANT' }], { default: 'OWNER' })
    ]
  },
  repairs: {
    title: '报修管理',
    subtitle: '跟踪业主报修的受理、派单、处理和完成',
    endpoint: 'repairs',
    keyword: '报修人、电话、地址、类型',
    columns: [text('owner_name', '报修人'), text('phone', '电话'), text('house_address', '房屋地址'), text('category', '类型'), select('status', '状态', statusOptions.repair), text('handler', '处理人')],
    form: [
      text('owner_name', '报修人', { required: true }),
      text('phone', '电话', { required: true }),
      text('house_address', '房屋地址', { required: true }),
      text('category', '类型', { required: true }),
      text('content', '报修内容', { type: 'textarea', required: true }),
      select('status', '状态', statusOptions.repair, { default: 'PENDING' }),
      text('handler', '处理人'),
      date('appointment_time', '预约时间', 'datetime')
    ],
    filters: [select('status', '状态', statusOptions.repair), text('category', '类型')]
  },
  complaints: {
    title: '投诉建议',
    subtitle: '记录投诉建议、处理进度和回复内容',
    endpoint: 'complaints',
    keyword: '投诉人、电话、内容',
    columns: [text('owner_name', '投诉人'), text('phone', '电话'), text('content', '内容'), select('status', '状态', statusOptions.complaint), text('reply', '回复')],
    form: [
      text('owner_name', '投诉人', { required: true }),
      text('phone', '电话', { required: true }),
      text('content', '内容', { type: 'textarea', required: true }),
      select('status', '状态', statusOptions.complaint, { default: 'PENDING' }),
      text('reply', '回复', { type: 'textarea' }),
      text('handler', '处理人')
    ],
    filters: [select('status', '状态', statusOptions.complaint)]
  },
  feeItems: {
    title: '费用项目',
    subtitle: '维护物业费、停车费等收费项目',
    endpoint: 'fee-items',
    keyword: '费用名称、计费方式',
    columns: [text('name', '费用名称'), text('charge_type', '计费方式'), number('unit_price', '单价'), text('description', '说明'), select('enabled', '状态', statusOptions.enabled)],
    form: [text('name', '费用名称', { required: true }), text('charge_type', '计费方式', { required: true }), number('unit_price', '单价', { default: 0 }), text('description', '说明'), select('enabled', '状态', statusOptions.enabled, { default: 1 })],
    filters: [select('enabled', '状态', statusOptions.enabled)]
  },
  bills: {
    title: '账单管理',
    subtitle: '生成、查询并登记业主账单缴费状态',
    endpoint: 'bills',
    keyword: '业主、房屋、费用、月份',
    columns: [text('owner_name', '业主'), text('house_address', '房屋地址'), text('fee_item', '费用项目'), number('amount', '金额'), text('bill_month', '月份'), select('status', '状态', statusOptions.bill), date('due_date', '截止日期')],
    form: [
      text('owner_name', '业主', { required: true }),
      text('house_address', '房屋地址', { required: true }),
      text('fee_item', '费用项目', { required: true }),
      number('amount', '金额', { default: 0 }),
      text('bill_month', '月份', { required: true }),
      select('status', '状态', statusOptions.bill, { default: 'UNPAID' }),
      date('due_date', '截止日期')
    ],
    filters: [select('status', '状态', statusOptions.bill), text('bill_month', '月份')]
  },
  payments: {
    title: '缴费记录',
    subtitle: '查询线下或线上登记的缴费流水',
    endpoint: 'payments',
    keyword: '缴费人、支付方式',
    columns: [number('bill_id', '账单ID'), text('payer', '缴费人'), number('amount', '金额'), text('pay_method', '支付方式'), date('pay_time', '支付时间')],
    form: [
      number('bill_id', '账单ID', { required: true }),
      text('payer', '缴费人', { required: true }),
      number('amount', '金额', { default: 0 }),
      text('pay_method', '支付方式', { required: true }),
      date('pay_time', '支付时间', 'datetime'),
      text('remark', '备注')
    ]
  }
}

export function optionLabel(options = [], value) {
  const item = options.find((option) => String(option.value) === String(value))
  return item ? item.label : value
}
