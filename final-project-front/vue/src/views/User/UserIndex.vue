<template>
    <div style="padding: 20px">
        <!-- 统计卡片 -->
        <el-row :gutter="20">
            <el-col :span="6">
                <el-card shadow="hover" class="stat-card">
                    <template #header>
                        <div class="card-header">
                            <span>我的项目</span>
                            <el-icon color="#409EFF"><Files /></el-icon>
                        </div>
                    </template>
                    <div class="stat-value">{{ formatCount(data.stats.totalProjects) }}</div>
                    <div class="stat-label">总申报项目数</div>
                </el-card>
            </el-col>
            <el-col :span="6">
                <el-card shadow="hover" class="stat-card">
                    <template #header>
                        <div class="card-header">
                            <span>累计租金</span>
                            <el-icon color="#67C23A"><Money /></el-icon>
                        </div>
                    </template>
                    <div class="stat-value">￥{{ formatAmount(data.stats.totalRent) }}</div>
                    <div class="stat-label">合同总金额</div>
                </el-card>
            </el-col>
            <el-col :span="6">
                <el-card shadow="hover" class="stat-card">
                    <template #header>
                        <div class="card-header">
                            <span>每月租金</span>
                            <el-icon color="#E6A23C"><Calendar /></el-icon>
                        </div>
                    </template>
                    <div class="stat-value">￥{{ formatAmount(data.stats.monthlyRent) }}</div>
                    <div class="stat-label">当前月付总额</div>
                </el-card>
            </el-col>
            <el-col :span="6">
                <el-card shadow="hover" class="stat-card">
                    <template #header>
                        <div class="card-header">
                            <span>已租设备</span>
                            <el-icon color="#F56C6C"><ShoppingCart /></el-icon>
                        </div>
                    </template>
                    <div class="stat-value">{{ formatCount(data.stats.rentedEquipments) }}</div>
                    <div class="stat-label">当前租赁中设备</div>
                </el-card>
            </el-col>
        </el-row>

        <!-- 图表区域 -->
        <el-row :gutter="20" style="margin-top: 20px">
            <el-col :span="12">
                <el-card shadow="hover">
                    <template #header>
                        <div class="card-header">
                            <span>项目状态分布</span>
                        </div>
                    </template>
                    <div id="statusChart" style="height: 350px"></div>
                </el-card>
            </el-col>
            <el-col :span="12">
                <el-card shadow="hover">
                    <template #header>
                        <div class="card-header">
                            <span>租金数据对比</span>
                        </div>
                    </template>
                    <div id="rentChart" style="height: 350px"></div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>

<script setup>
import { reactive, onMounted, nextTick } from "vue";
import { Files, Money, Calendar, ShoppingCart } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import * as echarts from 'echarts';

const currentUser = sessionStorage.getItem("currentUser") || 'null'
const userData = JSON.parse(sessionStorage.getItem("code_" + currentUser) || '{}')

const data = reactive({
    stats: {
        totalProjects: 0,
        totalRent: 0,
        monthlyRent: 0,
        rentedEquipments: 0,
        projectStatusCount: {}
    }
})

// 格式化金额：过万显示“万”，保留两位小数
const formatAmount = (value) => {
    if (!value) return '0.00'
    if (value >= 100000000) {
        return (value / 100000000).toFixed(2) + ' 亿'
    } else if (value >= 10000) {
        return (value / 10000).toFixed(2) + ' 万'
    }
    return value.toFixed(2)
}

// 格式化数量：过万显示“万”
const formatCount = (value) => {
    if (!value) return 0
    if (value >= 100000000) {
        return (value / 100000000).toFixed(2) + ' 亿'
    } else if (value >= 10000) {
        return (value / 10000).toFixed(2) + ' 万'
    }
    return value
}

const loadStats = () => {
    request.get('/user/getStatistics/' + userData.userId).then(res => {
        if (res.code === '200') {
            data.stats = res.data
            nextTick(() => {
                initCharts()
            })
        }
    })
}

const initCharts = () => {
    // 1. 项目状态分布 (饼图)
    const statusChart = echarts.init(document.getElementById('statusChart'));
    const statusData = Object.keys(data.stats.projectStatusCount).map(key => ({
        name: key,
        value: data.stats.projectStatusCount[key]
    }));

    statusChart.setOption({
        tooltip: { 
            trigger: 'item',
            formatter: (params) => `${params.seriesName}<br/>${params.name}: ${formatCount(params.value)} (${params.percent}%)`
        },
        legend: { bottom: '5%', left: 'center' },
        series: [{
            name: '项目状态',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
            label: { show: false, position: 'center' },
            emphasis: { label: { show: true, fontSize: 20, fontWeight: 'bold' } },
            labelLine: { show: false },
            data: statusData.length > 0 ? statusData : [{ name: '暂无数据', value: 0 }]
        }]
    });

    // 2. 租金对比 (柱状图)
    const rentChart = echarts.init(document.getElementById('rentChart'));
    rentChart.setOption({
        tooltip: { 
            trigger: 'axis',
            formatter: (params) => {
                let res = params[0].name + '<br/>'
                params.forEach(item => {
                    res += item.marker + item.seriesName + ': ￥' + formatAmount(item.value) + '<br/>'
                })
                return res
            }
        },
        xAxis: { type: 'category', data: ['累计总租金', '每月总租金'] },
        yAxis: { 
            type: 'value', 
            name: '金额 (元)',
            axisLabel: {
                formatter: (value) => formatAmount(value)
            }
        },
        series: [{
            name: '租金金额',
            data: [
                { value: data.stats.totalRent, itemStyle: { color: '#67C23A' } },
                { value: data.stats.monthlyRent, itemStyle: { color: '#E6A23C' } }
            ],
            type: 'bar',
            barWidth: '40%',
            label: { 
                show: true, 
                position: 'top', 
                formatter: (params) => '￥' + formatAmount(params.value)
            }
        }]
    });

    window.addEventListener('resize', () => {
        statusChart.resize();
        rentChart.resize();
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
}
.stat-value {
    font-size: 28px;
    font-weight: bold;
    color: #303133;
    margin: 10px 0;
}
.stat-label {
    font-size: 14px;
    color: #909399;
}
</style>