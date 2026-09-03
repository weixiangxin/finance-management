<template>
    <div style="padding: 20px">
        <!-- 核心统计看板 -->
        <el-row :gutter="20">
            <el-col :span="24">
                <el-card shadow="hover" class="stat-card welcome-card">
                    <div class="welcome-header">
                        <el-avatar :size="60" :src="data.worker?.avatar" />
                        <div style="margin-left: 20px">
                            <div class="welcome-title">欢迎回来，{{ data.worker?.name }}</div>
                            <div class="welcome-subtitle">今天是 {{ new Date().toLocaleDateString() }}，共管理着 {{ data.stats.totalUsers || 0 }} 名用户</div>
                        </div>
                    </div>
                </el-card>
            </el-col>
        </el-row>

        <!-- 图表区域 -->
        <el-row :gutter="20" style="margin-top: 20px">
            <el-col :span="12">
                <el-card shadow="hover">
                    <template #header>
                        <div class="card-header">
                            <span>我的用户类型分布</span>
                        </div>
                    </template>
                    <div id="userTypeChart" style="height: 350px"></div>
                </el-card>
            </el-col>
            <el-col :span="12">
                <el-card shadow="hover">
                    <template #header>
                        <div class="card-header">
                            <span>用户资金规模分布</span>
                        </div>
                    </template>
                    <div id="userMoneyChart" style="height: 350px"></div>
                </el-card>
            </el-col>
        </el-row>

        <el-row :gutter="20" style="margin-top: 20px">
            <el-col :span="24">
                <el-card shadow="hover">
                    <template #header>
                        <div class="card-header">
                            <span>用户合同数量统计 (Top 10)</span>
                        </div>
                    </template>
                    <div id="userContractChart" style="height: 400px"></div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>

<script setup>
import { reactive, onMounted, nextTick } from "vue";
import request from "@/utils/request.js";
import * as echarts from 'echarts';

const currentUser = sessionStorage.getItem("currentUser") || 'null'
const workerData = JSON.parse(sessionStorage.getItem("code_" + currentUser) || '{}')

const data = reactive({
    worker: workerData,
    stats: {
        totalUsers: 0,
        userTypeCount: {},
        userMoneyCount: {},
        userContractStats: []
    }
})

const loadStats = () => {
    request.get('/worker/getBMStatistics/' + workerData.workerId).then(res => {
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
            name: '用户类型',
            type: 'pie',
            radius: '55%',
            data: Object.keys(data.stats.userTypeCount).map(key => ({
                name: key,
                value: data.stats.userTypeCount[key]
            })),
            emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' } }
        }]
    });

    // 2. 资金规模分布 (环形图)
    const userMoneyChart = echarts.init(document.getElementById('userMoneyChart'));
    userMoneyChart.setOption({
        tooltip: { trigger: 'item' },
        legend: { bottom: '5%', left: 'center' },
        series: [{
            name: '资金规模',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
            label: { show: false, position: 'center' },
            data: Object.keys(data.stats.userMoneyCount).map(key => ({
                name: key,
                value: data.stats.userMoneyCount[key]
            }))
        }]
    });

    // 3. 用户合同数量统计 (柱状图)
    const userContractChart = echarts.init(document.getElementById('userContractChart'));
    userContractChart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: { type: 'category', data: data.stats.userContractStats.map(item => item.name) },
        yAxis: { type: 'value', name: '合同数量' },
        series: [{
            data: data.stats.userContractStats.map(item => item.value),
            type: 'bar',
            itemStyle: { color: '#409EFF' },
            label: { show: true, position: 'top' }
        }]
    });

    window.addEventListener('resize', () => {
        userTypeChart.resize();
        userMoneyChart.resize();
        userContractChart.resize();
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
.welcome-card {
    background: linear-gradient(135deg, #1890ff 0%, #36cfc9 100%);
    color: white;
    border: none;
}
.welcome-header {
    display: flex;
    align-items: center;
}
.welcome-title {
    font-size: 24px;
    font-weight: bold;
    margin-bottom: 8px;
}
.welcome-subtitle {
    font-size: 16px;
    opacity: 0.9;
}
</style>