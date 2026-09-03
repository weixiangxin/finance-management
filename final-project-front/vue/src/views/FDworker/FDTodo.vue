<template>
    <div class="page-container">
        <!-- 搜索区域 -->
        <div class="search-card">
            <el-input clearable @clear="load" class="search-input" v-model="data.projectId" placeholder="项目编号查询" :prefix-icon="Search"></el-input>
            <el-button type="primary" @click="load" :icon="Search">查 询</el-button>
            <el-button @click="reset" :icon="Refresh">重 置</el-button>
        </div>

        <!-- 待放款列表 -->
        <div v-loading="data.loading" class="list-container">
            <el-empty v-if="regularTodos.length === 0 && miniTodos.length === 0" description="暂无待放款的合同" />
            
            <el-row :gutter="30">
                <!-- 左侧：常规租赁放款 (16/24) -->
                <el-col :span="16">
                    <div class="section-title" v-if="regularTodos.length > 0">
                        常规项目放款
                        <span class="title-count">({{ regularTodos.length }})</span>
                    </div>
                    <el-row :gutter="20">
                        <el-col :xs="24" :sm="12" :md="12" :lg="12" v-for="item in regularTodos" :key="item.contractId">
                            <el-card class="todo-card" shadow="hover">
                                <div class="card-header-info">
                                    <div class="project-tag">项目: {{ item.projectId }}</div>
                                    <div class="contract-id">合同 ID: {{ item.contractId }}</div>
                                    <el-tag type="warning" effect="dark" size="small">待放款</el-tag>
                                </div>

                                <div class="card-body">
                                    <div class="info-grid">
                                        <div class="info-item">
                                            <div class="label">客户 ID</div>
                                            <div class="value">{{ item.userId }}</div>
                                        </div>
                                        <div class="info-item">
                                            <div class="label">租赁期限</div>
                                            <div class="value">{{ item.term }}个月</div>
                                        </div>
                                        <div class="info-item">
                                            <div class="label">签订时间</div>
                                            <div class="value date">{{ item.time }}</div>
                                        </div>
                                    </div>

                                    <div class="amount-section">
                                        <div class="amount-label">建议月租金 / 放款参考</div>
                                        <div class="amount-value">
                                            <span class="currency">￥</span>
                                            <span class="money">{{ item.rent }}</span>
                                            <span class="unit">/月</span>
                                        </div>
                                        <div class="interest-tag">年利率: {{ (item.interest * 100).toFixed(2) }}%</div>
                                    </div>

                                    <div class="card-footer">
                                        <el-button type="primary" size="large" icon="Wallet" @click="disburse(item)" style="width: 100%">
                                            立即执行放款
                                        </el-button>
                                    </div>
                                </div>
                            </el-card>
                        </el-col>
                    </el-row>
                </el-col>

                <!-- 右侧：小额借贷放款 (8/24) -->
                <el-col :span="8">
                    <div class="section-title" v-if="miniTodos.length > 0">
                        借贷项目放款
                        <span class="title-count">({{ miniTodos.length }})</span>
                    </div>
                    <el-row :gutter="15">
                        <el-col :span="24" v-for="item in miniTodos" :key="item.contractId">
                            <el-card class="todo-card mini-todo-card" shadow="hover">
                                <div class="card-header-info">
                                    <div class="project-tag">借贷: {{ item.projectId }}</div>
                                    <div class="contract-id">ID: {{ item.contractId }}</div>
                                    <el-tag type="warning" effect="dark" size="small">待放款</el-tag>
                                </div>

                                <div class="card-body">
                                    <div class="info-grid">
                                        <div class="info-item">
                                            <div class="label">客户 ID</div>
                                            <div class="value">{{ item.userId }}</div>
                                        </div>
                                        <div class="info-item">
                                            <div class="label">租赁期限</div>
                                            <div class="value">{{ item.term }}次</div>
                                        </div>
                                        <div class="info-item">
                                            <div class="label">签订时间</div>
                                            <div class="value date">{{ item.time }}</div>
                                        </div>
                                    </div>

                                    <div class="amount-section">
                                        <div class="amount-label">放款金额</div>
                                        <div class="amount-value">
                                            <span class="currency">￥</span>
                                            <span class="money">{{ item.rent }}</span>
                                        </div>
                                        <div class="interest-tag">年利率: {{ (item.interest * 100).toFixed(2) }}%</div>
                                    </div>

                                    <div class="card-footer">
                                        <el-button type="warning" size="large" icon="Wallet" @click="disburse(item)" style="width: 100%">
                                            确认放款
                                        </el-button>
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
import { reactive, onMounted, computed, onUnmounted } from "vue";
import { Search, Refresh, Wallet } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import { ElMessage, ElMessageBox } from "element-plus";

const data = reactive({
    projectId: null,
    pageNum: 1,
    pageSize: 100, // 加载更多由前端过滤
    total: 0,
    tableData: [],
    loading: false
});

// 过滤常规放款 (isDefault 不包含 mini 标记 2)
const regularTodos = computed(() => {
    return data.tableData.filter(item => (item.isDefault & 2) === 0);
});

// 过滤借贷放款 (isDefault 包含 mini 标记 2)
const miniTodos = computed(() => {
    return data.tableData.filter(item => (item.isDefault & 2) === 2);
});

// 加载待放款合同数据
const load = () => {
    data.loading = true;
    request.get('/contract/selectPage', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            projectId: data.projectId,
            status: '待放款'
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

// 放款操作
const disburse = (row) => {
    ElMessageBox.confirm(
        `确认对合同 [${row.contractId}] 进行放款操作吗？放款后合同将正式生效。`,
        '放款资金确认',
        {
            confirmButtonText: '确认放款',
            cancelButtonText: '取消',
            type: 'info',
        }
    ).then(() => {
        request.put('/contract/update', {
            contractId: row.contractId,
            status: '已生效'
        }).then(res => {
            if (res.code === '200') {
                ElMessage.success('放款成功，合同已生效并进入还款期');
                load();
                window.dispatchEvent(new CustomEvent("refreshFDTodo"));
            } else {
                ElMessage.error(res.msg || '放款失败');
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
    window.addEventListener("refreshFDTodo", load);
});

onUnmounted(() => {
    window.removeEventListener("refreshFDTodo", load);
});
</script>

<style scoped>
.page-container {
    padding: 10px;
}

.section-title {
    font-size: 18px;
    font-weight: 700;
    color: #e6a23c;
    margin-bottom: 15px;
    padding-left: 10px;
    border-left: 4px solid #e6a23c;
    display: flex;
    align-items: center;
}

.title-count {
    font-size: 14px;
    margin-left: 8px;
    opacity: 0.8;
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

.todo-card {
    margin-bottom: 20px;
    border-radius: 12px;
    border: none;
    transition: all 0.3s;
}

.todo-card:hover {
    transform: translateY(-5px);
    box-shadow: 0 12px 24px rgba(0,0,0,0.1) !important;
}

.mini-todo-card {
    border-top: 3px solid #e6a23c;
}

.card-header-info {
    padding: 15px 20px;
    display: flex;
    align-items: center;
    gap: 12px;
    border-bottom: 1px solid #f0f2f5;
}

.project-tag {
    background: #f0f7ff;
    color: #409eff;
    padding: 2px 10px;
    border-radius: 4px;
    font-size: 12px;
    font-weight: 600;
}

.contract-id {
    font-size: 13px;
    color: #909399;
    flex: 1;
}

.card-body {
    padding: 20px;
}

.info-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 15px;
    margin-bottom: 20px;
}

.info-item .label {
    font-size: 12px;
    color: #909399;
    margin-bottom: 5px;
}

.info-item .value {
    font-size: 14px;
    color: #303133;
    font-weight: 600;
}

.info-item .date {
    font-size: 12px;
}

.amount-section {
    background: #fdf6ec;
    border: 1px solid #faecd8;
    padding: 20px;
    border-radius: 8px;
    text-align: center;
    margin-bottom: 20px;
}

.amount-label {
    font-size: 12px;
    color: #e6a23c;
    margin-bottom: 10px;
}

.amount-value {
    color: #e6a23c;
    margin-bottom: 10px;
}

.currency {
    font-size: 16px;
    font-weight: 700;
}

.money {
    font-size: 28px;
    font-weight: 800;
    margin: 0 4px;
}

.unit {
    font-size: 14px;
}

.interest-tag {
    display: inline-block;
    font-size: 11px;
    background: #fff;
    padding: 2px 8px;
    border-radius: 10px;
    color: #e6a23c;
    border: 1px solid #faecd8;
}

.card-footer {
    margin-top: 10px;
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
