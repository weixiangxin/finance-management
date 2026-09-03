<template>
    <div class="page-container">
        <!-- 搜索区域 -->
        <div class="search-card">
            <el-input clearable @clear="load" class="search-input" v-model="data.projectId" placeholder="项目编号" :prefix-icon="Search"></el-input>
            <el-input clearable @clear="load" class="search-input" v-model="data.name" placeholder="项目名称" :prefix-icon="Search"></el-input>
            <el-button type="primary" @click="load" :icon="Search">查 询</el-button>
            <el-button @click="reset" :icon="Refresh">重 置</el-button>
        </div>

        <!-- 项目列表区域 -->
        <div v-loading="data.loading" class="list-container">
            <el-row :gutter="30">
                <!-- 左侧：常规项目 (16/24) -->
                <el-col :span="16">
                    <div class="section-title">常规项目</div>
                    <el-empty v-if="data.tableData.length === 0" description="暂无常规项目" />
                    <el-row :gutter="20">
                        <el-col :xs="24" :sm="12" :md="12" :lg="12" v-for="item in data.tableData" :key="item.projectId">
                            <el-card class="project-card" shadow="hover">
                                <template #header>
                                    <div class="card-header">
                                        <span class="project-name">{{ item.name }}</span>
                                        <el-tag :type="getStatusType(item.status)" effect="dark" size="small">
                                            {{ item.status }}
                                        </el-tag>
                                    </div>
                                </template>
                                
                                <div class="card-body">
                                    <div class="info-item">
                                        <span class="label">项目编号:</span>
                                        <span class="value">{{ item.projectId }}</span>
                                    </div>
                                    <div class="info-item">
                                        <span class="label">项目价格:</span>
                                        <span class="value price">￥{{ item.price }}</span>
                                    </div>
                                    <div class="info-item">
                                        <span class="label">租赁期限:</span>
                                        <span class="value">{{ item.term }}个月</span>
                                    </div>
                                    <div class="info-item">
                                        <span class="label">项目日期:</span>
                                        <span class="value">{{ item.date }}</span>
                                    </div>
                                    
                                    <div class="description-box" v-if="item.description">
                                        <div class="label">{{ item.status === '已驳回' ? '驳回原因:' : '项目备注:' }}</div>
                                        <div class="desc-content" :class="{ 'error-text': item.status === '已驳回' }">
                                            {{ item.description }}
                                        </div>
                                    </div>
                                </div>

                                <div class="card-footer" v-if="item.status === '已审核'">
                                    <el-button type="primary" plain size="small" @click="goToContract(item)">等待业务员处理</el-button>
                                </div>
                            </el-card>
                        </el-col>
                    </el-row>
                </el-col>

                <!-- 右侧：小额借贷 (8/24) -->
                <el-col :span="8" class="mini-column">
                    <div class="section-title">小额借贷项目</div>
                    <el-empty v-if="data.miniTableData.length === 0" description="暂无借贷项目" />
                    <el-row :gutter="15">
                        <el-col :span="24" v-for="item in data.miniTableData" :key="item.miniprojectId">
                            <el-card class="project-card mini-card" shadow="hover">
                                <template #header>
                                    <div class="card-header mini-header">
                                        <span class="project-name">{{ item.reason }}</span>
                                        <el-tag :type="getStatusType(item.status)" effect="plain" size="small">
                                            {{ item.status }}
                                        </el-tag>
                                    </div>
                                </template>
                                
                                <div class="card-body mini-body">
                                    <div class="info-item">
                                        <span class="label">金额:</span>
                                        <span class="value price small-price">￥{{ item.rent }}</span>
                                    </div>
                                    <div class="info-item">
                                        <span class="label">合同:</span>
                                        <span class="value">{{ item.contractId }}</span>
                                    </div>
                                    <div class="info-item">
                                        <span class="label">日期:</span>
                                        <span class="value small-date">{{ item.date }}</span>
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
import { reactive, onMounted } from "vue";
import { Search, Refresh } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import { ElMessage } from "element-plus";
import router from "@/router/index.js";

const currentUser = sessionStorage.getItem("currentUser") || 'null';

const data = reactive({
    user: JSON.parse(sessionStorage.getItem("code_" + currentUser) || '{}'),
    projectId: null,
    name: null,
    pageNum: 1,
    pageSize: 8, // 卡片布局每页多展示一点
    total: 0,
    tableData: [],
    miniTableData: [],
    loading: false
});

const getStatusType = (status) => {
    switch (status) {
        case '待审核': return 'warning';
        case '已审核': return 'primary';
        case '已签订': return 'success';
        case '已通过': return 'success';
        case '已驳回': return 'danger';
        default: return 'info';
    }
};

const goToContract = (item) => {
    // 假设跳转到合同签订页面
    ElMessage.info('正在跳转至合同签署页面...');
    // router.push({ path: '/user/signContract', query: { projectId: item.projectId } });
};

// 加载项目数据
const load = () => {
    data.loading = true;
    
    // 1. 加载常规项目
    const p1 = request.get('/user/selectProjectPage', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            userId: data.user.userId,
            projectId: data.projectId,
            name: data.name
        }
    });

    // 2. 加载小额借贷项目
    const p2 = request.get('/miniProject/userList/' + data.user.userId);

    Promise.all([p1, p2]).then(results => {
        const res1 = results[0];
        const res2 = results[1];

        if (res1.code === '200') {
            data.tableData = res1.data.list;
            data.total = res1.data.total;
        }

        if (res2.code === '200') {
            data.miniTableData = res2.data;
        }
    }).finally(() => {
        data.loading = false;
    });
};

// 重置查询条件
const reset = () => {
    data.projectId = null;
    data.name = null;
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
    flex-wrap: wrap;
    gap: 10px;
}

.search-input {
    width: 220px;
}

.list-container {
    min-height: 400px;
}

.project-card {
    margin-bottom: 20px;
    border-radius: 12px;
    transition: all 0.3s;
    border: 1px solid #ebeef5;
}

.project-card:hover {
    transform: translateY(-5px);
    box-shadow: 0 8px 24px rgba(0,0,0,0.1) !important;
}

.mini-card {
    border-top: 3px solid #e6a23c;
}

.mini-header {
    padding: 10px 15px !important;
}

.mini-body {
    padding: 10px 15px !important;
}

.small-price {
    font-size: 14px !important;
}

.small-date {
    font-size: 12px !important;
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
    padding: 5px 0;
}

.info-item {
    display: flex;
    justify-content: space-between;
    margin-bottom: 10px;
    font-size: 14px;
}

.label {
    color: #909399;
}

.value {
    color: #303133;
    font-weight: 500;
}

.price {
    color: #f56c6c;
    font-weight: 700;
    font-size: 16px;
}

.description-box {
    margin-top: 15px;
    padding: 10px;
    background-color: #f8f9fa;
    border-radius: 6px;
}

.desc-content {
    font-size: 13px;
    color: #606266;
    margin-top: 5px;
    line-height: 1.5;
}

.error-text {
    color: #f56c6c;
    font-weight: 600;
}

.card-footer {
    margin-top: 15px;
    border-top: 1px dashed #ebeef5;
    padding-top: 15px;
    display: flex;
    justify-content: flex-end;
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