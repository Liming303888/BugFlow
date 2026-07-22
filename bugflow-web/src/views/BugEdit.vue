<template>
  <el-container>
    <el-header>
      <span>BugFlow - 编辑Bug</span>
      <span style="float:right">
        {{ username }}（{{ role }}）
        <el-button type="danger" size="small" @click="handleLogout">退出</el-button>
      </span>
    </el-header>
    <el-main>
      <el-card v-loading="loading">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
          <el-form-item label="Bug标题" prop="title">
            <el-input v-model="form.title" />
          </el-form-item>
          <el-form-item label="Bug描述" prop="description">
            <el-input v-model="form.description" type="textarea" :rows="3" />
          </el-form-item>
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="状态" prop="status">
                <el-select v-model="form.status" style="width:100%">
                  <el-option label="待处理" value="待处理" />
                  <el-option label="处理中" value="处理中" />
                  <el-option label="已解决" value="已解决" />
                  <el-option label="关闭" value="关闭" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="优先级" prop="priority">
                <el-select v-model="form.priority" style="width:100%">
                  <el-option label="高" value="高" />
                  <el-option label="中" value="中" />
                  <el-option label="低" value="低" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="Bug类型" prop="type">
                <el-select v-model="form.type" style="width:100%">
                  <el-option label="功能缺陷" value="功能缺陷" />
                  <el-option label="界面问题" value="界面问题" />
                  <el-option label="性能问题" value="性能问题" />
                  <el-option label="安全漏洞" value="安全漏洞" />
                  <el-option label="其他" value="其他" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item>
            <el-button type="primary" @click="handleSubmit" :loading="submitting">保存</el-button>
            <el-button @click="$router.back()">取消</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getBugById, updateBug } from '../api/bug'

const route = useRoute()
const router = useRouter()
const username = ref('')
const role = ref('')
const loading = ref(true)
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({
  title: '',
  description: '',
  status: '待处理',
  priority: '中',
  type: '功能缺陷'
})

const rules = {
  title: [{ required: true, message: '请输入Bug标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入Bug描述', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }]
}

onMounted(async () => {
  username.value = localStorage.getItem('username') || ''
  role.value = localStorage.getItem('role') || ''
  await fetchBug()
})

async function fetchBug() {
  loading.value = true
  try {
    const res = await getBugById(route.params.id)
    if (res.code === 200 && res.data) {
      const d = res.data
      form.title = d.title || ''
      form.description = d.description || ''
      form.status = d.status || '待处理'
      form.priority = d.priority || '中'
      form.type = d.type || '功能缺陷'
    } else {
      ElMessage.error(res.message || '获取Bug信息失败')
    }
  } catch {
    ElMessage.error('获取Bug信息失败')
  } finally {
    loading.value = false
  }
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const res = await updateBug(route.params.id, { ...form })
    if (res.code === 200) {
      ElMessage.success('保存成功')
      router.push('/bug/detail/' + route.params.id)
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch {
    ElMessage.error('保存失败')
  } finally {
    submitting.value = false
  }
}

function handleLogout() {
  localStorage.clear()
  router.push('/login')
}
</script>

<style scoped>
.el-header {
  background: #409eff;
  color: #fff;
  line-height: 60px;
  font-size: 18px;
  padding: 0 20px;
}
.el-main {
  padding: 20px;
}
</style>
