<template>
    <div style="padding: 20px">
        <!-- 统计卡片 -->
        <el-row :gutter="20">
            <el-col :span="6">
                <el-card shadow="hover" class="stat-card user-stat">
                    <template #header>
                        <div class="card-header">
                            <span>用户总数</span>
                            <el-icon><User /></el-icon>
                        </div>
                    </template>
                    <div class="stat-value">{{ data.stats.totalUsers || 0 }}</div>
                    <div class="stat-label">注册客户数量</div>
                </el-card>
            </el-col>
            <el-col :span="6">
                <el-card shadow="hover" class="stat-card equipment-stat">
                    <template #header>
                        <div class="card-header">
                            <span>设备总数</span>
                            <el-icon><Cpu /></el-icon>
                        </div>
                    </template>
                    <div class="stat-value">{{ data.stats.totalEquipments || 0 }}</div>
                    <div class="stat-label">库存设备总量</div>
                </el-card>
            </el-col>
            <el-col :span="6">
                <el-card shadow="hover" class="stat-card worker-stat">
                    <template #header>
                        <div class="card-header">
                            <span>员工总数</span>
                            <el-icon><Avatar /></el-icon>
                        </div>
                    </template>
                    <div class="stat-value">{{ data.stats.totalWorkers || 0 }}</div>
                    <div class="stat-label">系统工作人员</div>
                </el-card>
            </el-col>
            <el-col :span="6">
                <el-card shadow="hover" class="stat-card contract-stat">
                    <template #header>
                        <div class="card-header">
                            <span>合同总数</span>
                            <el-icon><DocumentChecked /></el-icon>
                        </div>
                    </template>
                    <div class="stat-value">{{ data.stats.totalContracts || 0 }}</div>
                    <div class="stat-label">已生成合同总额</div>
                </el-card>
            </el-col>
        </el-row>

        <!-- 图表区域 -->
        <el-row :gutter="20" style="margin-top: 20px">
            <el-col :span="12">
                <el-card shadow="hover">
                    <template #header>
                        <div class="card-header">
                            <span>客户类型分布 (Pie Chart)</span>
                        </div>
                    </template>
                    <div id="userTypeChart" style="height: 350px"></div>
                </el-card>
            </el-col>
            <el-col :span="12">
                <el-card shadow="hover">
                    <template #header>
                        <div class="card-header">
                            <span>设备类别占比 (Doughnut Chart)</span>
                        </div>
                    </template>
                    <div id="equipmentTypeChart" style="height: 350px"></div>
                </el-card>
            </el-col>
        </el-row>

        <el-row :gutter="20" style="margin-top: 20px">
            <el-col :span="12">
                <el-card shadow="hover">
                    <template #header>
                        <div class="card-header">
                            <span>员工部门分布 (Bar Chart)</span>
                        </div>
                    </template>
                    <div id="workerDeptChart" style="height: 350px"></div>
                </el-card>
            </el-col>
            <el-col :span="12">
                <el-card shadow="hover">
                    <template #header>
                        <div class="card-header">
                            <span>合同状态统计 (Radar Chart)</span>
                        </div>
                    </template>
                    <div id="contractStatusChart" style="height: 350px"></div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>

<script setup>
import { reactive, onMounted, nextTick } from "vue";
import { User, Cpu, Avatar, DocumentChecked } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import * as echarts from 'echarts';

const data = reactive({
    stats: {
        totalUsers: 0,
        totalEquipments: 0,
        totalWorkers: 0,
        totalContracts: 0,
        userTypeCount: {},
        equipmentTypeCount: {},
        workerDeptCount: {},
        contractStatusCount: {}
    }
})

const loadStats = () => {
    request.get('/admin/getStatistics').then(res => {
        if (res.code === '200') {
            data.stats = res.data
            nextTick(() => {
                initCharts()
            })
        }
    })
}

const initCharts = () => {
    // 1. 用户类型分布 (饼图)
    const userTypeChart = echarts.init(document.getElementById('userTypeChart'));
    userTypeChart.setOption({
        tooltip: { trigger: 'item' },
        series: [{
            name: '客户类型',
            type: 'pie',
            radius: '55%',
            data: Object.keys(data.stats.userTypeCount).map(key => ({
                name: key,
                value: data.stats.userTypeCount[key]
            })),
            emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' } }
        }]
    });

    // 2. 设备类别占比 (环形图)
    const equipmentTypeChart = echarts.init(document.getElementById('equipmentTypeChart'));
    equipmentTypeChart.setOption({
        tooltip: { trigger: 'item' },
        legend: { top: '5%', left: 'center' },
        series: [{
            name: '设备类型',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
            label: { show: false, position: 'center' },
            data: Object.keys(data.stats.equipmentTypeCount).map(key => ({
                name: key,
                value: data.stats.equipmentTypeCount[key]
            }))
        }]
    });

    // 3. 员工部门分布 (柱状图)
    const workerDeptChart = echarts.init(document.getElementById('workerDeptChart'));
    workerDeptChart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        xAxis: { type: 'category', data: Object.keys(data.stats.workerDeptCount) },
        yAxis: { type: 'value' },
        series: [{
            data: Object.values(data.stats.workerDeptCount),
            type: 'bar',
            itemStyle: { color: '#409EFF' }
        }]
    });

    // 4. 合同状态统计 (雷达图)
    const contractStatusChart = echarts.init(document.getElementById('contractStatusChart'));
    const statusKeys = Object.keys(data.stats.contractStatusCount);
    const statusValues = Object.values(data.stats.contractStatusCount);
    const maxVal = Math.max(...statusValues, 1) * 1.2;

    contractStatusChart.setOption({
        tooltip: {},
        radar: {
            indicator: statusKeys.map(key => ({ name: key, max: maxVal }))
        },
        series: [{
            name: '合同状态',
            type: 'radar',
            data: [{ value: statusValues, name: '状态分布' }],
            areaStyle: { color: 'rgba(103, 194, 58, 0.3)' },
            itemStyle: { color: '#67C23A' }
        }]
    });

    window.addEventListener('resize', () => {
        userTypeChart.resize();
        equipmentTypeChart.resize();
        workerDeptChart.resize();
        contractStatusChart.resize();
    });
}

onMounted(() => {
    loadStats()
})
</script>

<style scoped>
.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: bold;
}
.stat-card {
    text-align: center;
    border: none;
    color: white;
}
.user-stat { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.equipment-stat { background: linear-gradient(135deg, #6a11cb 0%, #2575fc 100%); }
.worker-stat { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.contract-stat { background: linear-gradient(135deg, #5ee7df 0%, #b490ca 100%); }

.stat-value {
    font-size: 32px;
    font-weight: bold;
    margin: 10px 0;
}
.stat-label {
    font-size: 14px;
    opacity: 0.8;
}
:deep(.el-card__header) {
    border-bottom: 1px solid rgba(255,255,255,0.1);
    color: white;
}
</style>