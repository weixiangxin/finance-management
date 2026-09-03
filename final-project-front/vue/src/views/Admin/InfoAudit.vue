<template>
    <div class="page-container">
        <el-card class="audit-card">
            <template #header>
                <div class="card-header">
                    <el-icon><Stamp /></el-icon>
                    <span>个人信息修改审核</span>
                </div>
            </template>

            <el-tabs v-model="activeTab" class="audit-tabs">
                <el-tab-pane label="用户申请" name="user">
                    <el-table :data="userList" v-loading="loading" stripe>
                        <el-table-column label="申请人" width="200">
                            <template #default="scope">
                                <div class="user-cell">
                                    <el-avatar :size="32" :src="scope.row.avatar" icon="User" />
                                    <span class="name">{{ scope.row.name }}</span>
                                </div>
                            </template>
                        </el-table-column>
                        <el-table-column prop="userId" label="账号" width="120" />
                        <el-table-column label="修改详情">
                            <template #default="scope">
                                <el-popover placement="top-start" :width="300" trigger="hover">
                                    <template #reference>
                                        <el-button link type="primary">查看变动内容</el-button>
                                    </template>
                                    <div class="audit-info-box" v-if="scope.row.auditInfo">
                                        <div class="info-item" v-for="(val, key) in parseAuditInfo(scope.row.auditInfo)" :key="key">
                                            <span class="label">{{ formatKey(key) }}:</span>
                                            <span class="value">{{ val }}</span>
                                        </div>
                                    </div>
                                </el-popover>
                            </template>
                        </el-table-column>
                        <el-table-column prop="status" label="状态" width="100">
                            <template #default="scope">
                                <el-tag :type="scope.row.status === '待审核' ? 'warning' : 'info'">{{ scope.row.status }}</el-tag>
                            </template>
                        </el-table-column>
                        <el-table-column label="操作" width="180" fixed="right">
                            <template #default="scope">
                                <div v-if="scope.row.status === '待审核'">
                                    <el-button type="success" size="small" @click="handleAudit('user', scope.row, '已通过')">通过</el-button>
                                    <el-button type="danger" size="small" @click="handleAudit('user', scope.row, '已驳回')">驳回</el-button>
                                </div>
                                <span v-else class="done-text">已处理</span>
                            </template>
                        </el-table-column>
                    </el-table>
                </el-tab-pane>

                <el-tab-pane label="工作人员申请" name="worker">
                    <el-table :data="workerList" v-loading="loading" stripe>
                        <el-table-column label="申请人" width="200">
                            <template #default="scope">
                                <div class="user-cell">
                                    <el-avatar :size="32" :src="scope.row.avatar" icon="User" />
                                    <span class="name">{{ scope.row.name }}</span>
                                </div>
                            </template>
                        </el-table-column>
                        <el-table-column prop="workerId" label="账号" width="120" />
                        <el-table-column label="修改详情">
                            <template #default="scope">
                                <el-popover placement="top-start" :width="300" trigger="hover">
                                    <template #reference>
                                        <el-button link type="primary">查看变动内容</el-button>
                                    </template>
                                    <div class="audit-info-box" v-if="scope.row.auditInfo">
                                        <div class="info-item" v-for="(val, key) in parseAuditInfo(scope.row.auditInfo)" :key="key">
                                            <span class="label">{{ formatKey(key) }}:</span>
                                            <span class="value">{{ val }}</span>
                                        </div>
                                    </div>
                                </el-popover>
                            </template>
                        </el-table-column>
                        <el-table-column prop="status" label="状态" width="100">
                            <template #default="scope">
                                <el-tag :type="scope.row.status === '待审核' ? 'warning' : 'info'">{{ scope.row.status }}</el-tag>
                            </template>
                        </el-table-column>
                        <el-table-column label="操作" width="180" fixed="right">
                            <template #default="scope">
                                <div v-if="scope.row.status === '待审核'">
                                    <el-button type="success" size="small" @click="handleAudit('worker', scope.row, '已通过')">通过</el-button>
                                    <el-button type="danger" size="small" @click="handleAudit('worker', scope.row, '已驳回')">驳回</el-button>
                                </div>
                                <span v-else class="done-text">已处理</span>
                            </template>
                        </el-table-column>
                    </el-table>
                </el-tab-pane>
            </el-tabs>
        </el-card>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { Stamp, User } from '@element-plus/icons-vue';
import request from '@/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus';

const activeTab = ref('user');
const loading = ref(false);
const userList = ref([]);
const workerList = ref([]);

const load = () => {
    loading.value = true;
    // 获取待审核用户
    const userPromise = request.get('/admin/selectUserPage', {
        params: { pageNum: 1, pageSize: 100, status: '待审核' }
    });
    // 获取待审核工作人员
    const workerPromise = request.get('/admin/selectWorkerPage', {
        params: { pageNum: 1, pageSize: 100, status: '待审核' }
    });

    Promise.all([userPromise, workerPromise]).then(results => {
        if (results[0].code === '200') userList.value = results[0].data.list;
        if (results[1].code === '200') workerList.value = results[1].data.list;
    }).finally(() => {
        loading.value = false;
    });
};

const parseAuditInfo = (info) => {
    try {
        return JSON.parse(info);
    } catch (e) {
        return {};
    }
};

const formatKey = (key) => {
    const map = {
        name: '姓名',
        phone: '电话',
        avatar: '头像',
        password: '密码',
        department: '部门'
    };
    return map[key] || key;
};

const handleAudit = (type, row, status) => {
    const actionText = status === '已通过' ? '通过' : '驳回';
    ElMessageBox.confirm(`确定要${actionText}该审核申请吗？`, '操作确认', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: status === '已通过' ? 'success' : 'warning'
    }).then(() => {
        const url = type === 'user' ? '/user/audit' : '/admin/audit';
        const auditData = {
            status: status,
            ...(type === 'user' ? { userId: row.userId } : { workerId: row.workerId }),
            ...parseAuditInfo(row.auditInfo)
        };

        request.put(url, auditData).then(res => {
            if (res.code === '200') {
                ElMessage.success('审核操作成功');
                load();
            } else {
                ElMessage.error(res.msg);
            }
        });
    }).catch(() => {});
};

onMounted(() => {
    load();
});
</script>

<style scoped>
.page-container {
    padding: 20px;
}

.audit-card {
    border-radius: 12px;
    box-shadow: 0 4px 16px rgba(0,0,0,0.05);
}

.card-header {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 18px;
    font-weight: 700;
}

.audit-tabs {
    margin-top: 10px;
}

.user-cell {
    display: flex;
    align-items: center;
    gap: 10px;
}

.user-cell .name {
    font-weight: 600;
}

.audit-info-box {
    padding: 5px;
}

.info-item {
    margin-bottom: 8px;
    font-size: 13px;
}

.info-item .label {
    color: #909399;
    margin-right: 8px;
}

.info-item .value {
    color: #303133;
    word-break: break-all;
}

.done-text {
    color: #c0c4cc;
    font-size: 13px;
}
</style>
