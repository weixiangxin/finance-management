<template>
    <div style="padding: 20px">
        <!-- 核心统计看板 -->
        <el-row :gutter="20">
            <el-col :span="6">
                <el-card shadow="hover" class="stat-card revenue-stat">
                    <template #header>
                        <div class="card-header">
                            <span>总营收预估</span>
                            <el-icon><Money /></el-icon>
                        </div>
                    </template>
                    <div class="stat-value">￥{{ (data.stats.totalRevenue || 0).toLocaleString() }}</div>
                    <div class="stat-label">所有合同租金总和</div>
                </el-card>
            </el-col>
            <el-col :span="6">
                <el-card shadow="hover" class="stat-card default-stat">
                    <template #header>
                        <div class="card-header">
                            <span>违约合同数</span>
                            <el-icon><Warning /></el-icon>
                        </div>
                    </template>
                    <div class="stat-value">{{ data.stats.defaultCount || 0 }}</div>
                    <div class="stat-label">违约率: {{ ((data.stats.defaultRate || 0) * 100).toFixed(2) }}%</div>
                </el-card>
            </el-col>
            <el-col :span="6">
                <el-card shadow="hover" class="stat-card settle-stat">
                    <template #header>
                        <div class="card-header">
                            <span>已结清合同</span>
                            <el-icon><CircleCheck /></el-icon>
                        </div>
                    </template>
                    <div class="stat-value">{{ data.stats.settledCount || 0 }}</div>
                    <div class="stat-label">结清率: {{ ((data.stats.settledRate || 0) * 100).toFixed(2) }}%</div>
                </el-card>
            </el-col>
            <el-col :span="6">
                <el-card shadow="hover" class="stat-card total-stat">
                    <template #header>
                        <div class="card-header">
                            <span>合同总数</span>
                            <el-icon><Files /></el-icon>
                        </div>
                    </template>
                    <div class="stat-value">{{ Object.values(data.stats.statusCount || {}).reduce((a, b) => a + b, 0) }}</div>
                    <div class="stat-label">系统中所有合同总量</div>
                </el-card>
            </el-col>
        </el-row>

        <!-- 图表区域 -->
        <el-row :gutter="20" style="margin-top: 20px">
            <el-col :span="12">
                <el-card shadow="hover">
                    <template #header>
                        <div class="card-header">
                            <span>合同状态分布 (Status Pie)</span>
                        </div>
                    </template>
                    <div id="statusChart" style="height: 400px"></div>
                </el-card>
            </el-col>
            <el-col :span="12">
                <el-card shadow="hover">
                    <template #header>
                        <div class="card-header">
                            <span>财务健康度分析 (Liquid Gauge)</span>
                        </div>
                    </template>
                    <div id="healthChart" style="height: 400px"></div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>

<script setup>
import { reactive, onMounted, nextTick } from "vue";
import { Money, Warning, CircleCheck, Files } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import * as echarts from 'echarts';

const data = reactive({
    stats: {
        statusCount: {},
        defaultCount: 0,
        defaultRate: 0,
        settledCount: 0,
        settledRate: 0,
        totalRevenue: 0
    }
})

const loadStats = () => {
    request.get('/worker/getFDStatistics').then(res => {
        if (res.code === '200') {
            data.stats = res.data
            nextTick(() => {
                initCharts()
            })
        }
    })
}

const initCharts = () => {
    // 1. 合同状态饼图
    const statusChart = echarts.init(document.getElementById('statusChart'));
    statusChart.setOption({
        tooltip: { trigger: 'item' },
        legend: { orient: 'vertical', left: 'left' },
        series: [{
            name: '合同状态',
            type: 'pie',
            radius: '50%',
            data: Object.keys(data.stats.statusCount).map(key => ({
                name: key,
                value: data.stats.statusCount[key]
            })),
            emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' } }
        }]
    });

    // 2. 财务健康度仪表盘 (展示结清率和违约率的对比)
    const healthChart = echarts.init(document.getElementById('healthChart'));
    healthChart.setOption({
        tooltip: { formatter: '{a} <br/>{b} : {c}%' },
        series: [
            {
                name: '结清率',
                type: 'gauge',
                center: ['25%', '55%'],
                radius: '60%',
                progress: { show: true },
                detail: { valueAnimation: true, formatter: '{value}%', fontSize: 18 },
                data: [{ value: (data.stats.settledRate * 100).toFixed(1), name: '结清率' }],
                axisLabel: { distance: 10, color: '#999', fontSize: 10 }
            },
            {
                name: '违约率',
                type: 'gauge',
                center: ['75%', '55%'],
                radius: '60%',
                progress: { show: true, itemStyle: { color: '#F56C6C' } },
                detail: { valueAnimation: true, formatter: '{value}%', fontSize: 18 },
                data: [{ value: (data.stats.defaultRate * 100).toFixed(1), name: '违约率' }],
                axisLabel: { distance: 10, color: '#999', fontSize: 10 }
            }
        ]
    });

    window.addEventListener('resize', () => {
        statusChart.resize();
        healthChart.resize();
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
    color: white;
    border: none;
}
.revenue-stat { background: linear-gradient(135deg, #FF9D6C 0%, #FF4D4D 100%); }
.default-stat { background: linear-gradient(135deg, #FAD961 0%, #F76B1C 100%); }
.settle-stat { background: linear-gradient(135deg, #32E593 0%, #17AD37 100%); }
.total-stat { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

.stat-value {
    font-size: 24px;
    font-weight: bold;
    margin: 10px 0;
}
.stat-label {
    font-size: 14px;
    opacity: 0.9;
}
:deep(.el-card__header) {
    border-bottom: 1px solid rgba(255,255,255,0.2);
    color: white;
}
</style>