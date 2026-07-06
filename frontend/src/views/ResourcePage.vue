<template>
  <section class="page-stack">
    <div class="page-heading">
      <div>
        <h2>{{ config.title }}</h2>
        <p>{{ config.subtitle }}</p>
      </div>
      <el-button type="primary" @click="openCreate">新增</el-button>
    </div>

    <section class="panel">
      <div class="toolbar">
        <el-input
          v-model="query.keyword"
          class="search-input"
          clearable
          :placeholder="`搜索${config.keyword || config.title}`"
          @keyup.enter="load"
          @clear="load"
        />
        <template v-for="filter in config.filters || []" :key="filter.prop">
          <el-select
            v-if="filter.type === 'select'"
            v-model="query[filter.prop]"
            clearable
            :placeholder="filter.label"
            class="filter-select"
            @change="load"
          >
            <el-option
              v-for="option in optionsFor(filter)"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
          <el-input
            v-else
            v-model="query[filter.prop]"
            clearable
            :placeholder="filter.label"
            class="filter-select"
            @keyup.enter="load"
            @clear="load"
          />
        </template>
        <el-button @click="load">查询</el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="records"
        stripe
        class="data-table"
        empty-text="暂无数据，可点击新增录入"
      >
        <el-table-column prop="id" label="ID" width="72" fixed="left" />
        <el-table-column
          v-for="column in config.columns"
          :key="column.prop"
          :prop="column.prop"
          :label="column.label"
          min-width="130"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            <el-tag v-if="column.type === 'select'" effect="plain" :type="tagType(column.prop, row[column.prop])">
              {{ formatValue(column, row[column.prop]) }}
            </el-tag>
            <span v-else>{{ formatValue(column, row[column.prop]) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <div class="row-actions">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button v-if="resourceKey === 'repairs'" link type="success" @click="nextRepair(row)">流转</el-button>
              <el-button v-if="resourceKey === 'complaints'" link type="success" @click="replyComplaint(row)">回复</el-button>
              <el-button v-if="resourceKey === 'bills' && row.status !== 'PAID'" link type="success" @click="payBill(row)">缴费</el-button>
              <el-button link type="danger" @click="remove(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-row">
        <span>共 {{ total }} 条</span>
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          layout="sizes, prev, pager, next"
          :total="total"
          :page-sizes="[10, 20, 50]"
          @change="load"
        />
      </div>
    </section>

    <el-dialog v-model="dialog.visible" :title="dialog.id ? '编辑' : '新增'" width="620px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item v-for="field in config.form" :key="field.prop" :label="field.label" :prop="field.prop">
          <el-input
            v-if="field.type === 'text'"
            v-model="form[field.prop]"
            :placeholder="field.placeholder || `请输入${field.label}`"
          />
          <el-input
            v-else-if="field.type === 'textarea'"
            v-model="form[field.prop]"
            type="textarea"
            :rows="4"
            :placeholder="field.placeholder || `请输入${field.label}`"
          />
          <el-input-number
            v-else-if="field.type === 'number'"
            v-model="form[field.prop]"
            :min="0"
            :precision="field.prop.includes('amount') || field.prop.includes('price') || field.prop === 'area' ? 2 : 0"
            controls-position="right"
            class="number-input"
          />
          <el-select v-else-if="field.type === 'select'" v-model="form[field.prop]" clearable :placeholder="`请选择${field.label}`">
            <el-option
              v-for="option in optionsFor(field)"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
          <el-date-picker
            v-else-if="field.type === 'datetime'"
            v-model="form[field.prop]"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择时间"
            class="full-picker"
          />
          <el-date-picker
            v-else
            v-model="form[field.prop]"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择日期"
            class="full-picker"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { computed, nextTick, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api/http'
import { resourceApi } from '../api/resources'
import { optionLabel, resources } from '../data/resourceConfig'

const route = useRoute()
const resourceKey = computed(() => route.meta.resourceKey)
const config = computed(() => resources[resourceKey.value])
const records = ref([])
const total = ref(0)
const loading = ref(false)
const saving = ref(false)
const formRef = ref()
const optionCache = reactive({})
const query = reactive({ page: 1, size: 10, keyword: '' })
const dialog = reactive({ visible: false, id: null })
const form = reactive({})

const rules = computed(() => {
  const result = {}
  for (const field of config.value.form) {
    if (field.required) {
      result[field.prop] = [{ required: true, message: `请填写${field.label}`, trigger: 'blur' }]
    }
  }
  return result
})

watch(resourceKey, async () => {
  resetQuery()
  await loadOptions()
  await load()
}, { immediate: true })

function resetQuery() {
  for (const key of Object.keys(query)) {
    delete query[key]
  }
  Object.assign(query, { page: 1, size: 10, keyword: '' })
}

async function loadOptions() {
  const fields = [...(config.value.form || []), ...(config.value.filters || [])]
  for (const field of fields) {
    if (field.optionsResource && !optionCache[field.optionsResource]) {
      const data = await resourceApi.list(field.optionsResource, { page: 1, size: 100 })
      optionCache[field.optionsResource] = data.records || []
    }
  }
}

function optionsFor(field) {
  if (field.optionsResource) {
    return (optionCache[field.optionsResource] || []).map((item) => ({
      label: item[field.labelField || 'name'],
      value: item[field.valueField || 'id']
    }))
  }
  return field.options || []
}

async function load() {
  loading.value = true
  try {
    const data = await resourceApi.list(config.value.endpoint, cleanQuery(query))
    records.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function cleanQuery(source) {
  return Object.fromEntries(Object.entries(source).filter(([, value]) => value !== '' && value !== null && value !== undefined))
}

function buildDefaults() {
  const value = {}
  for (const field of config.value.form) {
    value[field.prop] = field.default ?? ''
  }
  return value
}

function openCreate() {
  Object.assign(form, buildDefaults())
  dialog.id = null
  dialog.visible = true
  nextTick(() => formRef.value?.clearValidate())
}

function openEdit(row) {
  Object.assign(form, buildDefaults(), row)
  dialog.id = row.id
  dialog.visible = true
  nextTick(() => formRef.value?.clearValidate())
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = cleanQuery(form)
    if (dialog.id) {
      await resourceApi.update(config.value.endpoint, dialog.id, payload)
    } else {
      await resourceApi.create(config.value.endpoint, payload)
    }
    ElMessage.success('保存成功')
    dialog.visible = false
    await load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除 ID ${row.id} 的数据吗？`, '删除确认', { type: 'warning' })
  await resourceApi.remove(config.value.endpoint, row.id)
  ElMessage.success('删除成功')
  await load()
}

function formatValue(column, value) {
  if (value === null || value === undefined || value === '') {
    return '未填写'
  }
  if (column.type === 'select') {
    return optionLabel(optionsFor(column), value)
  }
  return value
}

function tagType(prop, value) {
  if (['enabled'].includes(prop)) return Number(value) === 1 ? 'success' : 'info'
  if (String(value).includes('PAID') || String(value).includes('DONE') || String(value).includes('REPLIED')) return 'success'
  if (String(value).includes('PENDING') || String(value).includes('UNPAID')) return 'warning'
  return 'info'
}

async function nextRepair(row) {
  const flow = ['PENDING', 'ASSIGNED', 'PROCESSING', 'DONE', 'RATED']
  const current = flow.indexOf(row.status)
  const next = flow[Math.min(current + 1, flow.length - 1)]
  await http.put(`/repairs/${row.id}/status`, { status: next, handler: row.handler || '物业客服' })
  ElMessage.success('报修状态已流转')
  await load()
}

async function replyComplaint(row) {
  const { value } = await ElMessageBox.prompt('请输入处理回复', '投诉回复', {
    inputType: 'textarea',
    inputValue: row.reply || ''
  })
  await http.put(`/complaints/${row.id}/reply`, { reply: value, handler: '物业客服' })
  ElMessage.success('投诉已回复')
  await load()
}

async function payBill(row) {
  const { value } = await ElMessageBox.prompt('请输入实收金额', '缴费登记', {
    inputValue: String(row.amount || '')
  })
  await http.put(`/bills/${row.id}/pay`, { amount: value, payer: row.owner_name, payMethod: '线下登记' })
  ElMessage.success('缴费成功')
  await load()
}
</script>
