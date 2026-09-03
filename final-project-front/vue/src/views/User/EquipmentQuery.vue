<template>
    <div>
        <div class="card" style="margin-bottom: 5px">
            <el-input  clearable @clear="load" style="width: 260px; margin-right: 5px" v-model="data.equipmentId" placeholder="请输入id查询" :prefix-icon="Search"></el-input>
            <el-input  clearable @clear="load" style="width: 260px; margin-right: 5px" v-model="data.name" placeholder="请输入名称查询" :prefix-icon="Search"></el-input>
            <el-button type="primary" @click="load">查 询</el-button>
            <el-button  @click="reset">重 置</el-button>
        </div>


        <div class="card" style="margin-bottom: 5px; background-color: transparent; border: none; box-shadow: none">
            <el-row :gutter="20">
                <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="item in data.tableData" :key="item.equipmentId" style="margin-bottom: 20px">
                    <el-card class="equipment-card" shadow="hover" :body-style="{ padding: '0px' }">
                        <div class="image-container">
                            <el-image v-if="item.avatar" :src="item.avatar" :preview-src-list="[item.avatar]" :preview-teleported="true"
                                      fit="cover" class="equipment-image" />
                            <div v-else class="no-image">暂无图片</div>
                        </div>
                        <div style="padding: 15px">
                            <div class="equipment-name">{{ item.name }}</div>
                            <div class="equipment-info">
                                <span class="equipment-price">￥{{ item.cost }}</span>
                                <el-tag :type="getTagType(item.type)" size="small">{{ item.type }}</el-tag>
                            </div>
                            <div class="equipment-condition">
                                <el-icon style="margin-right: 4px; vertical-align: middle"><InfoFilled /></el-icon>
                                <span style="vertical-align: middle">{{ item.condition }}</span>
                            </div>
                            <div class="equipment-actions">
                                <el-button type="primary" icon="ShoppingCart" @click="handleBook(item)">立即预定</el-button>
                            </div>
                        </div>
                    </el-card>
                </el-col>
            </el-row>
            <div v-if="data.tableData.length === 0" style="text-align: center; padding: 50px; color: #999">
                <el-empty description="暂无符合条件的设备" />
            </div>
        </div>
        <div class="card">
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
        <el-dialog title="设备信息" v-model="data.formVisible" width="30%" destroy-on-close>
            <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding: 20px 30px 10px 0">
                <el-form-item prop="equipmentId" label="账号">
                    <el-input v-model="data.form.equipmentId" autocomplete="off" placeholder="请输入账号" />
                </el-form-item>
                <el-form-item prop="name" label="名称">
                    <el-input v-model="data.form.name" autocomplete="off" placeholder="请输入名称" />
                </el-form-item>
                <el-form-item prop="cost" label="价格">
                    <el-input v-model="data.form.phone" autocomplete="off" placeholder="请输入价格" />
                </el-form-item>
                <el-form-item prop="type" label="设备类型">
                    <el-input v-model="data.form.type" autocomplete="off" placeholder="请输入设备类型" />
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

import { reactive,ref,computed } from "vue";
import {Search, ShoppingCart, InfoFilled} from "@element-plus/icons-vue";
import request from "@/utils/request.js"
import {ElMessage,ElMessageBox} from "element-plus";
import router from "@/router/index.js";

const deptOptions = [
    { label: "Computer", value: "Computer" },
    { label: "金融公司", value: "风控部门" },
    { label: "央企国企", value: "财政部门" },
    { label: "个人", value: "业务经理" },
];
const currentUser=sessionStorage.getItem("currentUser") || 'null'
const data = reactive({
    user:JSON.parse(sessionStorage.getItem("code_"+currentUser) || '{}'),
    userId: null,
    equipmentId:null,
    name:null,
    pageNum: 1,
    pageSize: 5,
    total: 6,
    tableData: [],
    formVisible: false,
    form: {},
    isUpdate: false,
    rules: {
        equipmentId: [
            { required: true, message: '请填写账号', trigger: 'blur' }
        ],
        name: [
            { required: true, message: '请填写名称', trigger: 'blur' }
        ],
        cost: [
            { required: true, message: '请填写价格', trigger: 'blur' }
        ],
        type: [
            { required: true, message: '请填写设备类型', trigger: 'blur' }
        ],
    },
    rows: [],
    ids:[]
})
const uploadHeaders = computed(() => {
    return {
        token: data.worker.token
    }
})

const load = () => {
    request.get('/user/selectEquipmentPage', {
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
        } else {
            ElMessage.error(res.msg)
        }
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
    data.form = {}
    data.isUpdate = false
}

const handleBook = (row) => {
    sessionStorage.setItem("selectedEquipment", JSON.stringify(row))
    router.push({
        path:'/user/bookRent'
    })
}

const handleSelectionChange = (rows) => {  // rows 就是实际选择的数组
    data.rows = rows
    data.ids = rows.map(item => item.equipmentId)
}
// 根据部门名称返回标签颜色类型
const getTagType = (dept) => {
    if (!dept) return 'info'; // 空值默认灰色
    // 自定义部门与颜色的映射关系
    const deptColorMap = {
        '科技公司': 'info',    // 蓝色
        '金融公司': 'success',    // 绿色
        '央企国企': 'warning',    // 黄色
        '个人': 'danger',     // 红色
    };
    // 匹配不到则默认灰色
    return deptColorMap[dept] || 'primary';
};
</script>

<style scoped>
.equipment-card {
    border-radius: 12px;
    overflow: hidden;
    transition: all 0.3s;
    border: 1px solid #e2e8f0;
}

.equipment-card:hover {
    transform: translateY(-5px);
    box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1) !important;
}

.image-container {
    width: 100%;
    height: 180px;
    background-color: #f8fafc;
    overflow: hidden;
    display: flex;
    align-items: center;
    justify-content: center;
}

.equipment-image {
    width: 100%;
    height: 100%;
    transition: transform 0.5s;
}

.equipment-card:hover .equipment-image {
    transform: scale(1.1);
}

.no-image {
    color: #94a3b8;
    font-size: 14px;
}

.equipment-name {
    font-size: 18px;
    font-weight: 600;
    color: #1e293b;
    margin-bottom: 12px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}

.equipment-info {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
}

.equipment-price {
    font-size: 20px;
    font-weight: 700;
    color: #ef4444;
}

.equipment-condition {
    font-size: 14px;
    color: #64748b;
    margin-bottom: 15px;
    background-color: #f1f5f9;
    padding: 6px 10px;
    border-radius: 6px;
    display: inline-block;
    width: 100%;
    box-sizing: border-box;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}

.equipment-actions {
    text-align: right;
    border-top: 1px solid #f1f5f9;
    padding-top: 12px;
}

.equipment-actions .el-button {
    width: 100%;
    border-radius: 8px;
    font-weight: 600;
    height: 40px;
}
</style>

