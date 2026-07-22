<template>
  <el-container>
    <el-header>
      <span>BugFlow - 新增Bug</span>
      <span style="float:right">
        {{ username }}（{{ role }}）
        <el-button type="danger" size="small" @click="handleLogout">退出</el-button>
      </span>
    </el-header>
    <el-main>
      <el-card>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
          <el-form-item label="Bug标题" prop="title">
            <el-input v-model="form.title" placeholder="请输入Bug标题" />
          </el-form-item>
          <el-form-item label="Bug描述" prop="description">
            <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入Bug描述" />
          </el-form-item>
          <el-row :gutter="20">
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
              <el-form-item label="严重程度" prop="severity">
                <el-select v-model="form.severity" style="width:100%">
                  <el-option label="严重" value="严重" />
                  <el-option label="重要" value="重要" />
                  <el-option label="一般" value="一般" />
                  <el-option label="建议" value="建议" />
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
          <el-form-item label="复现步骤" prop="steps">
            <el-input v-model="form.steps" type="textarea" :rows="3" placeholder="请输入复现步骤" />
          </el-form-item>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="期望结果" prop="expected">
                <el-input v-model="form.expected" type="textarea" :rows="3" placeholder="请输入期望结果" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="实际结果" prop="actual">
                <el-input v-model="form.actual" type="textarea" :rows="3" placeholder="请输入实际结果" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item>
            <el-button type="primary" @click="handleSubmit" :loading="submitting">提交</el-button>
            <el-button @click="$router.push('/home')">取消</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { addBug } from '../api/bug'
import { getUsers } from '../api/user'

const router = useRouter()
const username = ref('')
const role = ref('')
const userId = ref(null)
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  title: '',
  description: '',
  priority: '中',
  severity: '一般',
  type: '功能缺陷',
  steps: '',
  expected: '',
  actual: ''
})

const rules = {
  title: [{ required: true, message: '请输入Bug标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入Bug描述', trigger: 'blur' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }]
}

onMounted(async () => {
  username.value = localStorage.getItem('username') || ''
  role.value = localStorage.getItem('role') || ''
  try {
    const res = await getUsers()
    if (res.code === 200) {
      const user = (res.data || []).find(u => u.username === username.value)
      if (user) userId.value = user.id
    }
  } catch {
    userId.value = null
  }
})

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (!userId.value) {
    ElMessage.error('无法获取用户信息')
    return
  }
  submitting.value = true
  try {
    const bugData = {
      title: form.title,
      description: form.description,
      priority: form.priority,
      type: form.type,
      creatorId: userId.value
    }
    const res = await addBug(bugData, userId.value)
    if (res.code === 200) {
      ElMessage.success('新增Bug成功')
      router.push('/home')
    } else {
      ElMessage.error(res.message || '新增失败')
    }
  } catch {
    ElMessage.error('新增Bug失败')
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
