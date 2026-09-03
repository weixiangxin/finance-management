<template>
    <div class="page-container">
        <!-- 搜索区域 -->
        <div class="search-card">
            <el-input clearable @clear="load" class="search-input" v-model="data.projectId" placeholder="项目编号查询" :prefix-icon="Search"></el-input>
            <el-input clearable @clear="load" class="search-input" v-model="data.name" placeholder="项目名称查询" :prefix-icon="Search"></el-input>
            <el-button type="primary" @click="load" :icon="Search">查 询</el-button>
            <el-button @click="reset" :icon="Refresh">重 置</el-button>
            <el-button type="warning" plain icon="Money" @click="data.miniProjectVisible = true">
                小额借贷审核
                <el-badge v-if="pendingMiniCount > 0" :value="pendingMiniCount" :max="99" class="btn-badge" />
            </el-button>
        </div>

        <!-- 小额借贷审核弹窗 -->
        <el-dialog title="小额借贷审核" v-model="data.miniProjectVisible" width="800px">
            <el-table :data="data.miniProjectList" stripe style="width: 100%">
                <el-table-column prop="miniprojectId" label="编号" width="80" />
                <el-table-column prop="contractId" label="所属合同" width="100" />
                <el-table-column prop="userId" label="用户ID" width="100" />
                <el-table-column prop="reason" label="借贷原因" width="120">
                    <template #default="scope">
                        <el-tag :type="scope.row.reason === '维修设备' ? 'info' : 'warning'">{{ scope.row.reason }}</el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="rent" label="借贷金额" width="100">
                    <template #default="scope">
                        <span style="color: #f56c6c; font-weight: bold">￥{{ scope.row.rent }}</span>
                    </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                    <template #default="scope">
                        <el-tag :type="scope.row.status === '待审核' ? 'warning' : scope.row.status === '已通过' ? 'success' : 'danger'">
                            {{ scope.row.status }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="date" label="申请日期" width="160" />
                <el-table-column label="操作">
                    <template #default="scope">
                        <div v-if="scope.row.status === '待审核'">
                            <el-button type="success" size="small" @click="auditMiniProject(scope.row, '已通过')">通过</el-button>
                            <el-button type="danger" size="small" @click="auditMiniProject(scope.row, '已驳回')">驳回</el-button>
                        </div>
                        <span v-else>已处理</span>
                    </template>
                </el-table-column>
            </el-table>
        </el-dialog>

        <!-- 待办项目列表 -->
        <div v-loading="data.loadingList" class="list-container">
            <el-empty v-if="data.tableData.length === 0" description="暂无待签订合同的项目" />
            
            <el-row :gutter="20">
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" v-for="item in data.tableData" :key="item.projectId">
                    <el-card class="todo-card" shadow="hover">
                        <template #header>
                            <div class="card-header">
                                <span class="project-name">{{ item.name }}</span>
                                <el-tag type="warning" effect="dark" size="small">待签订</el-tag>
                            </div>
                        </template>
                        
                        <div class="card-body">
                            <div class="info-item">
                                <span class="label">项目编号:</span>
                                <span class="value">{{ item.projectId }}</span>
                            </div>
                            <div class="info-item">
                                <span class="label">客户 ID:</span>
                                <span class="value">{{ item.userId }}</span>
                            </div>
                            <div class="info-item">
                                <span class="label">项目总价:</span>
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
                            <el-button type="primary" plain icon="EditPen" @click="approve(item)" style="width: 100%">
                                立即签订合同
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

        <!-- 签订合同对话框 -->
        <el-dialog title="项目合同签订" v-model="data.formVisible" width="550px" destroy-on-close border-radius="12px">
            <div class="sign-dialog-content">
                <!-- AI 预测区域 -->
                <div class="ai-predict-box" :class="{ 'is-loading': data.loading }">
                    <div class="ai-header">
                        <el-icon class="ai-icon"><Cpu /></el-icon>
                        <span class="ai-title">AI 租金智能评估系统</span>
                        <el-tag size="small" type="success" effect="plain" v-if="data.form.predictedRent">已评估</el-tag>
                    </div>
                    
                    <div v-if="data.loading" class="predict-loading">
                        <div class="loading-text">LSTM 时间序列预测模型计算中...</div>
                        <el-progress :percentage="data.progress" :stroke-width="12" striped striped-flow color="#67C23A" />
                    </div>

                    <div v-else-if="data.form.predictedRent" class="predict-result">
                        <div class="result-label">建议月租金 (基准)</div>
                        <div class="result-value">￥{{ data.form.predictedRent }} <span class="unit">/月</span></div>
                        <div class="result-tips">已综合分析历史租赁周期与市场波动</div>
                    </div>

                    <div v-else class="predict-empty">
                        <el-button type="success" size="small" @click="predictRent" icon="DataAnalysis">启动 LSTM 租金评估</el-button>
                    </div>
                </div>

                <el-divider>合同核心参数</el-divider>

                <el-form :model="data.form" label-width="100px" label-position="left">
                    <el-row :gutter="20">
                        <el-col :span="12">
                            <el-form-item label="项目编号">
                                <el-input v-model="data.form.projectId" disabled></el-input>
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="设备状况">
                                <el-tag :type="data.form.condition === '良好' ? 'success' : 'warning'">{{ data.form.condition }}</el-tag>
                            </el-form-item>
                        </el-col>
                    </el-row>
                    
                    <el-form-item label="最终总价">
                        <el-input v-model="data.form.price">
                            <template #append>元</template>
                        </el-input>
                    </el-form-item>

                    <el-row :gutter="20">
                        <el-col :span="12">
                            <el-form-item label="租赁期限">
                                <el-input v-model="data.form.term" disabled>
                                    <template #append>月</template>
                                </el-input>
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="设备类型">
                                <el-input v-model="data.form.type" disabled></el-input>
                            </el-form-item>
                        </el-col>
                    </el-row>

                    <el-form-item label="签订日期">
                        <el-input v-model="data.form.date" disabled></el-input>
                    </el-form-item>
                </el-form>
            </div>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="data.formVisible = false">取 消</el-button>
                    <el-button type="primary" @click="submitSign" :loading="data.signing">确认签订并生成合同</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted, onUnmounted } from "vue";
import { Search, Refresh, EditPen, Cpu, DataAnalysis, Loading } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import { ElMessage } from "element-plus";

const currentUser = sessionStorage.getItem("currentUser") || 'null';

const data = reactive({
    user: JSON.parse(sessionStorage.getItem("code_" + currentUser) || '{}'),
    projectId: null,
    name: null,
    userId: null,
    pageNum: 1,
    pageSize: 8,
    total: 0,
    tableData: [],
    formVisible: false,
    form: {},
    loading: false, // 控制 AI 预测加载
    loadingList: false, // 控制列表加载
    signing: false, // 控制签订按钮加载
    progress: 0,
    miniProjectList: [], // 小额借贷申请列表
    miniProjectVisible: false, // 弹窗可见性
});

const pendingMiniCount = computed(() => {
    return data.miniProjectList.filter(item => item.status === '待审核').length;
});

// 加载项目数据
const load = () => {
    data.loadingList = true;
    request.get('/worker/selectProjectPage', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            workerId: data.user.workerId,
            status: '已审核',
            projectId: data.projectId,
            name: data.name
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

    // 加载小额借贷申请数据
    request.get('/miniProject/workerList/' + data.user.workerId).then(res => {
        if (res.code === '200') {
            data.miniProjectList = res.data;
        }
    });
};

const auditMiniProject = (row, status) => {
    request.put('/miniProject/audit', {
        miniprojectId: row.miniprojectId,
        status: status
    }).then(res => {
        if (res.code === '200') {
            ElMessage.success('操作成功');
            load();
            window.dispatchEvent(new CustomEvent("refreshBMTodo"));
        } else {
            ElMessage.error(res.msg || '操作失败');
        }
    });
};

const approve = (row) => {
    request.get('/equipment/selectById/' + row.equipmentId).then(res => {
        if (res.code === '200') {
            data.form = JSON.parse(JSON.stringify(row));
            data.form.condition = res.data.condition;
            data.form.type = res.data.type;
            data.form.predictedRent = null;
            data.formVisible = true;
        } else {
            ElMessage.error(res.msg || '获取设备信息失败');
        }
    });
};

const predictRent = () => {
    data.loading = true;
    data.progress = 0;
    
    const timer = setInterval(() => {
        if (data.progress < 90) {
            data.progress += Math.floor(Math.random() * 10) + 5;
        }
    }, 200);

    request.post('/lstm/predictRent', { projectId: data.form.projectId }).then(res => {
        if (res.code === '200') {
            data.progress = 100;
            setTimeout(() => {
                data.form.predictedRent = res.data.toFixed(2);
                ElMessage.success('AI 租金评估完成');
                data.loading = false;
                clearInterval(timer);
            }, 500);
        } else {
            ElMessage.error(res.msg || '评估失败');
            data.loading = false;
            clearInterval(timer);
        }
    }).catch(() => {
        data.loading = false;
        clearInterval(timer);
    });
};

const submitSign = () => {
    data.signing = true;
    request.put('/project/update', { 
        projectId: data.form.projectId, 
        status: '已签订',
        price: data.form.price,
        userId: data.form.userId,
        workerId: data.form.workerId
    }).then(res => {
        if (res.code === '200') {
            ElMessage.success('合同签订成功');
            data.formVisible = false;
            load();
            window.dispatchEvent(new CustomEvent("refreshBMTodo"));
        } else {
            ElMessage.error(res.msg || '状态更新失败');
        }
    }).finally(() => {
        data.signing = false;
    });
};

const reset = () => {
    data.projectId = null;
    data.name = null;
    load();
};

const handleRefreshBMTodo = () => {
    load();
};

onMounted(() => {
    load();
    window.addEventListener("refreshBMTodo", handleRefreshBMTodo);
});

onUnmounted(() => {
    window.removeEventListener("refreshBMTodo", handleRefreshBMTodo);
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

.btn-badge {
    margin-left: 5px;
}

:deep(.btn-badge .el-badge__content) {
    top: -2px;
}

.ai-predict-box {
    background: #f0f9eb;
    border: 1px solid #e1f3d8;
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 20px;
    transition: all 0.3s;
}

.ai-predict-box.is-loading {
    background: #fdf6ec;
    border-color: #faecd8;
}

.ai-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 15px;
}

.ai-icon {
    font-size: 20px;
    color: #67c23a;
}

.ai-title {
    font-weight: 700;
    color: #67c23a;
    flex: 1;
}

.predict-loading .loading-text {
    font-size: 13px;
    color: #e6a23c;
    margin-bottom: 10px;
}

.predict-result {
    text-align: center;
}

.result-label {
    font-size: 12px;
    color: #909399;
    margin-bottom: 5px;
}

.result-value {
    font-size: 28px;
    font-weight: 800;
    color: #67c23a;
}

.result-value .unit {
    font-size: 14px;
    font-weight: normal;
}

.result-tips {
    font-size: 11px;
    color: #c0c4cc;
    margin-top: 5px;
}

.predict-empty {
    text-align: center;
    padding: 10px 0;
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