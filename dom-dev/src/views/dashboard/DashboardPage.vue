<template>
  <div class="dashboard">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6" v-for="stat in stats" :key="stat.label">
        <el-card :class="['stat-card', stat.color]">
          <div class="stat-content">
            <div class="stat-info">
              <p class="stat-label">{{ stat.label }}</p>
              <p class="stat-value">{{ stat.value }}</p>
            </div>
            <el-icon :size="40"><component :is="stat.icon" /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="16">
        <el-card>
          <template #header><span>直近の入退寮記録</span></template>
          <el-table :data="recentOccupancy" stripe size="small">
            <el-table-column type="index" label="番号" width="60" align="center" />
            <el-table-column prop="employeeName" label="社員名" width="120" />
            <el-table-column prop="dormitoryName" label="寮" width="130" />
            <el-table-column prop="roomName" label="部屋" width="100" />
            <el-table-column prop="moveInDate" label="入寮日" width="110" />
            <el-table-column prop="moveOutDate" label="退寮日" width="110">
              <template #default="{ row }"><span v-if="row.moveOutDate">{{ row.moveOutDate }}</span><el-tag v-else type="success" size="small">入居中</el-tag></template>
            </el-table-column>
            <el-table-column prop="createdAt" label="登録日" width="160" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header><span>空室統計</span></template>
          <div ref="chartRef" style="width:100%;height:280px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { getVacancyStats } from '@/api/vacancy'
import { getOccupancyList } from '@/api/occupancy'
import * as echarts from 'echarts'

const stats = ref([
  { label: '総部屋数', value: 0, icon: 'OfficeBuilding', color: 'blue' },
  { label: '入居中', value: 0, icon: 'UserFilled', color: 'orange' },
  { label: '空き室', value: 0, icon: 'Key', color: 'green' },
  { label: '入居率', value: '0%', icon: 'Odometer', color: 'purple' }
])
const recentOccupancy = ref([])
const chartRef = ref(null)
let chart = null

const loadStats = async () => {
  try {
    const res = await getVacancyStats()
    const d = res.data
    stats.value[0].value = d.totalRooms
    stats.value[1].value = d.occupiedRooms
    stats.value[2].value = d.vacantRooms
    stats.value[3].value = d.occupancyRate
    initChart(d)
  } catch (e) { /* ignore */ }
}

const loadRecent = async () => {
  try {
    const res = await getOccupancyList({ page: 1, size: 10 })
    recentOccupancy.value = res.data?.items || []
  } catch (e) { /* ignore */ }
}

const initChart = (data) => {
  if (!chartRef.value) return
  chart = echarts.init(chartRef.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie', radius: ['50%', '75%'], center: ['50%', '45%'],
      label: { show: false },
      data: [
        { value: data.occupiedRooms || 0, name: '入居中', itemStyle: { color: '#e6a23c' } },
        { value: data.vacantRooms || 0, name: '空き室', itemStyle: { color: '#67c23a' } }
      ]
    }]
  })
}

onMounted(() => { loadStats(); loadRecent() })
onUnmounted(() => { chart?.dispose() })
</script>

<style scoped>
.stats-row { margin-bottom: 0; }
.stat-card { color: #fff; }
.stat-card.blue { background: linear-gradient(135deg, #409eff, #337ecc); }
.stat-card.orange { background: linear-gradient(135deg, #e6a23c, #cf9236); }
.stat-card.green { background: linear-gradient(135deg, #67c23a, #5daf34); }
.stat-card.purple { background: linear-gradient(135deg, #9b59b6, #8e44ad); }
.stat-content { display: flex; justify-content: space-between; align-items: center; }
.stat-label { font-size: 14px; opacity: 0.85; margin-bottom: 8px; }
.stat-value { font-size: 28px; font-weight: bold; }
</style>
