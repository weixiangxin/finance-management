<template>
    <div style="padding: 20px">
        <!-- 核心统计看板 -->
        <el-row :gutter="20">
            <el-col :span="8">
                <el-card shadow="hover" class="stat-card risk-normal">
                    <template #header>
                        <div class="card-header">
                            <span>正常用户数</span>
                            <el-icon><CircleCheck /></el-icon>
                        </div>
                    </template>
                    <div class="stat-value">{{ data.stats.normalUsers || 0 }}</div>
                    <div class="stat-label">信用评分达标 (Score >= 60)</div>
                </el-card>
            </el-col>
            <el-col :span="8">
                <el-card shadow="hover" class="stat-card risk-restricted">
                    <template #header>
                        <div class="card-header">
                            <span>受限用户数</span>
                            <el-icon><Warning /></el-icon>
                        </div>
                    </template>
                    <div class="stat-value">{{ data.stats.restrictedUsers || 0 }}</div>
                    <div class="stat-label">信用评分较低 (Score < 60)</div>
                </el-card>
            </el-col>
            <el-col :span="8">
                <el-card shadow="hover" class="stat-card risk-serious">
                    <template #header>
                        <div class="card-header">
                            <span>严重违约数</span>
                            <el-icon><CircleCloseFilled /></el-icon>
                        </div>
                    </template>
                    <div class="stat-value">{{ data.stats.seriousDefaults || 0 }}</div>
                    <div class="stat-label">逾期超过 5 天的严重违约合同</div>
                </el-card>
            </el-col>
        </el-row>

        <!-- 图表区域 -->
        <el-row :gutter="20" style="margin-top: 20px">
            <el-col :span="12">
                <el-card shadow="hover">
                    <template #header>
                        <div class="card-header">
                            <span>不同类型用户平均分 (Score vs Defaults)</span>
                        </div>
                    </template>
                    <div id="typeScoreChart" style="height: 400px"></div>
                </el-card>
            </el-col>
            <el-col :span="12">
                <el-card shadow="hover">
                    <template #header>
                        <div class="card-header">
                            <span>不同资金规模平均分分布</span>
                        </div>
                    </template>
                    <div id="moneyScoreChart" style="height: 400px"></div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>

<script setup>
import { reactive, onMounted, nextTick } from "vue";
import { CircleCheck, Warning, CircleCloseFilled } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import * as echarts from 'echarts';

const data = reactive({
    stats: {
        normalUsers: 0,
        restrictedUsers: 0,
        seriousDefaults: 0,
        scoreByType: {},
        defaultsScoreByType: {},
        scoreByMoneyRange: {}
    }
})

const loadStats = () => {
    request.get('/worker/getRDStatistics').then(res => {
        if (res.code === '200') {
            data.stats = res.data
            nextTick(() => {
                initCharts()
            })
        }
    })
}

const initCharts = () => {
    // 1. 用户类型平均分对比 (Score & Defaults Score)
    const typeScoreChart = echarts.init(document.getElementById('typeScoreChart'));
    const types = Object.keys(data.stats.scoreByType);
    const scoreData = types.map(t => data.stats.scoreByType[t].toFixed(2));
    const defaultsData = types.map(t => data.stats.defaultsScoreByType[t].toFixed(2));

    typeScoreChart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        legend: { data: ['平均信用分', '平均违约分'] },
        xAxis: { type: 'category', data: types },
        yAxis: { type: 'value', max: 100 },
        series: [
            {
                name: '平均信用分',
                type: 'bar',
                data: scoreData,
                itemStyle: { color: '#409EFF' },
                label: { show: true, position: 'top' }
            },
            {
                name: '平均违约分',
                type: 'bar',
                data: defaultsData,
                itemStyle: { color: '#F56C6C' },
                label: { show: true, position: 'top' }
            }
        ]
    });

    // 2. 资金规模 vs 信用分分布 (饼图/漏斗图，这里用环形图展示平均分比重)
    const moneyScoreChart = echarts.init(document.getElementById('moneyScoreChart'));
    const moneyRanges = Object.keys(data.stats.scoreByMoneyRange);
    const moneyScoreData = moneyRanges.map(r => ({
        name: r,
        value: data.stats.scoreByMoneyRange[r].toFixed(2)
    }));

    moneyScoreChart.setOption({
        tooltip: { trigger: 'item', formatter: '{b}: {c} (平均分)' },
        legend: { bottom: '5%', left: 'center' },
        series: [{
            name: '资金规模平均分',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
            label: { show: true, formatter: '{b}\n{c}分' },
            data: moneyScoreData
        }]
    });

    window.addEventListener('resize', () => {
        typeScoreChart.resize();
        moneyScoreChart.resize();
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
    height: 160px;
    display: flex;
    flex-direction: column;
    justify-content: center;
}
.risk-normal { background: linear-gradient(135deg, #13ce66 0%, #009688 100%); }
.risk-restricted { background: linear-gradient(135deg, #f56c6c 0%, #d32f2f 100%); }
.risk-serious { background: linear-gradient(135deg, #909399 0%, #303133 100%); }

.stat-value {
    font-size: 42px;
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