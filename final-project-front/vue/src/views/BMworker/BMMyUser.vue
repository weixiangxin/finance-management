<template>
    <div class="page-container">
        <!-- 搜索区域 -->
        <div class="search-card">
            <el-input clearable @clear="load" class="search-input" v-model="data.userId" placeholder="用户 ID 查询" :prefix-icon="Search"></el-input>
            <el-button type="primary" @click="load" :icon="Search">查 询</el-button>
            <el-button @click="reset" :icon="Refresh">重 置</el-button>
        </div>

        <!-- 客户列表网格 -->
        <div v-loading="data.loading" class="list-container">
            <el-empty v-if="data.tableData.length === 0" description="暂无关联客户数据" />
            
            <el-row :gutter="20">
                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" v-for="item in data.tableData" :key="item.userId">
                    <el-card class="user-card" shadow="hover">
                        <div class="user-header">
                            <el-avatar :size="64" :src="item.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" class="user-avatar" />
                            <div class="user-basic">
                                <div class="user-name">{{ item.name }}</div>
                                <div class="user-id">ID: {{ item.userId }}</div>
                                <el-tag size="small" type="info" class="type-tag">{{ item.type || '普通用户' }}</el-tag>
                            </div>
                        </div>

                        <div class="user-stats">
                            <div class="stat-item">
                                <div class="stat-label">流动资金</div>
                                <div class="stat-value money">￥{{ item.money }}</div>
                            </div>
                            <div class="stat-item">
                                <div class="stat-label">信用评分</div>
                                <div class="stat-value" :class="item.score >= 60 ? 'success' : 'danger'">{{ item.score }}</div>
                            </div>
                            <div class="stat-item">
                                <div class="stat-label">违约得分</div>
                                <div class="stat-value" :class="item.defaultsScore >= 80 ? 'primary' : 'danger'">{{ item.defaultsScore }}</div>
                            </div>
                        </div>

                        <div class="user-contact">
                            <div class="contact-item">
                                <el-icon><Phone /></el-icon>
                                <span>{{ item.phone }}</span>
                            </div>
                        </div>

                        <div class="user-footer">
                            <el-button type="primary" plain @click="viewDetails(item)" style="width: 100%">查看详细档案</el-button>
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

        <!-- 详情对话框 -->
        <el-dialog title="客户详细档案" v-model="data.detailsVisible" width="500px" destroy-on-close border-radius="12px">
            <div class="details-content">
                <div class="detail-header">
                    <el-avatar :size="80" :src="data.currentUser.avatar" />
                    <h3 style="margin: 10px 0 5px">{{ data.currentUser.name }}</h3>
                    <p style="color: #909399; margin: 0">客户 ID: {{ data.currentUser.userId }}</p>
                </div>
                
                <el-divider />
                
                <el-descriptions :column="1" border>
                    <el-descriptions-item label="联系电话">
                        <el-icon style="margin-right: 4px"><Phone /></el-icon>{{ data.currentUser.phone }}
                    </el-descriptions-item>
                    <el-descriptions-item label="公司/类型">
                        <el-icon style="margin-right: 4px"><OfficeBuilding /></el-icon>{{ data.currentUser.type }}
                    </el-descriptions-item>
                    <el-descriptions-item label="流动资金">
                        <span style="color: #f56c6c; font-weight: bold">￥{{ data.currentUser.money }}</span>
                    </el-descriptions-item>
                    <el-descriptions-item label="信用评分">
                        <el-rate v-model="currentUserScore" disabled text-color="#ff9900" score-template="{value}" />
                        <span style="margin-left: 10px">{{ data.currentUser.score }} 分</span>
                    </el-descriptions-item>
                    <el-descriptions-item label="违约得分">
                        <el-tag :type="data.currentUser.defaultsScore >= 80 ? 'success' : 'danger'">
                            {{ data.currentUser.defaultsScore }} 分
                        </el-tag>
                    </el-descriptions-item>
                    <el-descriptions-item label="附件信息">
                        <el-link type="primary" :href="data.currentUser.attach" target="_blank" v-if="data.currentUser.attach" icon="Link">
                            查看证明附件
                        </el-link>
                        <span v-else style="color: #c0c4cc">暂无附件</span>
                    </el-descriptions-item>
                </el-descriptions>
            </div>
            <template #footer>
                <el-button @click="data.detailsVisible = false" style="width: 100%">关 闭</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { reactive, onMounted, computed } from "vue";
import { Search, Refresh, Phone, OfficeBuilding, Link } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import { ElMessage } from "element-plus";

const currentUser = sessionStorage.getItem("currentUser") || 'null';
const worker = JSON.parse(sessionStorage.getItem("code_" + currentUser) || '{}');

const data = reactive({
    userId: null,
    pageNum: 1,
    pageSize: 8,
    total: 0,
    tableData: [],
    detailsVisible: false,
    currentUser: {},
    loading: false
});

const currentUserScore = computed(() => {
    return (data.currentUser.score / 20) || 0;
});

// 加载与当前业务员相关的用户信息
const load = () => {
    if (!worker.workerId) return;
    data.loading = true;
    request.get('/worker/selectUserByWorkerId/' + worker.workerId, {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            userId: data.userId
        }
    }).then(res => {
        if (res.code === '200') {
            data.tableData = res.data.list;
            data.total = res.data.total;
        } else {
            ElMessage.error(res.msg || '获取用户列表失败');
        }
    }).finally(() => {
        data.loading = false;
    });
};

const viewDetails = (row) => {
    data.currentUser = row;
    data.detailsVisible = true;
};

const reset = () => {
    data.userId = null;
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

.user-card {
    margin-bottom: 20px;
    border-radius: 12px;
    border: none;
    transition: all 0.3s;
    overflow: hidden;
}

.user-card:hover {
    transform: translateY(-5px);
    box-shadow: 0 12px 24px rgba(0,0,0,0.1) !important;
}

.user-header {
    display: flex;
    align-items: center;
    gap: 15px;
    margin-bottom: 20px;
}

.user-basic {
    flex: 1;
}

.user-name {
    font-size: 18px;
    font-weight: 700;
    color: #303133;
    margin-bottom: 4px;
}

.user-id {
    font-size: 13px;
    color: #909399;
    margin-bottom: 6px;
}

.type-tag {
    border-radius: 4px;
}

.user-stats {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 10px;
    background: #f8fafc;
    padding: 12px;
    border-radius: 8px;
    margin-bottom: 15px;
}

.stat-item {
    text-align: center;
}

.stat-label {
    font-size: 11px;
    color: #909399;
    margin-bottom: 4px;
}

.stat-value {
    font-size: 14px;
    font-weight: 700;
}

.stat-value.money {
    color: #f56c6c;
}

.stat-value.success {
    color: #67c23a;
}

.stat-value.danger {
    color: #f56c6c;
}

.stat-value.primary {
    color: #409eff;
}

.user-contact {
    margin-bottom: 15px;
    padding: 0 5px;
}

.contact-item {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    color: #606266;
}

.user-footer {
    border-top: 1px dashed #ebeef5;
    padding-top: 15px;
}

.details-content {
    padding: 10px;
}

.detail-header {
    text-align: center;
    margin-bottom: 20px;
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
    overflow: hidden;
}

:deep(.el-dialog__header) {
    margin-right: 0;
    padding: 20px;
    border-bottom: 1px solid #f0f2f5;
}

:deep(.el-dialog__title) {
    font-weight: 700;
}
</style>
