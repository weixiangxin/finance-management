<template>
    <div class="apply-container">
        <el-row :gutter="20" justify="center">
            <el-col :xs="24" :sm="22" :md="18" :lg="14" :xl="12">
                <!-- 提示区域 -->
                <el-card shadow="never" class="alert-card">
                    <el-alert 
                        title="资金变更申请须知" 
                        description="申请更改注册资金：请填写新金额并上传相关证明附件（如营业执照副本、验资报告等）。财务部门将在 1-3 个工作日内完成审核。" 
                        type="info" 
                        show-icon 
                        :closable="false" 
                    />
                </el-card>

                <!-- 表单区域 -->
                <el-card class="form-card" header="提交变更申请">
                    <el-form :model="data.form" label-width="120px" label-position="top">
                        <el-form-item label="当前注册资金">
                            <el-input v-model="data.user.money" disabled>
                                <template #append>元</template>
                                <template #prefix>
                                    <el-icon><Money /></el-icon>
                                </template>
                            </el-input>
                        </el-form-item>
                        <el-form-item label="拟更改资金">
                            <el-input-number 
                                v-model="data.form.newMoney" 
                                :min="1" 
                                style="width: 100%" 
                                placeholder="请输入新的注册资金金额"
                                :precision="2"
                                :step="1000"
                            >
                                <template #prefix>
                                    <el-icon><EditPen /></el-icon>
                                </template>
                            </el-input-number>
                        </el-form-item>
                        <el-form-item label="证明附件">
                            <el-upload
                                class="upload-area"
                                action="http://localhost:8080/files/upload"
                                :headers="{ token: data.user.token }"
                                :on-success="handleUploadSuccess"
                                :limit="1"
                                :file-list="data.fileList"
                                drag
                            >
                                <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                                <div class="el-upload__text">
                                    将文件拖到此处，或 <em>点击上传</em>
                                </div>
                                <template #tip>
                                    <div class="el-upload__tip">
                                        支持 PDF、JPG、PNG 格式，文件大小不超过 10MB
                                    </div>
                                </template>
                            </el-upload>
                        </el-form-item>
                        <el-form-item style="margin-top: 40px">
                            <el-button type="primary" @click="submitApply" :loading="data.submitting" size="large" style="width: 100%">
                                立即提交申请
                            </el-button>
                        </el-form-item>
                    </el-form>
                </el-card>

                <!-- 进度区域 -->
                <el-card v-if="data.currentApply" class="status-card" header="申请进度追踪">
                    <el-descriptions :column="1" border>
                        <el-descriptions-item label="申请金额">
                            <span class="money-text">￥{{ data.currentApply.newMoney }}</span>
                        </el-descriptions-item>
                        <el-descriptions-item label="申请状态">
                            <el-tag 
                                :type="data.currentApply.status === '待审核' ? 'warning' : (data.currentApply.status === '已拒绝' ? 'danger' : 'success')"
                                effect="dark"
                            >
                                {{ data.currentApply.status }}
                            </el-tag>
                        </el-descriptions-item>
                        <el-descriptions-item label="提交时间">{{ data.currentApply.time }}</el-descriptions-item>
                        <el-descriptions-item label="审核备注" v-if="data.currentApply.reason">
                            <span class="reason-text">{{ data.currentApply.reason }}</span>
                        </el-descriptions-item>
                    </el-descriptions>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import request from "@/utils/request.js";
import { ElMessage } from "element-plus";
import { Money, EditPen, UploadFilled } from "@element-plus/icons-vue";

const currentUser = sessionStorage.getItem("currentUser") || 'null';

const data = reactive({
    user: JSON.parse(sessionStorage.getItem("code_" + currentUser) || '{}'),
    form: {
        newMoney: 0,
        attachUrl: ''
    },
    fileList: [],
    submitting: false,
    currentApply: null
});

const handleUploadSuccess = (res) => {
    if (res.code === '200') {
        data.form.attachUrl = res.data;
        ElMessage.success('附件上传成功');
    } else {
        ElMessage.error(res.msg);
    }
};

const submitApply = () => {
    if (data.form.newMoney <= 0) {
        ElMessage.warning('请输入有效的金额');
        return;
    }
    if (!data.form.attachUrl) {
        ElMessage.warning('请上传证明附件');
        return;
    }

    data.submitting = true;
    // 采用 hack 方案：将申请信息序列化后存放在 User 表的 attach 字段中
    const applyInfo = {
        type: 'MONEY_APPLY',
        newMoney: data.form.newMoney,
        attachUrl: data.form.attachUrl,
        status: '待审核',
        time: new Date().toLocaleString()
    };

    request.put('/user/submitApply', {
        userId: data.user.userId,
        attach: JSON.stringify(applyInfo)
    }).then(res => {
        if (res.code === '200') {
            ElMessage.success('申请提交成功，请等待财务审核');
            loadStatus();
        } else {
            ElMessage.error(res.msg);
        }
    }).finally(() => {
        data.submitting = false;
    });
};

const loadStatus = () => {
    request.get('/user/selectByUserId/' + data.user.userId).then(res => {
        if (res.code === '200' && res.data.attach) {
            try {
                const info = JSON.parse(res.data.attach);
                if (info.type === 'MONEY_APPLY') {
                    data.currentApply = info;
                }
            } catch (e) {
                // 如果不是 JSON，说明是普通的附件路径
                data.currentApply = null;
            }
        }
    });
};

onMounted(() => {
    loadStatus();
});
</script>

<style scoped>
.apply-container {
    padding: 20px 0;
}

.alert-card {
    margin-bottom: 20px;
    border: none;
    background-color: transparent;
}

.form-card {
    margin-bottom: 24px;
    border-radius: 8px;
    box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

:deep(.el-card__header) {
    font-weight: 600;
    font-size: 16px;
    border-bottom: 1px solid #f0f2f5;
    padding: 15px 20px;
}

.upload-area {
    width: 100%;
}

:deep(.el-upload-dragger) {
    width: 100%;
    padding: 40px 20px;
}

.status-card {
    border-radius: 8px;
    box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.money-text {
    font-size: 18px;
    font-weight: bold;
    color: #f56c6c;
}

.reason-text {
    color: #909399;
    font-style: italic;
}

:deep(.el-form-item__label) {
    font-weight: 600;
    padding-bottom: 8px !important;
}

:deep(.el-descriptions__label) {
    width: 120px;
    background-color: #fafafa !important;
    font-weight: 600;
}
</style>