<template>
    <div class="page-container">
        <!-- 头部提示 -->
        <div class="alert-section">
            <el-alert 
                title="信用分变动监控中心" 
                description="实时追踪全系统用户的信用分（Defaults Score）变动日志。正向变动代表按时还款或结清，负向变动代表逾期或违约记录。" 
                type="info" 
                show-icon 
                :closable="false" 
            />
        </div>

        <!-- 日志列表 -->
        <div class="log-container">
            <el-empty v-if="data.tableData.length === 0" description="暂无信用分变动记录" />
            
            <div class="timeline-wrapper">
                <el-timeline>
                    <el-timeline-item
                        v-for="log in data.tableData"
                        :key="log.id"
                        :type="log.type === 'INCREASE' ? 'success' : 'danger'"
                        :timestamp="formatDate(log.time)"
                        placement="top"
                    >
                        <el-card class="log-card" shadow="hover">
                            <div class="log-header">
                                <div class="user-info">
                                    <el-icon><User /></el-icon>
                                    <span class="user-id">用户 ID: {{ log.userId }}</span>
                                </div>
                                <div class="score-change" :class="log.type === 'INCREASE' ? 'plus' : 'minus'">
                                    <span class="symbol">{{ log.type === 'INCREASE' ? '+' : '-' }}</span>
                                    <span class="amount">{{ log.amount }}</span>
                                    <span class="unit">分</span>
                                </div>
                            </div>
                            
                            <div class="log-content">
                                <div class="reason-box">
                                    <span class="label">变动原因:</span>
                                    <span class="text">{{ log.reason || '系统自动调整' }}</span>
                                </div>
                            </div>

                            <div class="log-footer">
                                <el-tag :type="log.type === 'INCREASE' ? 'success' : 'danger'" size="small" effect="plain">
                                    {{ log.type === 'INCREASE' ? '信用奖励' : '风险扣减' }}
                                </el-tag>
                                <span class="log-id">日志编号: #{{ log.id }}</span>
                            </div>
                        </el-card>
                    </el-timeline-item>
                </el-timeline>
            </div>
        </div>
    </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import request from "@/utils/request.js";
import { ElMessage } from "element-plus";
import { User } from "@element-plus/icons-vue";

const data = reactive({
    tableData: [],
});

const load = () => {
    request.get('/user/scoreLogs').then(res => {
        if (res.code === '200') {
            // 按时间倒序排列，最新的在前
            data.tableData = res.data.sort((a, b) => new Date(b.time) - new Date(a.time));
        } else {
            ElMessage.error(res.msg || '获取评分日志失败');
        }
    });
};

const formatDate = (timeStr) => {
    if (!timeStr) return '';
    const date = new Date(timeStr);
    return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
    });
};

onMounted(() => {
    load();
});
</script>

<style scoped>
.page-container {
    padding: 10px;
}

.alert-section {
    margin-bottom: 30px;
}

.timeline-wrapper {
    padding: 0 20px;
    max-width: 900px;
    margin: 0 auto;
}

.log-card {
    border-radius: 12px;
    border: none;
    transition: all 0.3s;
}

.log-card:hover {
    transform: translateX(5px);
}

.log-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
}

.user-info {
    display: flex;
    align-items: center;
    gap: 8px;
    color: #606266;
    font-size: 14px;
}

.user-id {
    font-weight: 600;
}

.score-change {
    display: flex;
    align-items: baseline;
    gap: 2px;
}

.score-change.plus {
    color: #67c23a;
}

.score-change.minus {
    color: #f56c6c;
}

.score-change .symbol {
    font-size: 16px;
    font-weight: 700;
}

.score-change .amount {
    font-size: 24px;
    font-weight: 800;
}

.score-change .unit {
    font-size: 12px;
    margin-left: 2px;
}

.log-content {
    background: #f8f9fa;
    padding: 12px 15px;
    border-radius: 8px;
    margin-bottom: 15px;
}

.reason-box {
    display: flex;
    gap: 10px;
    font-size: 13px;
}

.reason-box .label {
    color: #909399;
    white-space: nowrap;
}

.reason-box .text {
    color: #303133;
    line-height: 1.4;
}

.log-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.log-id {
    font-size: 11px;
    color: #c0c4cc;
}

:deep(.el-timeline-item__timestamp) {
    font-weight: 700;
    color: #303133;
    font-size: 14px;
    margin-bottom: 12px;
}
</style>
