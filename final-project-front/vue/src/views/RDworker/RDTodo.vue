<template>
    <div class="page-container">
        <!-- 搜索区域 -->
        <div class="search-card">
            <el-input clearable @clear="load" class="search-input" v-model="data.projectId" placeholder="项目编号查询" :prefix-icon="Search"></el-input>
            <el-input clearable @clear="load" class="search-input" v-model="data.name" placeholder="项目名称查询" :prefix-icon="Search"></el-input>
            <el-button type="primary" @click="load" :icon="Search">查 询</el-button>
            <el-button @click="reset" :icon="Refresh">重 置</el-button>
        </div>

        <!-- 待审核项目列表 -->
        <div v-loading="data.loadingList" class="list-container">
            <el-empty v-if="data.tableData.length === 0" description="暂无待审核的项目申请" />
            
            <el-row :gutter="20">
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" v-for="item in data.tableData" :key="item.projectId">
                    <el-card class="todo-card" shadow="hover">
                        <template #header>
                            <div class="card-header">
                                <span class="project-name">{{ item.name }}</span>
                                <el-tag type="warning" effect="dark" size="small">待风险审核</el-tag>
                            </div>
                        </template>
                        
                        <div class="card-body">
                            <div class="info-item">
                                <span class="label">项目编号:</span>
                                <span class="value">{{ item.projectId }}</span>
                            </div>
                            <div class="info-item">
                                <span class="label">用户 ID:</span>
                                <span class="value">{{ item.userId }}</span>
                            </div>
                            <div class="info-item">
                                <span class="label">资产价格:</span>
                                <span class="value price">￥{{ item.price }}</span>
                            </div>
                            <div class="info-item">
                                <span class="label">租赁期限:</span>
                                <span class="value">{{ item.term }}个月</span>
                            </div>
                            <div class="info-item">
                                <span class="label">申请日期:</span>
                                <span class="value">{{ item.date }}</span>
                            </div>
                        </div>

                        <div class="card-footer">
                            <el-button type="primary" icon="Stamp" @click="approve(item)" style="width: 100%">
                                进入风险评估
                            </el-button>
                        </div>
                    </el-card>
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

        <!-- 审核评估对话框 -->
        <el-dialog title="智能风险审核" v-model="data.formVisible" width="550px" destroy-on-close border-radius="12px">
            <div class="audit-dialog-content">
                <!-- GNN 评估区域 -->
                <div class="gnn-predict-box" :class="{ 'is-loading': data.loading }">
                    <div class="gnn-header">
                        <el-icon class="gnn-icon"><Cpu /></el-icon>
                        <span class="gnn-title">GNN 深度学习信用评估系统</span>
                        <el-tag size="small" type="primary" effect="plain" v-if="data.form.finalScore">已出分</el-tag>
                    </div>
                    
                    <div v-if="data.loading" class="predict-loading">
                        <div class="loading-text">GNN 深度学习模型正在运算中...</div>
                        <div class="loading-desc">正在提取节点特征并聚合邻居信用数据...</div>
                        <el-progress :percentage="data.progress" :stroke-width="12" striped striped-flow color="#409EFF" />
                    </div>

                    <div v-else-if="data.form.finalScore" class="predict-result">
                        <div class="result-main">
                            <div class="score-display">
                                <div class="result-label">最终综合风险评分</div>
                                <div class="result-value" :class="data.form.finalScore >= 60 ? 'safe' : 'risk'">
                                    {{ data.form.finalScore }}
                                </div>
                            </div>
                            <div class="score-tag">
                                <el-tag :type="data.form.finalScore >= 60 ? 'success' : 'danger'" effect="dark">
                                    {{ data.form.finalScore >= 60 ? '建议通过' : '高风险建议驳回' }}
                                </el-tag>
                            </div>
                        </div>
                    </div>

                    <div v-else class="predict-empty">
                        <el-button type="primary" size="large" @click="evaluate" icon="DataAnalysis" style="width: 100%">
                            启动 GNN 风险评估引擎
                        </el-button>
                    </div>
                </div>

                <el-divider>客户及项目档案</el-divider>

                <el-form :model="data.form" label-width="100px" label-position="left">
                    <el-row :gutter="20">
                        <el-col :span="12">
                            <el-form-item label="项目编号">
                                <span class="form-value">{{ data.form.projectId }}</span>
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="公司类型">
                                <el-tag size="small" type="info">{{ data.form.type }}</el-tag>
                            </el-form-item>
                        </el-col>
                    </el-row>
                    
                    <el-form-item label="流动资金">
                        <span class="form-value money">￥{{ data.form.money }}</span>
                    </el-form-item>

                    <el-form-item label="历史信用分">
                        <el-rate v-model="data.historyRate" disabled text-color="#ff9900" />
                        <span style="margin-left: 10px; color: #909399;">({{ data.form.defaultsScore }}分)</span>
                    </el-form-item>
                </el-form>
            </div>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="data.formVisible = false">取 消</el-button>
                    <el-button type="danger" @click="submitReject" v-if="data.form.finalScore && data.form.finalScore < 60">直接驳回</el-button>
                    <el-button type="primary" @click="submitApprove" :disabled="!data.form.finalScore || data.form.finalScore < 60">核准通过</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted, onUnmounted } from "vue";
import { Search, Refresh, Stamp, Cpu, DataAnalysis } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import { ElMessage } from "element-plus";

const currentUser = sessionStorage.getItem("currentUser") || 'null';

const data = reactive({
    user: JSON.parse(sessionStorage.getItem("code_" + currentUser) || '{}'),
    projectId: null,
    name: null,
    workerId: JSON.parse(sessionStorage.getItem("code_" + currentUser) || '{}').workerId || '',
    pageNum: 1,
    pageSize: 8,
    total: 0,
    tableData: [],
    formVisible: false,
    form: {},
    loading: false, // 控制评估加载
    loadingList: false, // 控制列表加载
    progress: 0,
});

const historyRate = computed(() => {
    return (data.form.defaultsScore / 20) || 0;
});

// 加载项目数据
const load = () => {
    data.loadingList = true;
    request.get('/worker/selectProjectPage', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            projectId: data.projectId,
            name: data.name,
            status: '待审核'
        }
    }).then(res => {
        if (res.code === '200') {
            data.tableData = res.data.list;
            data.total = res.data.total;
        } else {
            ElMessage.error(res.msg);
        }
    }).finally(() => {
        data.loadingList = false;
    });
};

const approve = (row) => {
    request.get('/worker/selectUserById/' + row.userId).then(res => {
        if (res.code === '200') {
            data.form = JSON.parse(JSON.stringify(row));
            data.form.type = res.data.type;
            data.form.money = res.data.money;
            data.form.defaultsScore = res.data.defaultsScore;
            data.form.finalScore = null;
            data.formVisible = true;
        } else {
            ElMessage.error(res.msg || '获取用户信息失败');
        }
    });
};

const evaluate = () => {
    if (!data.form.userId) return;
    data.loading = true;
    data.progress = 0;
    
    const timer = setInterval(() => {
        if (data.progress < 90) {
            data.progress += Math.floor(Math.random() * 10) + 5;
        }
    }, 200);

    request.get('/score/evaluate/' + data.form.userId).then(res => {
        if (res.code === '200') {
            data.progress = 100;
            setTimeout(() => {
                data.form.finalScore = res.data.toFixed(2);
                ElMessage.success('风险评估完成');
                data.loading = false;
                clearInterval(timer);
            }, 500);
        } else {
            ElMessage.error(res.msg || '评分失败');
            data.loading = false;
            clearInterval(timer);
        }
    }).catch(() => {
        data.loading = false;
        clearInterval(timer);
    });
};

const submitApprove = () => {
    if (!data.form.finalScore || data.form.finalScore < 60) {
        ElMessage.warning('风险评分不达标，建议驳回或重新评估');
        return;
    }
    request.put('/project/approve', { 
        projectId: data.form.projectId
    }).then(res => {
        if (res.code === '200') {
            ElMessage.success('风险核准成功');
            data.formVisible = false;
            load();
            window.dispatchEvent(new CustomEvent("refreshRDTodo"));
        } else {
            ElMessage.error(res.msg || '审核操作失败');
        }
    });
};

const submitReject = () => {
    request.put('/project/reject', {
        projectId: data.form.projectId
    }).then(res => {
        if (res.code === '200') {
            ElMessage.success('项目已驳回');
            data.formVisible = false;
            load();
            window.dispatchEvent(new CustomEvent("refreshRDTodo"));
        } else {
            ElMessage.error(res.msg || '驳回操作失败');
        }
    });
};

const reset = () => {
    data.projectId = null;
    data.name = null;
    load();
};

const handleRefreshRDTodo = () => {
    load();
};

onMounted(() => {
    load();
    window.addEventListener("refreshRDTodo", handleRefreshRDTodo);
});

onUnmounted(() => {
    window.removeEventListener("refreshRDTodo", handleRefreshRDTodo);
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
    width: 220px;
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

.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.project-name {
    font-size: 16px;
    font-weight: 700;
    color: #303133;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    max-width: 160px;
}

.card-body {
    padding: 10px 0;
}

.info-item {
    display: flex;
    justify-content: space-between;
    margin-bottom: 12px;
    font-size: 14px;
}

.info-item .label {
    color: #909399;
}

.info-item .value {
    font-weight: 600;
    color: #303133;
}

.info-item .price {
    color: #f56c6c;
    font-size: 16px;
}

.card-footer {
    border-top: 1px dashed #ebeef5;
    padding-top: 15px;
    margin-top: 5px;
}

.gnn-predict-box {
    background: #f0f7ff;
    border: 1px solid #d9ecff;
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 20px;
    transition: all 0.3s;
}

.gnn-predict-box.is-loading {
    background: #fdf6ec;
    border-color: #faecd8;
}

.gnn-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 15px;
}

.gnn-icon {
    font-size: 20px;
    color: #409eff;
}

.gnn-title {
    font-weight: 700;
    color: #409eff;
    flex: 1;
}

.predict-loading .loading-text {
    font-size: 14px;
    color: #409eff;
    font-weight: 600;
    margin-bottom: 5px;
}

.predict-loading .loading-desc {
    font-size: 12px;
    color: #909399;
    margin-bottom: 12px;
}

.predict-result .result-main {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.result-label {
    font-size: 12px;
    color: #909399;
    margin-bottom: 5px;
}

.result-value {
    font-size: 32px;
    font-weight: 800;
}

.result-value.safe {
    color: #67c23a;
}

.result-value.risk {
    color: #f56c6c;
}

.form-value {
    font-weight: 600;
    color: #303133;
}

.form-value.money {
    color: #f56c6c;
}

.pagination-container {
    margin-top: 30px;
    display: flex;
    justify-content: center;
    background: #fff;
    padding: 15px;
    border-radius: 8px;
}

:deep(.el-dialog) {
    border-radius: 12px;
}

:deep(.el-dialog__header) {
    padding: 20px;
    border-bottom: 1px solid #f0f2f5;
    margin-right: 0;
}

:deep(.el-dialog__title) {
    font-weight: 700;
}
</style>