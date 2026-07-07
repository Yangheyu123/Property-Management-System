<template>
  <section class="page-stack">
    <div class="page-heading">
      <div>
        <h2>数据看板</h2>
        <p>实时查看物业运营关键指标和近期服务记录。</p>
      </div>
      <el-button type="primary" @click="load">刷新数据</el-button>
    </div>

    <div class="metric-grid">
      <article v-for="card in cards" :key="card.label" class="metric-card">
        <span>{{ card.label }}</span>
        <strong>{{ card.value }}</strong>
        <small>{{ card.unit }}</small>
      </article>
    </div>

    <div class="dashboard-grid">
      <section class="panel">
        <div class="panel-title">
          <h3>报修状态</h3>
          <span>按状态分布</span>
        </div>
        <div ref="repairChartRef" class="chart"></div>
      </section>
      <section class="panel">
        <div class="panel-title">
          <h3>缴费概览</h3>
          <span>账单完成情况</span>
        </div>
        <div ref="billChartRef" class="chart"></div>
      </section>
    </div>

    <section class="panel">
      <div class="panel-title">
        <h3>近期报修</h3>
        <span>最新 6 条服务单</span>
      </div>
      <el-table :data="latestRepairs" stripe empty-text="暂无报修记录">
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column prop="owner_name" label="报修人" width="120" />
        <el-table-column prop="category" label="类型" width="120" />
        <el-table-column prop="status" label="状态" width="130">
          <template #default="{ row }">
            <el-tag effect="plain">{{ repairStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="create_time" label="创建时间" />
      </el-table>
    </section>
  </section>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import http from '../api/http'
import { statusOptions } from '../data/resourceConfig'

const cards = ref([])
const latestRepairs = ref([])
const repairChartRef = ref()
const billChartRef = ref()
let repairChart
let billChart

function repairStatusLabel(value) {
  return statusOptions.repair.find((item) => item.value === value)?.label || value
}

async function load() {
  const data = await http.get('/dashboard')
  cards.value = data.cards || []
  latestRepairs.value = data.latestRepairs || []
  await nextTick()
  renderCharts(data)
}

function renderCharts(data) {
  repairChart = repairChart || echarts.init(repairChartRef.value)
  billChart = billChart || echarts.init(billChartRef.value)
  repairChart.setOption({
    tooltip: { trigger: 'item' },
    color: ['#0f766e', '#2563eb', '#f59e0b', '#64748b', '#14b8a6'],
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      data: (data.repairStatus || []).map((item) => ({
        name: repairStatusLabel(item.name || item.status),
        value: item.value ?? item.total
      })),
      label: { color: '#334155' }
    }]
  })
  billChart.setOption({
    tooltip: { trigger: 'axis' },
    color: ['#0f766e'],
    xAxis: { type: 'category', data: (data.billStatus || []).map((item) => item.name), axisTick: { show: false } },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#e2e8f0' } } },
    grid: { left: 36, right: 20, top: 24, bottom: 28 },
    series: [{ type: 'bar', barWidth: 34, data: (data.billStatus || []).map((item) => item.value), itemStyle: { borderRadius: [8, 8, 0, 0] } }]
  })
}

function resize() {
  repairChart?.resize()
  billChart?.resize()
}

onMounted(() => {
  load()
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  repairChart?.dispose()
  billChart?.dispose()
})
</script>

// [perf-dashboard] perf(前端): 优化看板数据加载性能与图表渲染
