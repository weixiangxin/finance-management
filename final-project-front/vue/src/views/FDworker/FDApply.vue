<template>
    <div class="page-container">
        <!-- 提示区域 -->
        <div class="alert-section">
            <el-alert 
                title="资金变更审核中心" 
                description="请严格审核用户提交的注册资金变更申请。查看证明附件（营业执照、验资报告等），确保数据的真实性与合规性。" 
                type="warning" 
                show-icon 
                :closable="false" 
            />
        </div>

        <!-- 申请列表网格 -->
        <div v-loading="data.loading" class="list-container">
            <div class="section-title" v-if="filteredTableData.length > 0">
                待审核申请列表
                <span class="title-count">({{ filteredTableData.length }})</span>
            </div>
            <el-empty v-if="filteredTableData.length === 0" description="暂无待审核的资金变更申请" />
            
            <el-row :gutter="20">
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" v-for="item in filteredTableData" :key="item.userId">
                    <el-card class="apply-card" shadow="hover">
                        <template #header>
                            <div class="card-header">
                                <span class="user-name">{{ item.name }}</span>
                                <el-tag 
                                    :type="parseApply(item.attach).status === '待审核' ? 'warning' : (parseApply(item.attach).status === '已拒绝' ? 'danger' : 'success')" 
                                    effect="dark" 
                                    size="small"
                                >
                                    {{ parseApply(item.attach).status }}
                                </el-tag>
                            </div>
                        </template>

                        <div class="card-body">
                            <div class="info-item">
                                <span class="label">用户 ID:</span>
                                <span class="value">{{ item.userId }}</span>
                            </div>
                            <div class="money-compare">
                                <div class="money-box current">
                                    <div class="box-label">当前资金</div>
                                    <div class="box-value">￥{{ item.money }}</div>
                                </div>
                                <div class="arrow-icon">
                                    <el-icon><Right /></el-icon>
                                </div>
                                <div class="money-box target">
                                    <div class="box-label">申请新资金</div>
                                    <div class="box-value">￥{{ parseApply(item.attach).newMoney }}</div>
                                </div>
                            </div>

                            <div class="time-info">
                                <el-icon><Clock /></el-icon>
                                <span>申请时间: {{ parseApply(item.attach).time }}</span>
                            </div>

                            <div class="attach-preview">
                                <el-button 
                                    type="primary" 
                                    plain 
                                    icon="Link" 
                                    size="small" 
                                    style="width: 100%"
                                    @click="openLink(parseApply(item.attach).attachUrl)"
                                >
                                    查看证明附件
                                </el-button>
                            </div>
                        </div>

                        <div class="card-footer" v-if="parseApply(item.attach).status === '待审核'">
                            <el-button-group class="action-group">
                                <el-button type="success" icon="Check" @click="handleAudit(item, '已通过')">通过</el-button>
                                <el-button type="danger" icon="Close" @click="handleReject(item)">拒绝</el-button>
                            </el-button-group>
                        </div>
                    </el-card>
                </el-col>
            </el-row>
        </div>

        <!-- 分页区域 -->
        <div class="pagination-container" v-if="filteredTableData.length > data.pageSize">
            <el-pagination
                v-model:current-page="data.pageNum"
                v-model:page-size="data.pageSize"
                layout="total, prev, pager, next"
                :total="filteredTableData.length"
                @current-change="load"
            />
        </div>

        <!-- 拒绝原因对话框 -->
        <el-dialog title="拒绝申请" v-model="data.rejectVisible" width="400px" border-radius="12px">
            <div class="dialog-content">
                <p style="margin-bottom: 15px; color: #606266;">请填写拒绝该申请的具体原因：</p>
                <el-input 
                    type="textarea" 
                    v-model="data.rejectReason" 
                    placeholder="例如：证明附件模糊、资金数额不符等" 
                    :rows="4"
                    resize="none"
                ></el-input>
            </div>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="data.rejectVisible = false">取 消</el-button>
                    <el-button type="primary" @click="submitReject">提交处理</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { reactive, onMounted, computed } from "vue";
import request from "@/utils/request.js";
import { ElMessage, ElMessageBox } from "element-plus";
import { Right, Clock, Link, Check, Close } from "@element-plus/icons-vue";

const data = reactive({
    pageNum: 1,
    pageSize: 100,
    total: 0,
    tableData: [],
    rejectVisible: false,
    rejectReason: '',
    currentUserId: null,
    loading: false
});

const parseApply = (attach) => {
    try {
        return JSON.parse(attach) || {};
    } catch (e) {
        return {};
    }
};

// 过滤仅显示“待审核”状态的申请
const filteredTableData = computed(() => {
    return data.tableData.filter(item => {
        const applyInfo = parseApply(item.attach);
        return applyInfo.status === '待审核';
    });
});

const load = () => {
    data.loading = true;
    request.get('/user/selectApplyUserPage', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize
        }
    }).then(res => {
        if (res.code === '200') {
            data.tableData = res.data.list;
            data.total = res.data.total;
        } else {
            ElMessage.error(res.msg);
        }
    }).finally(() => {
        data.loading = false;
    });
};

const openLink = (url) => {
    if (url) window.open(url, '_blank');
    else ElMessage.warning('未找到有效附件链接');
};

const handleAudit = (row, status) => {
    ElMessageBox.confirm(`确定要通过用户 [${row.name}] 的资金变更申请吗？通过后用户资金将立即更新。`, '审核通过确认', {
        confirmButtonText: '确认通过',
        cancelButtonText: '取消',
        type: 'success'
    }).then(() => {
        request.put('/user/auditApply', {
            userId: row.userId,
            status: status
        }).then(res => {
            if (res.code === '200') {
                ElMessage.success('审核已通过，用户资金已更新');
                load();
                window.dispatchEvent(new CustomEvent("refreshTodo"));
            } else {
                ElMessage.error(res.msg);
            }
        });
    }).catch(() => {});
};

const handleReject = (row) => {
    data.currentUserId = row.userId;
    data.rejectReason = '';
    data.rejectVisible = true;
};

const submitReject = () => {
    if (!data.rejectReason) {
        ElMessage.warning('请输入拒绝原因');
        return;
    }
    request.put('/user/auditApply', {
        userId: data.currentUserId,
        status: '已拒绝',
        reason: data.rejectReason
    }).then(res => {
        if (res.code === '200') {
            ElMessage.success('申请已拒绝');
            data.rejectVisible = false;
            load();
            window.dispatchEvent(new CustomEvent("refreshTodo"));
        } else {
            ElMessage.error(res.msg);
        }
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
    margin-bottom: 25px;
}

.list-container {
    margin-top: 20px;
}

.section-title {
    font-size: 18px;
    font-weight: 700;
    color: #409eff;
    margin-bottom: 20px;
    padding-left: 10px;
    border-left: 4px solid #409eff;
    display: flex;
    align-items: center;
}

.title-count {
    font-size: 14px;
    margin-left: 8px;
    opacity: 0.8;
}

.apply-card {
    margin-bottom: 20px;
    border-radius: 12px;
    border: none;
    transition: all 0.3s;
}

.apply-card:hover {
    transform: translateY(-5px);
    box-shadow: 0 12px 24px rgba(0,0,0,0.1) !important;
}

.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.user-name {
    font-size: 16px;
    font-weight: 700;
    color: #303133;
}

.card-body {
    padding: 5px 0;
}

.info-item {
    font-size: 13px;
    color: #909399;
    margin-bottom: 15px;
}

.info-item .value {
    color: #606266;
    margin-left: 8px;
}

.money-compare {
    display: flex;
    align-items: center;
    background: #f8fafc;
    padding: 15px;
    border-radius: 8px;
    margin-bottom: 15px;
}

.money-box {
    flex: 1;
    text-align: center;
}

.box-label {
    font-size: 11px;
    color: #909399;
    margin-bottom: 4px;
}

.box-value {
    font-size: 14px;
    font-weight: 700;
}

.current .box-value {
    color: #606266;
}

.target .box-value {
    color: #409eff;
}

.arrow-icon {
    padding: 0 10px;
    color: #dcdfe6;
}

.time-info {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    color: #909399;
    margin-bottom: 15px;
}

.card-footer {
    border-top: 1px dashed #ebeef5;
    padding-top: 15px;
    margin-top: 5px;
}

.action-group {
    width: 100%;
    display: flex;
}

.action-group .el-button {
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

:deep(.el-dialog) {
    border-radius: 12px;
}

:deep(.el-dialog__header) {
    border-bottom: 1px solid #f0f2f5;
    margin-right: 0;
    padding: 20px;
}

:deep(.el-dialog__title) {
    font-weight: 700;
}
</style>
