<template>
    <div class="rent-container">
        <el-card v-if="equipmentData" class="rent-card">

            <!-- 图片区域 -->
            <div class="image-box">
                <el-image
                    :src="equipmentData.avatar"
                    fit="cover"
                    :preview-src-list="[equipmentData.avatar]"
                    style="width: 300px; height: 300px; border-radius: 12px;"
                />
            </div>

            <!-- 详情区域 -->
            <div class="product-info">
                <h2>{{ equipmentData.name }}</h2>
                <p class="price">价格：¥{{ equipmentData.cost }}</p>
                <p>设备类型：{{ equipmentData.type }}</p>
                <p>设备情况：{{ equipmentData.condition }}</p>
            </div>

            <!-- 表单区域 -->
            <el-form :model="form" label-width="100px" class="form-box">
                <el-form-item label="租赁周期">
                    <el-select v-model="form.leasePeriod" placeholder="请选择租赁周期">
                        <el-option label="1个月" value="1" />
                        <el-option label="3个月" value="3" />
                        <el-option label="6个月" value="6" />
                        <el-option label="12个月" value="12" />
                        <el-option label="24个月" value="24" />
                        <el-option label="36个月" value="36" />
                    </el-select>
                </el-form-item>

                <el-form-item label="业务员">
                    <el-select v-model="form.salesperson" placeholder="请选择业务员">
                        <el-option
                            v-for="item in salespersonOptions"
                            :key="item.workerId"
                            :label="item.name"
                            :value="item.workerId"
                        />
                    </el-select>
                </el-form-item>
                <!-- 详情区域 -->
                <div class="product-info">
                    <p class="price">设备定价：¥{{ equipmentData.cost }}</p>
                </div>
                <el-form-item>
                    <el-button type="primary" @click="handleSubmit" style="width: 200px;">
                        提交租赁
                    </el-button>
                </el-form-item>
            </el-form>

        </el-card>
    </div>
</template>

<script setup>
import {ref, onMounted, reactive,watchEffect} from 'vue';
import request from "@/utils/request.js";
import { ElMessage } from "element-plus";
import router from "@/router";

const equipmentData = ref(null); // 存放商品数据
const form = ref({
    leasePeriod: null,
    salesperson: null,
});
const salespersonOptions = ref([]); // 存放业务员列表
const currentUser = sessionStorage.getItem("currentUser") || 'null';

// 使用 reactive 使 userdata 成为响应式对象
const userdata = reactive({
    user: JSON.parse(sessionStorage.getItem("code_" + currentUser) || '{}')
});

// 在 userdata 改变时计算 project 对象
const project = reactive({
    name: '', // 初始为空，后面根据 userdata 和 equipmentData 填充
    userId: '',
    equipmentId: '',
    workerId: null, // 业务员ID
    price: 0,
    term: 0, // 租赁周期
    date: new Date().toISOString(),
    status: '待审核', // 默认状态
});
console.log(form.value.salesperson)
// 监听 userdata 的变化，动态更新 project 对象
watchEffect(() => {
    // 只有 userdata.user 存在时，才更新 project
    if (userdata.user && equipmentData.value) {
        project.name = userdata.user.name + equipmentData.value.name;
        project.userId = userdata.user.userId;
        project.equipmentId = equipmentData.value.equipmentId;
        project.workerId = form.value.salesperson; // 从表单中选择的业务员ID
        project.term = form.value.leasePeriod; // 租赁周期
        project.price = (equipmentData.value.cost).toFixed(2); // 计算价格
    }
});
// 从 sessionStorage 获取商品数据
onMounted(() => {
    const selectedEquipment = JSON.parse(sessionStorage.getItem("selectedEquipment"));
    if (selectedEquipment) {
        equipmentData.value = selectedEquipment;
        // 如果设备已锁定，提示并返回 (flag=1 表示已租赁)
        if (selectedEquipment.flag === 1) {
            ElMessage.warning("该设备已被租赁或锁定");
            router.push('/user/EquipmentQuery');
        }
    } else {
        ElMessage.error("商品信息加载失败！");
    }

    // 获取业务员数据
    request.get('/user/getBMList').then(res => {
        if (res.code === '200') {
            salespersonOptions.value = res.data;
        } else {
            ElMessage.error(res.msg);
        }
    });
});

// 提交租赁订单
const handleSubmit = () => {
    if (!form.value.leasePeriod || !form.value.salesperson) {
        ElMessage.warning('请选择租赁周期和业务员');
        return;
    }

    // 提交租赁请求
    request.post('/user/addProject',project).then(res => {
        if (res.code === '200') {
            ElMessage.success('租赁成功');
            router.push('/user/MyOrder'); // 跳转到租赁订单列表页面
        } else {
            ElMessage.error(res.msg);
        }
    });
};
</script>

<style scoped>
.rent-container {
    display: flex;
    justify-content: center;
    margin-top: 30px;
}

.rent-card {
    width: 600px;
    padding: 20px 40px;
}

.image-box {
    display: flex;
    justify-content: center;   /* 水平居中 */
    margin-bottom: 20px;
}

.product-info {
    text-align: center;
    margin-bottom: 20px;
}

.price {
    font-size: 20px;
    color: #f56c6c;
    font-weight: bold;
    margin: 10px 0;
}

.form-box {
    margin-top: 20px;
}
</style>