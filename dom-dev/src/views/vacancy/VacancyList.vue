<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header"><span>空き室管理</span></div>
      </template>

      <!-- 統計サマリー -->
      <el-row :gutter="16" style="margin-bottom:16px">
        <el-col :span="6">
          <el-statistic title="全空室数" :value="vacancies?.totalVacancies ?? 0">
            <template #prefix><el-icon :size="20"><House /></el-icon></template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="男性寮 空室" :value="vacancies?.maleVacancies ?? 0">
            <template #prefix><el-icon :size="20" color="#409eff"><Male /></el-icon></template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="女性寮 空室" :value="vacancies?.femaleVacancies ?? 0">
            <template #prefix><el-icon :size="20" color="#f56c6c"><Female /></el-icon></template>
          </el-statistic>
        </el-col>
      </el-row>

      <!-- 検索条件 -->
      <el-row :gutter="16" class="filter-row">
        <el-col :span="8">
          <el-radio-group v-model="filters.gender" @change="loadData">
            <el-radio-button value="ALL">全て</el-radio-button>
            <el-radio-button value="MALE">男性向け</el-radio-button>
            <el-radio-button value="FEMALE">女性向け</el-radio-button>
          </el-radio-group>
        </el-col>
        <el-col :span="4">
          <el-select v-model="filters.area" placeholder="地区" clearable @change="loadData">
            <el-option label="全て" value="ALL" />
            <el-option label="東京" value="TOKYO" /><el-option label="大阪" value="OSAKA" />
          </el-select>
        </el-col>
      </el-row>

      <!-- 空室リスト -->
      <div style="margin-top:16px" v-loading="loading">
        <el-empty v-if="!vacancies?.dormitories?.length" description="空室データがありません" />
        <template v-else>
          <div v-for="(dorm, di) in vacancies.dormitories" :key="dorm.dormitoryId" style="margin-bottom:16px">
            <div class="dorm-section-header">
              <span class="dorm-section-title">{{ di + 1 }}. {{ dorm.dormitoryName }}</span>
              <el-tag :type="dorm.dormitoryType === 'MALE' ? 'primary' : 'danger'" size="small">
                {{ dorm.dormitoryType === 'MALE' ? '男性寮' : '女性寮' }}
              </el-tag>
              <span style="margin-left:12px;color:#67c23a;font-weight:bold">
                空室 {{ dorm.vacantRooms }} / {{ dorm.totalRooms }} 部屋
              </span>
            </div>
            <el-table :data="dorm.rooms" stripe size="small" style="margin-top:8px">
              <el-table-column type="index" label="番号" width="60" align="center" />
              <el-table-column prop="roomName" label="部屋名" min-width="130" />
              <el-table-column prop="areaSqm" label="面積(㎡)" width="90" align="center" />
              <el-table-column label="状態" width="100" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.status === 'VACANT' ? 'success' : 'warning'" size="small">
                    {{ row.status === 'VACANT' ? '空室' : '入居中' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="currentOccupant" label="入居者" min-width="100">
                <template #default="{ row }">{{ row.currentOccupant || '-' }}</template>
              </el-table-column>
              <el-table-column prop="moveInDate" label="入寮日" width="110">
                <template #default="{ row }">{{ row.moveInDate || '-' }}</template>
              </el-table-column>
              <el-table-column label="操作" width="80" align="center">
                <template #default="{ row }">
                  <el-button
                    v-if="row.status === 'VACANT'"
                    link type="success" size="small"
                    @click="onVacantClick(row, dorm)">
                    入居
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </template>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getVacancies } from '@/api/vacancy'
import { House, Male, Female } from '@element-plus/icons-vue'

const router = useRouter()
const loading = ref(false)
const vacancies = ref(null)
const filters = reactive({ gender: 'ALL', area: 'ALL' })

const loadData = async () => {
  loading.value = true
  try {
    const params = {}
    for (const [k, v] of Object.entries(filters)) {
      if (v && v !== 'ALL') params[k] = v
    }
    const res = await getVacancies(params)
    vacancies.value = res.data
  } finally { loading.value = false }
}

const onVacantClick = (room, dorm) => {
  router.push({ path: '/occupancy', query: { roomId: room.roomId, dormitoryId: dorm.dormitoryId } })
}

onMounted(loadData)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.filter-row { padding: 0; align-items: center; }
.dorm-section-header {
  display: flex; align-items: center; gap: 8px;
  padding: 8px 0; border-bottom: 1px solid #eee;
}
.dorm-section-title { font-weight: bold; font-size: 16px; }
</style>
