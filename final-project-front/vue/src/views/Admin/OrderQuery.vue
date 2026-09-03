<template>
    <div class="page-container">
        <!-- 搜索区域 -->
        <div class="search-card">
            <el-input clearable @clear="load" class="search-input" v-model="data.contractId" placeholder="合同编号查询" :prefix-icon="Search"></el-input>
            <el-input clearable @clear="load" class="search-input" v-model="data.projectId" placeholder="项目编号查询" :prefix-icon="Search"></el-input>
            <el-input clearable @clear="load" class="search-input" v-model="data.userId" placeholder="用户ID查询" :prefix-icon="Search"></el-input>
            <el-button type="primary" @click="load" :icon="Search">查 询</el-button>
            <el-button @click="reset" :icon="Refresh">重 置</el-button>
            
            <div class="operation-group">
                <el-button type="danger" @click="deleteBatch" icon="Delete" :disabled="!data.ids.length">批量删除</el-button>
            </div>
        </div>

        <!-- 列表卡片 -->
        <el-card class="list-card">
            <template #header>
                <div class="card-header">
                    <el-icon><Document /></el-icon>
                    <span>合同订单管理列表</span>
                </div>
            </template>

            <el-table :data="data.tableData" @selection-change="handleSelectionChange" v-loading="data.loading" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="contractId" label="合同编号" width="100" />
                <el-table-column prop="projectId" label="项目编号" width="150" />
                <el-table-column prop="userId" label="用户ID" width="100" />
                <el-table-column prop="workerId" label="业务员ID" width="150"/>
                <el-table-column prop="rent" label="单期租金" width="120">
                    <template #default="scope">
                        <span class="money-text">￥{{ scope.row.rent }}</span>
                    </template>
                </el-table-column>
                <el-table-column prop="term" label="总期数" width="100"/>
                <el-table-column prop="paidTerm" label="已还期数" width="100"/>
                <el-table-column prop="interest" label="利率" width="100">
                    <template #default="scope">
                        {{ (scope.row.interest * 100).toFixed(2) }}%
                    </template>
                </el-table-column>
                <el-table-column prop="time" label="签订日期" width="180"/>
                <el-table-column prop="status" label="状态" width="120">
                    <template #default="scope">
                        <el-tag :type="getStatusType(scope.row.status)" effect="light">
                            {{ scope.row.status }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column label="操作" width="150" fixed="right">
                    <template #default="scope">
                        <div class="table-actions">
                            <el-button type="primary" icon="Edit" circle size="small" @click="handleEdit(scope.row)"></el-button>
                            <el-button type="danger" icon="Delete" circle size="small" @click="del(scope.row.contractId)"></el-button>
                        </div>
                    </template>
                </el-table-column>
            </el-table>

            <div class="pagination-container">
                <el-pagination
                    v-model:current-page="data.pageNum"
                    v-model:page-size="data.pageSize"
                    layout="total, sizes, prev, pager, next, jumper"
                    :page-sizes="[5, 10, 20]"
                    :total="data.total"
                    @current-change="load"
                    @size-change="load"
                />
            </div>
        </el-card>

        <!-- 编辑对话框 -->
        <el-dialog title="合同信息编辑" v-model="data.formVisible" width="450px" destroy-on-close>
            <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="100px" style="padding: 10px 20px">
                <el-form-item prop="contractId" label="合同编号">
                    <el-input v-model="data.form.contractId" disabled />
                </el-form-item>
                <el-form-item prop="projectId" label="项目编号">
                    <el-input v-model="data.form.projectId" disabled />
                </el-form-item>
                <el-form-item prop="userId" label="用户ID">
                    <el-input v-model="data.form.userId" disabled />
                </el-form-item>
                <el-form-item prop="rent" label="单期租金">
                    <el-input-number v-model="data.form.rent" :precision="2" style="width: 100%" />
                </el-form-item>
                <el-form-item prop="term" label="总期数">
                    <el-input-number v-model="data.form.term" :min="1" style="width: 100%" />
                </el-form-item>
                <el-form-item prop="paidTerm" label="已还期数">
                    <el-input-number v-model="data.form.paidTerm" :min="0" style="width: 100%" />
                </el-form-item>
                <el-form-item prop="status" label="状态">
                    <el-select v-model="data.form.status" style="width: 100%">
                        <el-option label="放款中" value="放款中" />
                        <el-option label="还款中" value="还款中" />
                        <el-option label="已结清" value="已结清" />
                    </el-select>
                </el-form-item>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="data.formVisible = false">取 消</el-button>
                    <el-button type="primary" @click="save">保 存</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { reactive, ref, computed } from "vue";
import { Search, Refresh, Document, Delete, Edit } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import { ElMessage, ElMessageBox } from "element-plus";

const currentUser = sessionStorage.getItem("currentUser") || 'null';
const data = reactive({
    worker: JSON.parse(sessionStorage.getItem("code_" + currentUser) || '{}'),
    contractId: null,
    projectId: null,
    userId: null,
    pageNum: 1,
    pageSize: 10,
    total: 0,
    tableData: [],
    loading: false,
    formVisible: false,
    form: {},
    isUpdate: false,
    rules: {
        rent: [{ required: true, message: '请填写单期租金', trigger: 'blur' }],
        term: [{ required: true, message: '请填写总期数', trigger: 'blur' }],
        paidTerm: [{ required: true, message: '请填写已还期数', trigger: 'blur' }],
        status: [{ required: true, message: '请选择状态', trigger: 'change' }],
    },
    rows: [],
    ids: []
});

const load = () => {
    data.loading = true;
    request.get('/contract/selectPage', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            contractId: data.contractId,
            projectId: data.projectId,
            userId: data.userId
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
load();

const formRef = ref();

const reset = () => {
    data.contractId = null;
    data.projectId = null;
    data.userId = null;
    load();
};

const handleEdit = (row) => {
    data.form = JSON.parse(JSON.stringify(row));
    data.formVisible = true;
    data.isUpdate = true;
};

const save = () => {
    formRef.value.validate((valid) => {
        if (valid) {
            request.put('/contract/update', data.form).then(res => {
                if (res.code === '200') {
                    data.formVisible = false;
                    ElMessage.success('修改成功');
                    load();
                } else {
                    ElMessage.error(res.msg);
                }
            });
        }
    });
};

const del = (id) => {
    ElMessageBox.confirm('删除后无法恢复，您确认删除吗？', '删除确认', { type: 'warning' }).then(res => {
        request.delete('/contract/delete/' + id).then(res => {
            if (res.code === '200') {
                ElMessage.success('删除成功');
                load();
            } else {
                ElMessage.error(res.msg);
            }
        });
    }).catch(err => {});
};

const handleSelectionChange = (rows) => {
    data.rows = rows;
    data.ids = rows.map(item => item.contractId);
};

const deleteBatch = () => {
    if (data.rows.length === 0) {
        ElMessage.warning('请选择数据');
        return;
    }
    ElMessageBox.confirm('删除后无法恢复，您确认批量删除吗？', '批量删除', { type: 'warning' }).then(res => {
        ElMessage.warning('演示系统暂不支持批量删除合同');
    }).catch(err => {});
};

const getStatusType = (status) => {
    const map = { '放款中': 'primary', '还款中': 'warning', '已结清': 'success' };
    return map[status] || 'info';
};
</script>

<style scoped>
.page-container {
    padding: 20px;
}

.search-card {
    background: #fff;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 20px;
    display: flex;
    align-items: center;
    gap: 10px;
    box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
}

.search-input {
    width: 200px;
}

.operation-group {
    margin-left: auto;
    display: flex;
    gap: 10px;
}

.list-card {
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

.money-text {
    color: #f56c6c;
    font-weight: 700;
}

.table-actions {
    display: flex;
    gap: 8px;
    align-items: center;
}

.pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: center;
}

.dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
}
</style>
