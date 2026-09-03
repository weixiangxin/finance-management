<template>
    <div class="page-container">
        <!-- 搜索区域 -->
        <div class="search-card">
            <el-input clearable @clear="load" class="search-input" v-model="data.projectId" placeholder="项目编号查询" :prefix-icon="Search"></el-input>
            <el-button type="primary" @click="load" :icon="Search">查 询</el-button>
            <el-button @click="reset" :icon="Refresh">重 置</el-button>
        </div>

        <!-- 合同列表区域 -->
        <div v-loading="data.loading" class="list-container">
            <el-empty v-if="data.tableData.length === 0" description="暂无合同数据" />
            
            <el-row :gutter="30">
                <!-- 左侧：常规项目 (16:8 比例) -->
                <el-col :span="16">
                    <div class="column-header">
                        <el-icon class="header-icon primary"><Wallet /></el-icon>
                        <span class="header-text">常规租赁项目</span>
                        <el-badge :value="regularContracts.length" class="item-count" type="primary" />
                    </div>

                    <el-row :gutter="20">
                        <el-col :xs="24" :sm="12" :md="12" v-for="item in regularContracts" :key="item.contractId">
                            <el-card class="contract-card regular-card" shadow="hover">
                                <div class="contract-body">
                                    <div class="main-info">
                                        <div class="project-id-tag">项目: {{ item.projectId }}</div>
                                        <div class="contract-id">合同 ID: {{ item.contractId }}</div>
                                        <el-tag :type="getStatusType(item.status)" effect="plain" class="status-tag">
                                            {{ item.status === '已生效' ? '待还款' : item.status }}
                                        </el-tag>
                                    </div>

                                    <div class="progress-section">
                                        <div class="progress-label">
                                            <span>还款进度</span>
                                            <span class="term-text">{{ item.paidTerm }} / {{ item.term }} 期</span>
                                        </div>
                                        <el-progress 
                                            :percentage="Math.round((item.paidTerm / item.term) * 100)" 
                                            :stroke-width="12"
                                            :status="item.status === '已结清' ? 'success' : ''"
                                            :color="getProgressColor(item)"
                                        />
                                    </div>

                                    <div class="detail-grid">
                                        <div class="detail-item">
                                            <div class="label">月租金</div>
                                            <div class="value money">￥{{ item.rent }}</div>
                                        </div>
                                        <div class="detail-item">
                                            <div class="label">年利率</div>
                                            <div class="value">{{ (item.interest * 100).toFixed(2) }}%</div>
                                        </div>
                                        <div class="detail-item">
                                            <div class="label">签订时间</div>
                                            <div class="value date">{{ item.time }}</div>
                                        </div>
                                    </div>

                                    <div class="actions-area">
                                        <el-button 
                                            type="primary" 
                                            icon="Money"
                                            @click="repay(item, 'single')" 
                                            :disabled="item.status !== '已生效'"
                                        >还单期</el-button>
                                        <el-button 
                                            type="success" 
                                            icon="Check"
                                            @click="repay(item, 'all')" 
                                            :disabled="item.status !== '已生效'"
                                        >全额结清</el-button>
                                        <el-button 
                                            type="warning" 
                                            icon="Link"
                                            @click="openMiniProject(item)" 
                                            :disabled="item.status !== '已生效'"
                                        >小额借贷</el-button>
                                    </div>
                                </div>
                            </el-card>
                        </el-col>
                    </el-row>
                    <el-empty v-if="regularContracts.length === 0" description="暂无常规合同" />
                </el-col>

                <!-- 右侧：小额借贷项目 (16:8 比例) -->
                <el-col :span="8">
                    <div class="column-header">
                        <el-icon class="header-icon warning"><Tools /></el-icon>
                        <span class="header-text">小额借贷 / 维修项目</span>
                        <el-badge :value="miniContracts.length" class="item-count" type="warning" />
                    </div>

                    <div v-for="item in miniContracts" :key="item.contractId" class="mini-card-wrapper">
                        <el-card class="contract-card mini-card" shadow="hover">
                            <div class="contract-body">
                                <div class="main-info">
                                    <div class="mini-type-tag" :class="item.interest > 0 ? 'money' : 'repair'">
                                        {{ item.interest > 0 ? '资金借贷' : '设备维修' }}
                                    </div>
                                    <div class="contract-id">ID: {{ item.contractId }}</div>
                                    <el-tag :type="getStatusType(item.status)" size="small" effect="dark">
                                        {{ item.status }}
                                    </el-tag>
                                </div>

                                <div class="mini-progress">
                                    <div class="progress-info">
                                        <span>还款进度</span>
                                        <span class="term">{{ item.paidTerm }} / {{ item.term }} 期</span>
                                    </div>
                                    <el-progress 
                                        :percentage="Math.round((item.paidTerm / item.term) * 100)" 
                                        :stroke-width="8"
                                        :status="item.status === '已结清' ? 'success' : ''"
                                    />
                                </div>

                                <div class="mini-details">
                                    <div class="detail-row">
                                        <span class="label">借贷金额:</span>
                                        <span class="value price">￥{{ item.rent }}</span>
                                    </div>
                                    <div class="detail-row">
                                        <span class="label">年化利率:</span>
                                        <span class="value">{{ (item.interest * 100).toFixed(1) }}%</span>
                                    </div>
                                    <div class="detail-row">
                                        <span class="label">归属项目:</span>
                                        <span class="value">{{ item.projectId }}</span>
                                    </div>
                                </div>

                                <div class="mini-actions">
                                    <el-button 
                                        type="primary" 
                                        size="small"
                                        icon="Check"
                                        @click="repay(item, 'all')" 
                                        :disabled="item.status !== '已生效'"
                                        style="width: 100%"
                                    >立即结清</el-button>
                                </div>
                            </div>
                        </el-card>
                    </div>
                    <el-empty v-if="miniContracts.length === 0" description="暂无小额借贷" />
                </el-col>
            </el-row>
        </div>

        <!-- 小额借贷申请弹窗 -->
        <el-dialog title="申请小额借贷" v-model="miniProject.visible" width="400px" destroy-on-close>
            <el-form :model="miniProject.form" label-width="100px" ref="miniProjectFormRef" :rules="miniProject.rules">
                <el-form-item label="所属合同">
                    <el-input v-model="miniProject.form.contractId" disabled></el-input>
                </el-form-item>
                <el-form-item label="借贷原因" prop="reason">
                    <el-radio-group v-model="miniProject.form.reason">
                        <el-radio label="维修设备">维修设备</el-radio>
                        <el-radio label="资金借贷">资金借贷</el-radio>
                    </el-radio-group>
                </el-form-item>
                <el-form-item label="借贷金额" prop="rent">
                    <el-input-number v-model="miniProject.form.rent" :min="1" :max="5000" placeholder="金额"></el-input-number>
                </el-form-item>
                <el-form-item label="业务经理" prop="workerId">
                    <el-select v-model="miniProject.form.workerId" placeholder="请选择业务经理">
                        <el-option
                            v-for="item in salespersonOptions"
                            :key="item.workerId"
                            :label="item.name"
                            :value="item.workerId"
                        />
                    </el-select>
                </el-form-item>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="miniProject.visible = false">取 消</el-button>
                    <el-button type="primary" @click="submitMiniProject">提 交</el-button>
                </div>
            </template>
        </el-dialog>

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
import { reactive, onMounted, ref, computed } from "vue";
import { Search, Refresh, Money, Check, Link, Wallet, Tools } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import { ElMessage, ElMessageBox } from "element-plus";

const currentUser = sessionStorage.getItem("currentUser") || 'null';

const data = reactive({
    user: JSON.parse(sessionStorage.getItem("code_" + currentUser) || '{}'),
    projectId: null,
    pageNum: 1,
    pageSize: 100,
    total: 0,
    tableData: [],
    loading: false
});

const regularContracts = computed(() => {
    return data.tableData.filter(item => (item.isDefault & 2) === 0);
});

const miniContracts = computed(() => {
    return data.tableData.filter(item => (item.isDefault & 2) === 2);
});

const salespersonOptions = ref([]);
const miniProjectFormRef = ref();
const miniProject = reactive({
    visible: false,
    form: {
        contractId: null,
        userId: null,
        workerId: null,
        reason: '维修设备',
        rent: 500,
        status: '待审核'
    },
    rules: {
        reason: [{ required: true, message: '请选择原因', trigger: 'change' }],
        rent: [{ required: true, message: '请输入金额', trigger: 'blur' }],
        workerId: [{ required: true, message: '请选择业务经理', trigger: 'change' }]
    }
});

const openMiniProject = (row) => {
    miniProject.form.contractId = row.contractId;
    miniProject.form.userId = data.user.userId;
    miniProject.form.workerId = null;
    miniProject.visible = true;
};

const submitMiniProject = () => {
    miniProjectFormRef.value.validate((valid) => {
        if (valid) {
            request.post('/miniProject/apply', miniProject.form).then(res => {
                if (res.code === '200') {
                    ElMessage.success('小额借贷申请提交成功');
                    miniProject.visible = false;
                } else {
                    ElMessage.error(res.msg || '申请失败');
                }
            });
        }
    });
};

const getStatusType = (status) => {
    switch (status) {
        case '待放款': return 'warning';
        case '已生效': return 'primary';
        case '已结清': return 'success';
        default: return 'info';
    }
};

const getProgressColor = (item) => {
    const p = (item.paidTerm / item.term) * 100;
    if (p === 100) return '#67C23A';
    if (p > 50) return '#409EFF';
    return '#E6A23C';
};

// 加载合同数据
const load = () => {
    data.loading = true;
    request.get('/contract/selectPage', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            projectId: data.projectId,
            userId: data.user.userId
        }
    }).then(res => {
        if (res.code === '200') {
            data.tableData = res.data.list;
            data.total = res.data.total;
        } else {
            ElMessage.error(res.msg || '获取合同列表失败');
        }
    }).finally(() => {
        data.loading = false;
    });
};

// 还款操作 (type: 'single' | 'all')
const repay = (row, type) => {
    const isFull = type === 'all';
    const nextTerm = isFull ? row.term : (row.paidTerm + 1);
    const amount = isFull ? (row.rent * (row.term - row.paidTerm)) : row.rent;

    ElMessageBox.confirm(
        `确认对合同 [${row.contractId}] 进行${isFull ? '全额结清' : '单期还款'}吗？金额: ￥${amount.toFixed(2)}`,
        '还款确认',
        {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: isFull ? 'warning' : 'info',
        }
    ).then(() => {
        const updateData = {
            contractId: row.contractId,
            paidTerm: nextTerm,
            status: nextTerm >= row.term ? '已结清' : '已生效'
        };

        request.put('/contract/update', updateData).then(res => {
            if (res.code === '200') {
                ElMessage.success(isFull ? '合同已结清' : `第 ${nextTerm} 期还款成功`);
                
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
                        userId: data.user.userId,
                        amount: scoreAmount,
                        reason: reason
                    }).then(() => {
                        console.log(`信用分已增加 ${scoreAmount} 分`);
                    });
                } else if (!isFull) {
                    ElMessage.info('由于严重违约，本次还款不增加信用分');
                }

                load();
            } else {
                ElMessage.error(res.msg || '还款失败');
            }
        });
    }).catch(() => {});
};

// 重置查询条件
const reset = () => {
    data.projectId = null;
    load();
};

onMounted(() => {
    load();
    // 获取业务员列表
    request.get('/user/getBMList').then(res => {
        if (res.code === '200') {
            salespersonOptions.value = res.data;
        }
    });
});
</script>

<style scoped>
.page-container {
    padding: 10px;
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

.list-container {
    min-height: 400px;
}

.column-header {
    display: flex;
    align-items: center;
    margin-bottom: 20px;
    padding-bottom: 10px;
    border-bottom: 2px solid #f0f2f5;
}

.header-icon {
    font-size: 24px;
    margin-right: 10px;
}

.header-icon.primary { color: #409EFF; }
.header-icon.warning { color: #E6A23C; }

.header-text {
    font-size: 18px;
    font-weight: 700;
    color: #303133;
    margin-right: 8px;
}

.contract-card {
    margin-bottom: 20px;
    border-radius: 12px;
    border: none;
    background: #fff;
    box-shadow: 0 4px 16px rgba(0,0,0,0.05);
    transition: all 0.3s;
}

.contract-card:hover {
    transform: translateY(-5px);
    box-shadow: 0 8px 24px rgba(0,0,0,0.1);
}

.mini-card {
    border-left: 4px solid #E6A23C;
}

.mini-card-wrapper {
    margin-bottom: 15px;
}

.mini-type-tag {
    font-size: 12px;
    font-weight: 700;
    padding: 2px 8px;
    border-radius: 4px;
    margin-right: 8px;
}

.mini-type-tag.money {
    background: #fdf6ec;
    color: #e6a23c;
    border: 1px solid #faecd8;
}

.mini-type-tag.repair {
    background: #f0f9eb;
    color: #67c23a;
    border: 1px solid #e1f3d8;
}

.mini-progress {
    margin: 15px 0;
}

.mini-progress .progress-info {
    display: flex;
    justify-content: space-between;
    font-size: 12px;
    color: #909399;
    margin-bottom: 4px;
}

.mini-details {
    background: #f8f9fb;
    padding: 12px;
    border-radius: 8px;
    margin-bottom: 15px;
}

.mini-details .detail-row {
    display: flex;
    justify-content: space-between;
    margin-bottom: 6px;
    font-size: 13px;
}

.mini-details .label { color: #909399; }
.mini-details .value { color: #303133; font-weight: 600; }
.mini-details .price { color: #f56c6c; }

.contract-body {
    padding: 10px;
}

.main-info {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 20px;
}

.project-id-tag {
    background: #f0f7ff;
    color: #409eff;
    padding: 4px 12px;
    border-radius: 20px;
    font-size: 13px;
    font-weight: 600;
}

.contract-id {
    font-size: 14px;
    color: #909399;
    flex: 1;
}

.status-tag {
    border-radius: 4px;
}

.progress-section {
    margin-bottom: 25px;
}

.progress-label {
    display: flex;
    justify-content: space-between;
    font-size: 14px;
    margin-bottom: 8px;
    color: #606266;
}

.term-text {
    font-weight: 700;
    color: #303133;
}

.detail-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 15px;
    margin-bottom: 20px;
    padding: 15px;
    background: #fcfcfc;
    border-radius: 8px;
    border: 1px solid #f2f6fc;
}

.detail-item .label {
    font-size: 12px;
    color: #909399;
    margin-bottom: 5px;
}

.detail-item .value {
    font-size: 14px;
    color: #303133;
    font-weight: 600;
}

.detail-item .money {
    color: #f56c6c;
    font-size: 16px;
}

.detail-item .date {
    font-size: 12px;
}

.actions-area {
    display: flex;
    gap: 10px;
}

.actions-area .el-button {
    flex: 1;
    height: 36px;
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