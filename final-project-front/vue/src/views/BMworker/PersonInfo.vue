<template>
    <div class="person-info-container">
        <el-card class="info-card">
            <template #header>
                <div class="card-header">
                    <el-icon><UserFilled /></el-icon>
                    <span>个人中心</span>
                </div>
            </template>

            <div class="avatar-section">
                <div class="avatar-wrapper">
                    <el-avatar :size="100" :src="data.worker.avatar" icon="UserFilled" />
                    <el-upload
                        class="avatar-uploader"
                        action="http://localhost:8080/files/upload"
                        :show-file-list="false"
                        :on-success="handleFileSuccess"
                        :headers="{token:data.worker.token}"
                    >
                        <el-button type="primary" circle size="small" class="upload-btn">
                            <el-icon><Camera /></el-icon>
                        </el-button>
                    </el-upload>
                </div>
                <div class="worker-name">{{ data.worker.name }}</div>
                <div class="worker-role">{{ data.worker.department }}</div>
            </div>

            <el-form :model="data.worker" label-width="80px" class="info-form">
                <el-form-item label="账号">
                    <el-input v-model="data.worker.workerId" disabled prefix-icon="User" />
                </el-form-item>
                <el-form-item label="名称">
                    <el-input v-model="data.worker.name" prefix-icon="Edit" />
                </el-form-item>
                <el-form-item label="密码">
                    <el-input v-model="data.worker.password" show-password prefix-icon="Lock" />
                </el-form-item>
                <el-form-item label="电话">
                    <el-input v-model="data.worker.phone" prefix-icon="Phone" />
                </el-form-item>
                <el-form-item label="部门">
                    <el-input v-model="data.worker.department" prefix-icon="Suitcase" />
                </el-form-item>
            </el-form>

            <div class="footer-actions">
                <el-button type="primary" size="large" @click="update" icon="Check">保 存 修 改</el-button>
            </div>
        </el-card>
    </div>
</template>

<script setup>
import { reactive } from "vue";
import { ElMessage } from "element-plus";
import { UserFilled, Camera, User, Edit, Lock, Phone, Suitcase, Check } from "@element-plus/icons-vue";
import request from "@/utils/request.js";

const currentUser = sessionStorage.getItem("currentUser") || 'null'
const data = reactive({
    worker: JSON.parse(sessionStorage.getItem("code_" + currentUser) || '{}')
})

const handleFileSuccess = (res) => {
    if (res.code === '200') {
        data.worker.avatar = res.data
        ElMessage.success('头像上传成功')
    } else {
        ElMessage.error(res.msg)
    }
}
const emit = defineEmits(['updateWorker'])

const update = () => {
    // 构造待审核信息
    const auditInfo = JSON.stringify({
        name: data.worker.name,
        password: data.worker.password,
        phone: data.worker.phone,
        avatar: data.worker.avatar,
        department: data.worker.department
    });
    
    // 提交修改申请
    request.put('/admin/updatePersonInfo', {
        workerId: data.worker.workerId,
        auditInfo: auditInfo
    }).then(res => {
        if (res.code === '200') {
            ElMessage.success('修改申请已提交，请等待管理员审核')
        } else {
            ElMessage.error(res.msg)
        }
    })
}
</script>

<style scoped>
.person-info-container {
    display: flex;
    justify-content: center;
    padding: 40px 0;
    background: #f8f9fa;
    min-height: calc(100vh - 120px);
}

.info-card {
    width: 480px;
    border-radius: 16px;
    box-shadow: 0 10px 30px rgba(0,0,0,0.05);
    border: none;
}

.card-header {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 18px;
    font-weight: 700;
    color: #303133;
}

.avatar-section {
    display: flex;
    flex-direction: column;
    align-items: center;
    margin-bottom: 30px;
}

.avatar-wrapper {
    position: relative;
    margin-bottom: 15px;
}

.upload-btn {
    position: absolute;
    bottom: 0;
    right: 0;
    border: 3px solid #fff !important;
}

.worker-name {
    font-size: 20px;
    font-weight: 700;
    color: #303133;
    margin-bottom: 5px;
}

.worker-role {
    font-size: 14px;
    color: #909399;
}

.info-form {
    padding: 0 20px;
}

:deep(.el-form-item__label) {
    font-weight: 600;
    color: #606266;
}

:deep(.el-input__wrapper) {
    border-radius: 8px;
}

.footer-actions {
    margin-top: 30px;
    text-align: center;
    padding-bottom: 10px;
}

.footer-actions .el-button {
    width: 200px;
    border-radius: 10px;
    height: 45px;
    font-weight: 700;
}
</style>