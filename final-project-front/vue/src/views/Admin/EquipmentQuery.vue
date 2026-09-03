<template>
    <div class="page-container">
        <!-- 搜索区域 -->
        <div class="search-card">
            <el-input clearable @clear="load" class="search-input" v-model="data.equipmentId" placeholder="设备编号查询" :prefix-icon="Search"></el-input>
            <el-input clearable @clear="load" class="search-input" v-model="data.name" placeholder="名称查询" :prefix-icon="Search"></el-input>
            <el-button type="primary" @click="load" :icon="Search">查 询</el-button>
            <el-button @click="reset" :icon="Refresh">重 置</el-button>
            
            <div class="operation-group">
                <el-button type="primary" @click="handleAdd" icon="Plus">新 增</el-button>
                <el-button type="danger" @click="deleteBatch" icon="Delete" :disabled="!data.ids.length">批量删除</el-button>
                <el-upload
                    action="http://localhost:8080/admin/importEquipment"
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
                    <el-icon><Cpu /></el-icon>
                    <span>设备管理列表</span>
                </div>
            </template>

            <el-table :data="data.tableData" @selection-change="handleSelectionChange" v-loading="data.loading" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="equipmentId" label="编号" width="100" />
                <el-table-column label="设备图片" width="120">
                    <template #default="scope">
                        <el-image :src="scope.row.avatar" :preview-src-list="[scope.row.avatar]" preview-teleported fit="cover" class="equipment-image" />
                    </template>
                </el-table-column>
                <el-table-column prop="name" label="设备名称" width="180" />
                <el-table-column prop="cost" label="租赁价格" width="150">
                    <template #default="scope">
                        <span class="price-text">￥{{ scope.row.cost }}</span>
                    </template>
                </el-table-column>
                <el-table-column prop="type" label="设备类型" width="150">
                    <template #default="scope">
                        <el-tag :type="getTagType(scope.row.type)" effect="plain">
                            {{ scope.row.type }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="condition" label="成色/状况" width="120">
                    <template #default="scope">
                        <el-tag :type="scope.row.condition === '良好' ? 'success' : 'warning'">{{ scope.row.condition }}</el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="flag" label="租赁状态" width="120">
                    <template #default="scope">
                        <el-tag :type="scope.row.flag === 1 ? 'danger' : 'success'" effect="dark">
                            {{ scope.row.flag === 1 ? '已锁定' : '待租赁' }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column label="操作" width="150" fixed="right">
                    <template #default="scope">
                        <div class="table-actions">
                            <el-button type="primary" icon="Edit" circle size="small" @click="handleEdit(scope.row)"></el-button>
                            <el-button type="danger" icon="Delete" circle size="small" @click="del(scope.row.equipmentId)"></el-button>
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
        <el-dialog title="设备信息编辑" v-model="data.formVisible" width="450px" destroy-on-close>
            <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="100px" style="padding: 10px 20px">
                <el-form-item prop="equipmentId" label="设备编号">
                    <el-input v-model="data.form.equipmentId" :disabled="data.isUpdate" placeholder="请输入编号" />
                </el-form-item>
                <el-form-item prop="name" label="设备名称">
                    <el-input v-model="data.form.name" placeholder="请输入名称" />
                </el-form-item>
                <el-form-item prop="cost" label="单期租金">
                    <el-input-number v-model="data.form.cost" :precision="2" :step="100" style="width: 100%" />
                </el-form-item>
                <el-form-item prop="type" label="所属分类">
                    <el-select v-model="data.form.type" placeholder="请选择类型" style="width: 100%">
                        <el-option label="IT设备" value="IT设备" />
                        <el-option label="办公家具" value="办公家具" />
                        <el-option label="工业设备" value="工业设备" />
                        <el-option label="医疗器械" value="医疗器械" />
                    </el-select>
                </el-form-item>
                <el-form-item prop="condition" label="成色状况">
                    <el-radio-group v-model="data.form.condition">
                        <el-radio label="良好">良好</el-radio>
                        <el-radio label="一般">一般</el-radio>
                        <el-radio label="陈旧">陈旧</el-radio>
                    </el-radio-group>
                </el-form-item>
                <el-form-item label="设备图片">
                    <el-upload
                        action="http://localhost:8080/files/upload"
                        name="file"
                        :on-success="handleImageSuccess"
                        :on-error="handleImageError"
                        :headers="uploadHeaders"
                        :show-file-list="false"
                        class="avatar-uploader"
                    >
                        <img v-if="data.form.avatar" :src="data.form.avatar" class="avatar" alt="" />
                        <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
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
import { reactive, ref, computed } from "vue";
import { Search, Refresh, Cpu, Plus, Delete, Upload, Download, Edit } from "@element-plus/icons-vue";
import request from "@/utils/request.js"
import { ElMessage, ElMessageBox } from "element-plus";

const currentUser = sessionStorage.getItem("currentUser") || 'null'
const data = reactive({
    worker: JSON.parse(sessionStorage.getItem("code_" + currentUser) || '{}'),
    equipmentId: null,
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
        equipmentId: [{ required: true, message: '请填写编号', trigger: 'blur' }],
        name: [{ required: true, message: '请填写名称', trigger: 'blur' }],
        cost: [{ required: true, message: '请填写价格', trigger: 'blur' }],
        type: [{ required: true, message: '请填写类型', trigger: 'change' }],
    },
    rows: [],
    ids: []
})

const uploadHeaders = computed(() => ({ token: data.worker.token }))

const load = () => {
    data.loading = true;
    request.get('/admin/selectEquipmentPage', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            equipmentId: data.equipmentId,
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
    data.equipmentId = null
    data.name = null
    load()
}
const handleAdd = () => {
    data.formVisible = true
    data.form = { condition: '良好' }
    data.isUpdate = false
}
const save = () => {
    formRef.value.validate((valid) => {
        if (valid) {
            const req = data.isUpdate ? request.put('/admin/updateEquipment', data.form) : request.post('/admin/addEquipment', data.form);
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
}

const del = (id) => {
    ElMessageBox.confirm('删除后无法恢复，您确认删除吗？', '删除确认', { type: 'warning' }).then(() => {
        request.delete('/admin/deleteEquipment/' + id).then(res => {
            if (res.code === '200') {
                ElMessage.success('删除成功')
                load()
            }
        })
    }).catch(() => {})
}

const handleSelectionChange = (rows) => {
    data.rows = rows
    data.ids = rows.map(item => item.equipmentId)
}

const deleteBatch = () => {
    ElMessageBox.confirm('您确认批量删除这些设备吗？', '批量删除', { type: 'warning' }).then(() => {
        request.delete('/admin/deleteEquipmentBatch', { data: data.rows }).then(res => {
            if (res.code === '200') {
                ElMessage.success('批量删除成功')
                load()
            }
        })
    }).catch(() => {})
}

const exportData = () => {
    let idsStr = data.ids.join(",")
    let url = `http://localhost:8080/admin/exportEquipment?equipmentId=${data.equipmentId || ''}&name=${data.name || ''}&ids=${idsStr}&token=${data.worker.token}`
    window.open(url)
}

const handleImportSuccess = (res) => {
    if (res.code === '200') {
        ElMessage.success('导入成功')
        load()
    } else {
        ElMessage.error(res.msg)
    }
}

const handleImageSuccess = (res) => {
    if (res.code === '200') {
        data.form.avatar = res.data
        ElMessage.success('图片上传成功')
    } else {
        ElMessage.error(res.msg)
    }
}

const handleImageError = (err) => {
    console.error(err)
    ElMessage.error('图片上传失败，请检查后端服务或网络连接')
}

const getTagType = (dept) => {
    const deptColorMap = { '科技公司': 'info', 'IT设备': 'primary', '工业设备': 'warning', '办公家具': 'success' };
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

.price-text {
    color: #f56c6c;
    font-weight: 700;
    font-size: 16px;
}

.table-actions {
    display: flex;
    gap: 8px;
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

.equipment-image {
    width: 60px;
    height: 60px;
    border-radius: 8px;
    cursor: pointer;
}

.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 120px;
  height: 120px;
  text-align: center;
}

.avatar {
  width: 120px;
  height: 120px;
  display: block;
}
</style>

