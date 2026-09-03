<template>
    <div class="page-container">
        <!-- 搜索区域 -->
        <div class="search-card">
            <el-input clearable @clear="load" class="search-input" v-model="data.projectId" placeholder="项目编号查询" :prefix-icon="Search"></el-input>
            <el-button type="primary" @click="load" :icon="Search">查 询</el-button>
            <el-button @click="reset" :icon="Refresh">重 置</el-button>
        </div>

        <!-- 合同记录列表 -->
        <div v-loading="data.loading" class="list-container">
            <el-empty v-if="regularContracts.length === 0 && miniContracts.length === 0" description="暂无相关合同记录" />
            
            <el-row :gutter="30">
                <!-- 左侧：常规租赁合同 (16/24) -->
                <el-col :span="16">
                    <div class="section-title" v-if="regularContracts.length > 0">设备租赁回款</div>
                    <el-row :gutter="20">
                        <el-col :xs="24" :sm="12" :md="12" :lg="12" v-for="item in regularContracts" :key="item.contractId">
                            <el-card class="contract-card" shadow="hover">
                                <div class="contract-body">
                                    <div class="main-info">
                                        <div class="project-tag">项目: {{ item.projectId }}</div>
                                        <div class="user-id">客户 ID: {{ item.userId }}</div>
                                        <el-tag :type="getStatusType(item.status)" effect="dark" size="small">
                                            {{ item.status }}
                                        </el-tag>
                                    </div>

                                    <div class="progress-section">
                                        <div class="progress-label">
                                            <span>回款进度</span>
                                            <span class="term-text">{{ item.paidTerm }} / {{ item.term }} 期</span>
                                        </div>
                                        <el-progress 
                                            :percentage="Math.round((item.paidTerm / item.term) * 100)" 
                                            :stroke-width="10"
                                            :status="item.status === '已结清' ? 'success' : ''"
                                        />
                                    </div>

                                    <div class="info-grid">
                                        <div class="info-item">
                                            <div class="label">合同金额 (月)</div>
                                            <div class="value price">￥{{ item.rent }}</div>
                                        </div>
                                        <div class="info-item">
                                            <div class="label">合同利率</div>
                                            <div class="value">{{ (item.interest * 100).toFixed(2) }}%</div>
                                        </div>
                                        <div class="info-item">
                                            <div class="label">签订时间</div>
                                            <div class="value date">{{ item.time }}</div>
                                        </div>
                                    </div>
                                </div>
                            </el-card>
                        </el-col>
                    </el-row>
                </el-col>

                <!-- 右侧：小额借贷记录 (8/24) -->
                <el-col :span="8">
                    <div class="section-title" v-if="miniContracts.length > 0">小额借贷回款</div>
                    <el-row :gutter="15">
                        <el-col :span="24" v-for="item in miniContracts" :key="item.contractId">
                            <el-card class="contract-card mini-account-card" shadow="hover">
                                <div class="mini-header">
                                    <span class="mini-id">ID: {{ item.contractId }}</span>
                                    <el-tag :type="getStatusType(item.status)" size="small" effect="plain">{{ item.status }}</el-tag>
                                </div>
                                <div class="card-body mini-body">
                                    <div class="mini-info-item">
                                        <span class="label">借贷金额:</span>
                                        <span class="value price small-price">￥{{ item.rent }}</span>
                                    </div>
                                    <div class="mini-info-item">
                                        <span class="label">回款状态:</span>
                                        <span class="value">{{ item.paidTerm === 1 ? '已结清' : '待还款' }}</span>
                                    </div>
                                    <div class="mini-info-item">
                                        <span class="label">客户 ID:</span>
                                        <span class="value">{{ item.userId }}</span>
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
import { Search, Refresh } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import { ElMessage } from "element-plus";

const currentUser = sessionStorage.getItem("currentUser") || 'null';
const data = reactive({
    user: JSON.parse(sessionStorage.getItem("code_" + currentUser) || '{}'),
    projectId: null,
    pageNum: 1,
    pageSize: 100, // 分列展示，前端过滤
    total: 0,
    tableData: [],
    loading: false
});

// 过滤常规合同 (isDefault 不含 mini 标记 2)
const regularContracts = computed(() => {
    return data.tableData.filter(item => (item.isDefault & 2) === 0);
});

// 过滤借贷合同 (isDefault 包含 mini 标记 2)
const miniContracts = computed(() => {
    return data.tableData.filter(item => (item.isDefault & 2) === 2);
});

const getStatusType = (status) => {
    switch (status) {
        case '待放款': return 'warning';
        case '已生效': return 'primary';
        case '已结清': return 'success';
        default: return 'info';
    }
};

// 加载合同记录数据
const load = () => {
    data.loading = true;
    request.get('/contract/selectPage', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            projectId: data.projectId,
            workerId: data.user.workerId
        }
    }).then(res => {
        if (res.code === '200') {
            data.tableData = res.data.list;
            data.total = res.data.total;
        } else {
            ElMessage.error(res.msg || '获取合同记录失败');
        }
    }).finally(() => {
        data.loading = false;
    });
};

// 重置查询条件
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

.list-container {
    min-height: 400px;
}

.contract-card {
    margin-bottom: 20px;
    border-radius: 12px;
    border: none;
    box-shadow: 0 4px 16px rgba(0,0,0,0.05);
    transition: all 0.3s;
}

.contract-card:hover {
    transform: translateY(-5px);
    box-shadow: 0 8px 24px rgba(0,0,0,0.1) !important;
}

.mini-account-card {
    border-top: 3px solid #e6a23c;
}

.mini-header {
    padding: 12px 15px;
    border-bottom: 1px solid #f0f2f5;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.mini-id {
    font-size: 13px;
    color: #909399;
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

.mini-info-item .small-price {
    font-size: 16px !important;
}

.contract-body {
    padding: 5px;
}

.main-info {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 20px;
}

.project-tag {
    background: #f0f7ff;
    color: #409eff;
    padding: 4px 12px;
    border-radius: 20px;
    font-size: 13px;
    font-weight: 600;
}

.user-id {
    font-size: 14px;
    color: #909399;
    flex: 1;
}

.progress-section {
    margin-bottom: 20px;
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

.info-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 10px;
    background: #f9fafb;
    padding: 15px;
    border-radius: 8px;
}

.info-item .label {
    font-size: 12px;
    color: #909399;
    margin-bottom: 4px;
}

.info-item .value {
    font-size: 14px;
    color: #303133;
    font-weight: 600;
}

.info-item .price {
    color: #f56c6c;
    font-size: 15px;
}

.info-item .date {
    font-size: 12px;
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
