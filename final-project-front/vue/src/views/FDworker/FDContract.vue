<template>
    <div class="page-container">
        <!-- 搜索区域 -->
        <div class="search-card">
            <el-input clearable @clear="load" class="search-input" v-model="data.projectId" placeholder="项目编号查询" :prefix-icon="Search"></el-input>
            <el-button type="primary" @click="load" :icon="Search">查 询</el-button>
            <el-button @click="reset" :icon="Refresh">重 置</el-button>
        </div>

        <!-- 合同列表 -->
        <div v-loading="data.loading" class="list-container">
            <el-empty v-if="regularContracts.length === 0 && miniContracts.length === 0" description="暂无合同数据" />
            
            <el-row :gutter="30">
                <!-- 左侧：常规租赁合同 (16/24) -->
                <el-col :span="16">
                    <div class="section-title" v-if="regularContracts.length > 0">设备租赁合同</div>
                    <el-row :gutter="20">
                        <el-col :xs="24" :sm="12" :md="12" :lg="12" v-for="item in regularContracts" :key="item.contractId">
                            <el-card class="contract-card" shadow="hover">
                                <div class="card-header-flex">
                                    <div class="left">
                                        <span class="project-tag">项目: {{ item.projectId }}</span>
                                        <span class="contract-id">ID: {{ item.contractId }}</span>
                                    </div>
                                    <div class="right">
                                        <el-tag :type="item.status === '已结清' ? 'info' : 'success'" effect="plain">
                                            {{ item.status }}
                                        </el-tag>
                                    </div>
                                </div>

                                <div class="card-body">
                                    <div class="progress-box">
                                        <div class="progress-info">
                                            <span>还款进度</span>
                                            <span class="term-count">{{ item.paidTerm }} / {{ item.term }} 期</span>
                                        </div>
                                        <el-progress 
                                            :percentage="Math.round((item.paidTerm / item.term) * 100)" 
                                            :stroke-width="12"
                                            :status="item.status === '已结清' ? 'success' : ''"
                                        />
                                    </div>

                                    <div class="repayment-status-box" :class="getRepaymentStatus(item).type">
                                        <div class="status-label">当前还款状态判定</div>
                                        <div class="status-value">
                                            <el-icon v-if="getRepaymentStatus(item).isOverdue"><Warning /></el-icon>
                                            <el-icon v-else><CircleCheck /></el-icon>
                                            <span>{{ getRepaymentStatus(item).text }}</span>
                                        </div>
                                    </div>

                                    <div class="info-footer">
                                        <div class="user-id">客户 ID: {{ item.userId }}</div>
                                        <div class="rent-info">月租: <span class="money">￥{{ item.rent }}</span></div>
                                    </div>

                                    <div class="card-actions" v-if="item.status !== '已结清' && getRepaymentStatus(item).isOverdue">
                                        <el-button 
                                            type="warning" 
                                            size="small"
                                            :plain="getRepaymentStatus(item).diffDays >= 5"
                                            @click="notifyOrdinary(item)"
                                        >普通违约</el-button>
                                        <el-button 
                                            type="danger" 
                                            size="small"
                                            :plain="getRepaymentStatus(item).diffDays < 5"
                                            :disabled="getRepaymentStatus(item).diffDays < 5"
                                            @click="notifySerious(item)"
                                        >严重违约</el-button>
                                    </div>
                                    <div class="card-actions" v-else>
                                        <el-button type="info" plain disabled style="width: 100%" icon="Check">还款状态正常</el-button>
                                    </div>
                                </div>
                            </el-card>
                        </el-col>
                    </el-row>
                </el-col>

                <!-- 右侧：小额借贷合同 (8/24) -->
                <el-col :span="8">
                    <div class="section-title" v-if="miniContracts.length > 0">小额借贷合同</div>
                    <el-row :gutter="15">
                        <el-col :span="24" v-for="item in miniContracts" :key="item.contractId">
                            <el-card class="contract-card mini-contract-card" shadow="hover">
                                <div class="card-header-flex">
                                    <div class="left">
                                        <span class="project-tag">借贷: {{ item.projectId }}</span>
                                        <span class="contract-id">ID: {{ item.contractId }}</span>
                                    </div>
                                    <div class="right">
                                        <el-tag :type="item.status === '已结清' ? 'info' : 'warning'" effect="plain">
                                            {{ item.status }}
                                        </el-tag>
                                    </div>
                                </div>

                                <div class="card-body">
                                    <div class="progress-box">
                                        <div class="progress-info">
                                            <span>回款进度</span>
                                            <span class="term-count">{{ item.paidTerm }} / {{ item.term }} 期</span>
                                        </div>
                                        <el-progress 
                                            :percentage="Math.round((item.paidTerm / item.term) * 100)" 
                                            :stroke-width="12"
                                            :status="item.status === '已结清' ? 'success' : ''"
                                        />
                                    </div>

                                    <div class="repayment-status-box" :class="getRepaymentStatus(item).type">
                                        <div class="status-label">当前还款状态判定</div>
                                        <div class="status-value">
                                            <el-icon v-if="getRepaymentStatus(item).isOverdue"><Warning /></el-icon>
                                            <el-icon v-else><CircleCheck /></el-icon>
                                            <span>{{ getRepaymentStatus(item).text }}</span>
                                        </div>
                                    </div>

                                    <div class="info-footer">
                                        <div class="user-id">客户 ID: {{ item.userId }}</div>
                                        <div class="rent-info">金额: <span class="money">￥{{ item.rent }}</span></div>
                                    </div>

                                    <div class="card-actions" v-if="item.status !== '已结清' && getRepaymentStatus(item).isOverdue">
                                        <el-button 
                                            type="warning" 
                                            size="small"
                                            :plain="getRepaymentStatus(item).diffDays >= 5"
                                            @click="notifyOrdinary(item)"
                                        >普通</el-button>
                                        <el-button 
                                            type="danger" 
                                            size="small"
                                            :plain="getRepaymentStatus(item).diffDays < 5"
                                            :disabled="getRepaymentStatus(item).diffDays < 5"
                                            @click="notifySerious(item)"
                                        >严重</el-button>
                                    </div>
                                    <div class="card-actions" v-else>
                                        <el-button type="info" plain disabled style="width: 100%" size="small" icon="Check">还款状态正常</el-button>
                                    </div>
                                </div>
                            </el-card>
                        </el-col>
                    </el-row>
                </el-col>
            </el-row>
        </div>

        <!-- 分页区域 -->
        <div class="pagination-container" v-if="data.total > 0">
            <el-pagination
                v-model:current-page="data.pageNum"
                v-model:page-size="data.pageSize"
                layout="total, prev, pager, next"
                :total="data.total"
                @current-change="load"
            />
        </div>
    </div>
</template>

<script setup>
import { reactive, onMounted, computed } from "vue";
import { Search, Refresh, Warning, CircleCheck, Bell, Message, Check } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import { ElMessage, ElMessageBox } from "element-plus";

const data = reactive({
    projectId: null,
    pageNum: 1,
    pageSize: 100, // 这里由于分两列展示，我们加载多一点数据由前端过滤
    total: 0,
    tableData: [],
    loading: false
});

// 过滤常规合同 (isDefault 不含 mini 标记 2)
const regularContracts = computed(() => {
    return data.tableData.filter(item => (item.isDefault & 2) === 0);
});

// 过滤小额借贷合同 (isDefault 包含 mini 标记 2)
const miniContracts = computed(() => {
    return data.tableData.filter(item => (item.isDefault & 2) === 2);
});

// 加载合同数据（已生效和已结清）
const load = () => {
    data.loading = true;
    request.get('/contract/selectPage', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            projectId: data.projectId,
            status: '已生效,已结清'
        }
    }).then(res => {
        if (res.code === '200') {
            data.tableData = res.data.list;
            data.total = res.data.total;
        } else {
            ElMessage.error(res.msg || '获取数据失败');
        }
    }).finally(() => {
        data.loading = false;
    });
};

const getRepaymentStatus = (row) => {
    if (row.status === '已结清') {
        return { text: '已结清', type: 'info', isOverdue: false, diffDays: 0 };
    }
    if (!row.time) return { text: '时间缺失', type: 'info', isOverdue: false, diffDays: 0 };
    
    const signDate = new Date(row.time);
    const currentDate = new Date();
    const nextDeadline = new Date(signDate.getTime() + (row.paidTerm + 1) * 1 * 24 * 60 * 60 * 1000);
    const diffTime = currentDate - nextDeadline;
    const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24));
    
    if (diffDays >= 0) {
        const actualOverdueDays = diffDays + 1;
        if (actualOverdueDays >= 5) return { text: `严重违约 (${actualOverdueDays}天)`, type: 'danger', isOverdue: true, diffDays: actualOverdueDays };
        if (actualOverdueDays >= 1) return { text: `已违约 (${actualOverdueDays}天)`, type: 'danger', isOverdue: true, diffDays: actualOverdueDays };
        return { text: `已逾期 (${actualOverdueDays}天)`, type: 'warning', isOverdue: true, diffDays: actualOverdueDays };
    } else {
        return { text: `还剩 ${Math.abs(diffDays)} 天到期`, type: 'primary', isOverdue: false, diffDays: diffDays };
    }
};

const notifyOrdinary = (row) => {
    const status = getRepaymentStatus(row);
    if (status.diffDays < 1) {
        ElMessage.warning(`该合同尚未达到违约天数 (当前逾期 ${status.diffDays} 天)`);
        return;
    }

    ElMessageBox.confirm(
        `确认对客户 [ID: ${row.userId}] 执行“普通违约催收”吗？将扣减信用分 10 分。`, 
        '普通违约催收', 
        {
            confirmButtonText: '确认发送',
            cancelButtonText: '取消',
            type: 'warning',
        }
    ).then(() => {
        request.put('/user/reduceDefaultsScore', {
            userId: row.userId,
            amount: 10,
            contractId: row.contractId,
            reason: `合同[${row.contractId}]普通违约催收扣分`
        }).then(res => {
            if (res.code === '200') {
                ElMessage.success('催收成功，已扣除 10 分信用分');
            }
        });
    });
};

const notifySerious = (row) => {
    const status = getRepaymentStatus(row);
    if (status.diffDays < 5) {
        ElMessage.warning(`该合同尚未达到严重违约天数 (当前逾期 ${status.diffDays} 天，需满 5 天)`);
        return;
    }

    ElMessageBox.confirm(
        `该合同已严重违约 ${status.diffDays} 天。确认执行“严重违约处理”吗？将扣减信用分 20 分，并同步通知风控部门。`, 
        '严重违约处理', 
        {
            confirmButtonText: '立即执行',
            cancelButtonText: '取消',
            type: 'error',
        }
    ).then(() => {
        request.put('/user/reduceDefaultsScore', {
            userId: row.userId,
            amount: 20,
            contractId: row.contractId,
            reason: `合同[${row.contractId}]严重违约催收扣分 (已通知风控)`
        }).then(res => {
            if (res.code === '200') {
                ElMessage.success('严重违约处理成功，风控部门已介入并扣分');
            }
        });
    });
};

const reset = () => {
    data.projectId = null;
    load();
};

onMounted(() => {
    load();
});
</script>

<style scoped>
.page-container {
    padding: 10px;
}

.section-title {
    font-size: 18px;
    font-weight: 700;
    color: #409eff;
    margin-bottom: 15px;
    padding-left: 10px;
    border-left: 4px solid #409eff;
}

.search-card {
    background: #fff;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 20px;
    box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
    display: flex;
    align-items: center;
    gap: 10px;
}

.search-input {
    width: 240px;
}

.contract-card {
    margin-bottom: 20px;
    border-radius: 12px;
    border: none;
    transition: all 0.3s;
}

.contract-card:hover {
    transform: translateY(-5px);
    box-shadow: 0 12px 24px rgba(0,0,0,0.1) !important;
}

.mini-contract-card {
    border-top: 3px solid #e6a23c;
}

.card-header-flex {
    padding: 15px 20px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    border-bottom: 1px solid #f0f2f5;
}

.project-tag {
    background: #f0f7ff;
    color: #409eff;
    padding: 2px 10px;
    border-radius: 4px;
    font-size: 12px;
    font-weight: 600;
    margin-right: 10px;
}

.contract-id {
    font-size: 13px;
    color: #909399;
}

.card-body {
    padding: 20px;
}

.progress-box {
    margin-bottom: 20px;
}

.progress-info {
    display: flex;
    justify-content: space-between;
    font-size: 13px;
    margin-bottom: 8px;
    color: #606266;
}

.term-count {
    font-weight: 700;
}

.repayment-status-box {
    padding: 12px 15px;
    border-radius: 8px;
    margin-bottom: 20px;
    transition: all 0.3s;
}

.repayment-status-box.danger {
    background: #fef0f0;
    color: #f56c6c;
}

.repayment-status-box.warning {
    background: #fdf6ec;
    color: #e6a23c;
}

.repayment-status-box.primary {
    background: #f0f9eb;
    color: #67c23a;
}

.repayment-status-box.info {
    background: #f4f4f5;
    color: #909399;
}

.status-label {
    font-size: 11px;
    margin-bottom: 4px;
    opacity: 0.8;
}

.status-value {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 14px;
    font-weight: 700;
}

.info-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 13px;
    color: #909399;
    margin-bottom: 20px;
    padding-top: 10px;
    border-top: 1px dashed #ebeef5;
}

.rent-info .money {
    color: #f56c6c;
    font-weight: 700;
}

.card-actions {
    display: flex;
    gap: 10px;
}

.card-actions .el-button {
    flex: 1;
}

.pagination-container {
    margin-top: 30px;
    display: flex;
    justify-content: center;
    background: #fff;
    padding: 15px;
    border-radius: 8px;
}
</style>
