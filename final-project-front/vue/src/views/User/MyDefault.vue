<template>
    <div class="page-container">
        <!-- 警示区域 -->
        <div class="alert-section">
            <el-alert 
                title="信用预警" 
                description="请及时处理以下违约合同，违约将严重影响您的信用评分并触发风控通报，可能导致账户受限或法律风险。" 
                type="error" 
                show-icon 
                :closable="false" 
            />
        </div>

        <!-- 违约列表区域 -->
        <div v-loading="data.loading" class="list-container">
            <el-empty v-if="overdueContracts.length === 0 && overdueMiniProjects.length === 0" description="太棒了！当前没有任何违约记录">
                <template #image>
                    <el-icon :size="60" color="#67C23A"><CircleCheck /></el-icon>
                </template>
            </el-empty>
            
            <el-row :gutter="30">
                <!-- 左侧：常规违约合同 (16/24) -->
                <el-col :span="16">
                    <div class="section-title" v-if="overdueContracts.length > 0">常规合同违约</div>
                    <el-row :gutter="20">
                        <el-col :xs="24" :sm="24" :md="12" :lg="12" v-for="item in overdueContracts" :key="item.contractId">
                            <el-card class="default-card" shadow="always">
                                <div class="card-header-danger">
                                    <el-icon><WarningFilled /></el-icon>
                                    <span>合同违约预警</span>
                                    <el-tag type="danger" effect="dark" class="overdue-tag">
                                        {{ getOverdueText(item) }}
                                    </el-tag>
                                </div>
                                
                                <div class="card-body">
                                    <div class="project-info">
                                        <span class="project-id">项目编号: {{ item.projectId }}</span>
                                        <span class="contract-id">合同ID: {{ item.contractId }}</span>
                                    </div>

                                    <div class="progress-box">
                                        <div class="progress-label">
                                            <span>偿还进度 (逾期中)</span>
                                            <span class="term-text">{{ item.paidTerm }} / {{ item.term }} 期</span>
                                        </div>
                                        <el-progress 
                                            :percentage="Math.round((item.paidTerm / item.term) * 100)" 
                                            status="exception"
                                            :stroke-width="10"
                                        />
                                    </div>

                                    <div class="amount-box">
                                        <div class="amount-item">
                                            <div class="label">应还租金 (第{{ item.paidTerm + 1 }}期)</div>
                                            <div class="value money">￥{{ item.rent }}</div>
                                        </div>
                                    </div>

                                    <div class="actions">
                                        <el-button type="danger" @click="repay(item)" icon="Wallet">
                                            立即处理违约还款
                                        </el-button>
                                    </div>
                                </div>
                            </el-card>
                        </el-col>
                    </el-row>
                </el-col>

                <!-- 右侧：小额借贷违约 (8/24) -->
                <el-col :span="8">
                    <div class="section-title" v-if="overdueMiniProjects.length > 0">借贷项目违约</div>
                    <el-row :gutter="15">
                        <el-col :span="24" v-for="item in overdueMiniProjects" :key="item.contractId">
                            <el-card class="default-card mini-default-card" shadow="hover">
                                <div class="card-header-danger mini-header">
                                    <el-icon><Warning /></el-icon>
                                    <span class="mini-title">借贷违约</span>
                                    <el-tag type="danger" size="small" effect="plain">{{ getOverdueText(item) }}</el-tag>
                                </div>
                                <div class="card-body mini-body">
                                    <div class="mini-info-item">
                                        <span class="label">借贷金额:</span>
                                        <span class="value money small-money">￥{{ item.rent }}</span>
                                    </div>
                                    <div class="mini-info-item">
                                        <span class="label">所属合同:</span>
                                        <span class="value">{{ item.contractId }}</span>
                                    </div>
                                    <div class="mini-actions">
                                        <el-button type="danger" size="small" plain @click="repay(item)">处理还款</el-button>
                                    </div>
                                </div>
                            </el-card>
                        </el-col>
                    </el-row>
                </el-col>
            </el-row>
        </div>
    </div>
</template>

<script setup>
import { reactive, computed, onMounted, onUnmounted } from "vue";
import request from "@/utils/request.js";
import { ElMessage, ElMessageBox } from "element-plus";
import { WarningFilled, CircleCheck, Wallet } from "@element-plus/icons-vue";
import ProjectWebSocket from "@/utils/websocket.js";

const currentUser = sessionStorage.getItem("currentUser") || 'null';
const user = JSON.parse(sessionStorage.getItem("code_" + currentUser) || '{}');

const data = reactive({
    tableData: [],
    loading: false
});

let webSocket = null;

// 处理WebSocket消息
const handleMessage = (msg) => {
    try {
        const res = JSON.parse(msg);
        if (res.type === 'default_notification') {
            ElMessage.warning(`收到一份违约催收通知 (合同ID: ${res.contractId})`);
            load(); 
        }
    } catch (e) {}
};

// 计算逾期文本
const getOverdueText = (row) => {
    if (!row.time) return '逾期中';
    const signDate = new Date(row.time);
    const currentDate = new Date();
    const nextDeadline = new Date(signDate.getTime() + (row.paidTerm + 1) * 1 * 24 * 60 * 60 * 1000);
    const diffTime = currentDate - nextDeadline;
    const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24)) + 1;
    
    if (diffDays >= 5) return `严重违约 (${diffDays}天)`;
    if (diffDays >= 1) return `合同违约 (${diffDays}天)`;
    return `逾期 (${diffDays}天)`;
};

// 过滤违约合同 (常规项目)
const overdueContracts = computed(() => {
    return data.tableData.filter(row => {
        if (row.status !== '已生效' || !row.time) return false;
        // isDefault 位 0 (违约) 为 1，位 1 (mini) 为 0
        return (row.isDefault & 1) === 1 && (row.isDefault & 2) === 0;
    });
});

// 过滤违约小额借贷 (小额项目)
const overdueMiniProjects = computed(() => {
    return data.tableData.filter(row => {
        if (row.status !== '已生效' || !row.time) return false;
        // isDefault 位 0 (违约) 为 1，位 1 (mini) 为 1
        return (row.isDefault & 1) === 1 && (row.isDefault & 2) === 2;
    });
});

const load = () => {
    data.loading = true;
    request.get('/contract/selectPage', {
        params: {
            pageNum: 1,
            pageSize: 100, 
            userId: user.userId
        }
    }).then(res => {
        if (res.code === '200') {
            data.tableData = res.data.list;
        }
    }).finally(() => {
        data.loading = false;
    });
};

const repay = (row) => {
    ElMessageBox.confirm(
        `确认还清第 ${row.paidTerm + 1} 期逾期租金 ￥${row.rent} 吗？还款后将恢复信用状态。`, 
        '逾期还款确认',
        {
            confirmButtonText: '立即还款',
            cancelButtonText: '取消',
            type: 'warning'
        }
    ).then(() => {
        const nextTerm = row.paidTerm + 1;
        request.put('/contract/update', {
            contractId: row.contractId,
            paidTerm: nextTerm,
            isDefault: 0, 
            status: nextTerm >= row.term ? '已结清' : '已生效'
        }).then(res => {
            if (res.code === '200') {
                ElMessage.success('逾期还款成功，信用分已恢复');
                
                let scoreAmount = 0;
                let reason = '';
                if (nextTerm >= row.term) {
                    scoreAmount = 10;
                    reason = `全额结清合同[${row.contractId}]奖励`;
                } else {
                    const signDate = new Date(row.time);
                    const currentDate = new Date();
                    const nextDeadline = new Date(signDate.getTime() + (row.paidTerm + 1) * 1 * 24 * 60 * 60 * 1000);
                    const diffTime = currentDate - nextDeadline;
                    const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24)) + 1;

                    if (diffDays >= 5) {
                        scoreAmount = 0;
                        reason = `偿还严重违约合同[${row.contractId}]第${nextTerm}期 (严重逾期不加分)`;
                    } else if (diffDays >= 1) {
                        scoreAmount = 1;
                        reason = `偿还违约合同[${row.contractId}]第${nextTerm}期奖励`;
                    } else {
                        scoreAmount = 2;
                        reason = `偿还单期合同[${row.contractId}]第${nextTerm}期奖励`;
                    }
                }

                if (scoreAmount > 0) {
                    request.put('/user/increaseDefaultsScore', {
                        userId: user.userId,
                        amount: scoreAmount,
                        reason: reason
                    }).then(() => {
                        console.log(`信用分已恢复/增加 ${scoreAmount} 分`);
                    });
                } else {
                    ElMessage.info('由于严重违约，本次还款不增加信用分');
                }

                load();
            }
        });
    }).catch(() => {});
};

onMounted(() => {
    load();
    if (user.userId) {
        webSocket = new ProjectWebSocket(user.userId, handleMessage);
    }
});

onUnmounted(() => {
    if (webSocket) {
        webSocket.close();
    }
});
</script>

<style scoped>
.page-container {
    padding: 10px;
}

.section-title {
    font-size: 18px;
    font-weight: 700;
    color: #f56c6c;
    margin-bottom: 15px;
    padding-left: 10px;
    border-left: 4px solid #f56c6c;
}

.alert-section {
    margin-bottom: 25px;
}

.list-container {
    min-height: 300px;
}

.default-card {
    margin-bottom: 20px;
    border: 1px solid #ffdbdb;
    border-radius: 12px;
    overflow: hidden;
    transition: all 0.3s;
}

.default-card:hover {
    box-shadow: 0 8px 24px rgba(245, 108, 108, 0.15) !important;
}

.card-header-danger {
    background: #fff5f5;
    padding: 12px 20px;
    display: flex;
    align-items: center;
    gap: 10px;
    color: #f56c6c;
    font-weight: 700;
    font-size: 15px;
    border-bottom: 1px solid #ffdbdb;
}

.overdue-tag {
    margin-left: auto;
}

.mini-default-card {
    border-top: 3px solid #f56c6c;
}

.mini-header {
    padding: 10px 15px !important;
}

.mini-title {
    font-size: 14px;
    flex: 1;
}

.mini-body {
    padding: 15px !important;
}

.mini-info-item {
    display: flex;
    justify-content: space-between;
    margin-bottom: 8px;
    font-size: 13px;
}

.mini-info-item .label {
    color: #909399;
}

.mini-info-item .small-money {
    font-size: 16px !important;
}

.mini-actions {
    margin-top: 15px;
    text-align: right;
}

.card-body {
    padding: 20px;
}

.project-info {
    display: flex;
    justify-content: space-between;
    font-size: 13px;
    color: #909399;
    margin-bottom: 20px;
}

.progress-box {
    margin-bottom: 25px;
}

.progress-label {
    display: flex;
    justify-content: space-between;
    font-size: 14px;
    margin-bottom: 10px;
    color: #606266;
}

.term-text {
    font-weight: 700;
}

.amount-box {
    background: #fcfcfc;
    padding: 15px;
    border-radius: 8px;
    border: 1px dashed #ffdbdb;
    margin-bottom: 25px;
}

.amount-item .label {
    font-size: 13px;
    color: #909399;
    margin-bottom: 8px;
}

.amount-item .value {
    font-size: 24px;
    font-weight: 800;
    color: #f56c6c;
}

.actions .el-button {
    width: 100%;
    height: 44px;
    font-weight: 700;
    letter-spacing: 1px;
}
</style>