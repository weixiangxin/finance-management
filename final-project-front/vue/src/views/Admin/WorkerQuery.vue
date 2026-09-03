<template>
    <div class="page-container">
        <!-- 搜索区域 -->
        <div class="search-card">
            <el-input clearable @clear="load" class="search-input" v-model="data.workerId" placeholder="员工ID查询" :prefix-icon="Search"></el-input>
            <el-input clearable @clear="load" class="search-input" v-model="data.name" placeholder="名称查询" :prefix-icon="Search"></el-input>
            <el-button type="primary" @click="load" :icon="Search">查 询</el-button>
            <el-button @click="reset" :icon="Refresh">重 置</el-button>
            
            <div class="operation-group">
                <el-button type="primary" @click="handleAdd" icon="Plus">新 增</el-button>
                <el-button type="danger" @click="deleteBatch" icon="Delete" :disabled="!data.ids.length">批量删除</el-button>
                <el-upload
                    action="http://localhost:8080/admin/importWorker"
                    :show-file-list="false"
                    :on-success="handleImportSuccess"
                    :headers="uploadHeaders"
                    style="display: inline-block"
                >
                    <el-button type="success" icon="Upload">导入</el-button>
                </el-upload>
                <el-button type="info" @click="exportData" icon="Download">导出</el-button>
            </div>
        </div>

        <!-- 列表卡片 -->
        <el-card class="list-card">
            <template #header>
                <div class="card-header">
                    <el-icon><Avatar /></el-icon>
                    <span>工作人员管理列表</span>
                </div>
            </template>

            <el-table :data="data.tableData" @selection-change="handleSelectionChange" v-loading="data.loading" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="workerId" label="账号" width="150" />
                <el-table-column label="姓名" width="180">
                    <template #default="scope">
                        <div class="user-cell">
                            <el-avatar :size="32" :src="scope.row.avatar" icon="User" />
                            <span class="name">{{ scope.row.name }}</span>
                        </div>
                    </template>
                </el-table-column>
                <el-table-column prop="department" label="所属部门" width="150">
                    <template #default="scope">
                        <el-tag :type="getTagType(scope.row.department)" effect="light">
                            {{ scope.row.department }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="phone" label="联系电话" width="150" />
                <el-table-column prop="status" label="状态" width="100">
                    <template #default="scope">
                        <el-tag :type="scope.row.status === '待审核' ? 'warning' : 'success'">{{ scope.row.status || '正常' }}</el-tag>
                    </template>
                </el-table-column>
                <el-table-column label="操作" width="200" fixed="right">
                    <template #default="scope">
                        <div class="table-actions">
                            <el-button type="primary" icon="Edit" circle size="small" @click="handleEdit(scope.row)"></el-button>
                            <el-button type="danger" icon="Delete" circle size="small" @click="del(scope.row.workerId)"></el-button>
                            <el-button v-if="scope.row.status === '待审核'" type="warning" size="small" icon="Stamp" @click="handleAudit(scope.row)">审核</el-button>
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

        <!-- 审核对话框 -->
        <el-dialog title="信息修改审核" v-model="data.auditVisible" width="400px" destroy-on-close>
            <div v-if="data.auditData" class="audit-dialog-content">
                <div class="audit-title">待更新信息对比</div>
                <el-form label-width="80px">
                    <el-form-item label="姓名">{{ data.auditData.name }}</el-form-item>
                    <el-form-item label="部门">{{ data.auditData.department }}</el-form-item>
                    <el-form-item label="电话">{{ data.auditData.phone }}</el-form-item>
                    <el-form-item label="密码">****** (已加密)</el-form-item>
                    <el-form-item label="头像预览">
                        <el-avatar :size="60" :src="data.auditData.avatar" />
                    </el-form-item>
                </el-form>
            </div>
            <template #footer>
                <div class="dialog-footer">
                    <el-button type="danger" @click="submitAudit('已驳回')">驳 回</el-button>
                    <el-button type="success" @click="submitAudit('已通过')">通 过</el-button>
                </div>
            </template>
        </el-dialog>

        <!-- 编辑对话框 -->
        <el-dialog title="工作人员信息" v-model="data.formVisible" width="450px" destroy-on-close>
            <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="100px" style="padding: 10px 20px">
                <el-form-item prop="workerId" label="账号">
                    <el-input v-model="data.form.workerId" :disabled="data.isUpdate" placeholder="请输入账号" />
                </el-form-item>
                <el-form-item prop="name" label="姓名">
                    <el-input v-model="data.form.name" placeholder="请输入名称" />
                </el-form-item>
                <el-form-item prop="phone" label="联系电话">
                    <el-input v-model="data.form.phone" placeholder="请输入电话" />
                </el-form-item>
                <el-form-item prop="department" label="所属部门">
                    <el-select v-model="data.form.department" placeholder="请选择部门" style="width: 100%">
                        <el-option v-for="opt in deptOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
                    </el-select>
                </el-form-item>
                <el-form-item prop="avatar" label="头像">
                    <el-upload
                        action="http://localhost:8080/files/upload"
                        :on-success="handleFileSuccess"
                        :limit="1"
                        :onexceed="handleExceed"
                        :headers="{token:data.worker.token}"
                        :file-list="fileList"
                        list-type="picture"
                    >
                        <el-button type="primary">上传新头像</el-button>
                    </el-upload>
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
import { computed, reactive, ref } from "vue";
import { Search, Refresh, Avatar, Plus, Delete, Upload, Download, Edit, Stamp, User } from "@element-plus/icons-vue";
import request from "@/utils/request.js"
import { ElMessage, ElMessageBox } from "element-plus";

const deptOptions = [
    { label: "管理员", value: "管理员" },
    { label: "风控部门", value: "风控部门" },
    { label: "财政部门", value: "财政部门" },
    { label: "业务经理", value: "业务经理" },
    { label: "行政部", value: "行政部" }
];
const currentUser = sessionStorage.getItem("currentUser") || 'null'
const data = reactive({
    worker: JSON.parse(sessionStorage.getItem("code_" + currentUser) || '{}'),
    workerId: null,
    name: null,
    pageNum: 1,
    pageSize: 10,
    total: 0,
    tableData: [],
    loading: false,
    formVisible: false,
    form: {},
    isUpdate: false,
    rules: {
        workerId: [{ required: true, message: '请填写账号', trigger: 'blur' }],
        name: [{ required: true, message: '请填写名称', trigger: 'blur' }],
        phone: [{ required: true, message: '请填写手机', trigger: 'blur' }],
        department: [{ required: true, message: '请选择部门', trigger: 'change' }],
    },
    rows: [],
    ids: [],
    auditVisible: false,
    auditData: null,
    currentRow: null
})

const handleAudit = (row) => {
    data.currentRow = row;
    data.auditData = JSON.parse(row.auditInfo || '{}');
    data.auditVisible = true;
};

const submitAudit = (status) => {
    const auditData = {
        workerId: data.currentRow.workerId,
        status: status,
        ...data.auditData
    };
    request.put('/admin/audit', auditData).then(res => {
        if (res.code === '200') {
            ElMessage.success('操作成功');
            data.auditVisible = false;
            load();
        } else {
            ElMessage.error(res.msg);
        }
    });
};

const load = () => {
    data.loading = true;
    request.get('/admin/selectWorkerPage', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            workerId: data.workerId,
            name: data.name
        }
    }).then(res => {
        if (res.code === '200') {
            data.tableData = res.data.list
            data.total = res.data.total
        }
    }).finally(() => {
        data.loading = false;
    })
}
load()

const formRef = ref()
const reset = () => {
    data.workerId = null
    data.name = null
    load()
}
const handleAdd = () => {
    data.formVisible = true
    data.form = {}
    data.isUpdate = false
    fileList.value = []
}
const save = () => {
    formRef.value.validate((valid) => {
        if (valid) {
            const req = data.isUpdate ? request.put('/admin/updateWorker', data.form) : request.post('/admin/addWorker', data.form);
            req.then(res => {
                if (res.code === '200') {
                    data.formVisible = false
                    ElMessage.success('保存成功')
                    load()
                } else {
                    ElMessage.error(res.msg)
                }
            })
        }
    })
}

const handleEdit = (row) => {
    data.form = JSON.parse(JSON.stringify(row))
    data.formVisible = true
    data.isUpdate = true
    fileList.value = row.avatar ? [{ url: row.avatar }] : []
}

const del = (id) => {
    ElMessageBox.confirm('删除后无法恢复，您确认删除吗？', '删除确认', { type: 'warning' }).then(() => {
        request.delete('/admin/deleteWorker/' + id).then(res => {
            if (res.code === '200') {
                ElMessage.success('删除成功')
                load()
            }
        })
    }).catch(() => {})
}

const handleSelectionChange = (rows) => {
    data.rows = rows
    data.ids = rows.map(item => item.workerId)
}

const deleteBatch = () => {
    ElMessageBox.confirm('您确认批量删除这些工作人员吗？', '批量删除', { type: 'warning' }).then(() => {
        request.delete('/admin/deleteWorkerBatch', { data: data.rows }).then(res => {
            if (res.code === '200') {
                ElMessage.success('批量删除成功')
                load()
            }
        })
    }).catch(() => {})
}

const exportData = () => {
    let idsStr = data.ids.join(",")
    let url = `http://localhost:8080/admin/exportWorker?workerId=${data.workerId || ''}&name=${data.name || ''}&ids=${idsStr}&token=${data.worker.token}`
    window.open(url)
}

const uploadHeaders = computed(() => ({ token: data.worker.token }))

const handleImportSuccess = (res) => {
    if (res.code === '200') {
        ElMessage.success('导入成功')
        load()
    } else {
        ElMessage.error(res.msg)
    }
}

const handleFileSuccess = (res) => {
    if (res.code === '200') {
        data.form.avatar = res.data
        ElMessage.success('上传成功')
    }
}

const fileList = ref([])
const handleExceed = (files) => {
    fileList.value = [files[0]]
}

const getTagType = (dept) => {
    const deptColorMap = { '管理员': 'info', '风控部门': 'success', '财政部门': 'warning', '业务经理': 'danger', '行政部': 'primary' };
    return deptColorMap[dept] || 'primary';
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

.user-cell {
    display: flex;
    align-items: center;
    gap: 10px;
}

.user-cell .name {
    font-weight: 600;
    color: #303133;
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

.audit-dialog-content {
    padding: 10px;
}

.audit-title {
    margin-bottom: 15px;
    font-weight: bold;
    color: #409EFF;
}

.dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
}
</style>

