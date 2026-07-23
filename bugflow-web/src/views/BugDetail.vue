<template>
  <el-container>
    <el-header>
      <span>BugFlow - Bug详情</span>
      <span style="float:right">
        {{ username }}（{{ role }}）
        <el-button type="danger" size="small" @click="handleLogout">退出</el-button>
      </span>
    </el-header>
    <el-main>
      <el-card v-loading="loading">
        <template #header>
          <span>#{{ bug.id }} {{ bug.title }}</span>
          <el-button style="float:right;margin-left:10px" type="primary" @click="$router.push('/bug/edit/' + bug.id)">编辑</el-button>
          <el-button style="float:right" @click="$router.push('/home')">返回列表</el-button>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="状态">
            <el-tag :type="statusType(bug.status)">{{ bug.status }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="优先级">
            <el-tag :type="priorityType(bug.priority)">{{ bug.priority }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建人">{{ bug.creator || '无' }}</el-descriptions-item>
          <el-descriptions-item label="处理人">{{ bug.handler || '无' }}</el-descriptions-item>
          <el-descriptions-item label="Bug类型">{{ bug.type || '无' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ bug.createTime || '无' }}</el-descriptions-item>
        </el-descriptions>
        <div v-if="allowedActions.length > 0" style="margin-top:16px">
          <el-button
            v-for="act in allowedActions"
            :key="act.target"
            :type="act.type"
            size="small"
            style="margin-right:8px"
            @click="handleStatusChange(act.target)"
          >
            {{ act.label }}
          </el-button>
        </div>
        <el-divider />
        <h4>描述</h4>
        <p>{{ bug.description || '无' }}</p>
        <el-divider />
        <h4>AI 智能分析</h4>
        <AIAnalysisPanel v-if="bug.id" :bug-id="bug.id" />
        <el-divider />
        <h4>AI测试建议</h4>
        <AITestPanel v-if="bug.id" :bug-id="bug.id" />
      </el-card>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getBugById, updateBugStatus } from '../api/bug'
import AIAnalysisPanel from '../components/AIAnalysisPanel.vue'
import AITestPanel from '../components/AITestPanel.vue'

const route = useRoute()
const router = useRouter()
const username = ref('')
const role = ref('')
const bug = ref({})
const loading = ref(true)

onMounted(async () => {
  username.value = localStorage.getItem('username') || ''
  role.value = localStorage.getItem('role') || ''
  await fetchBug()
})

async function fetchBug() {
  loading.value = true
  try {
    const res = await getBugById(route.params.id)
    if (res.code === 200) {
      bug.value = res.data || {}
      updateAllowedActions()
    } else {
      ElMessage.error(res.message || '获取详情失败')
    }
  } catch {
    ElMessage.error('获取Bug详情失败')
  } finally {
    loading.value = false
  }
}

const actionMap = {
  '待处理': [{ label: '开始处理', target: '处理中', type: 'primary' }],
  '处理中': [{ label: '标记已解决', target: '已解决', type: 'success' }],
  '已解决': [
    { label: '关闭', target: '关闭', type: '' },
    { label: '重新打开', target: '重新打开', type: 'warning' }
  ],
  '重新打开': [{ label: '继续处理', target: '处理中', type: 'primary' }],
  '关闭': []
}

const allowedActions = ref([])

function updateAllowedActions() {
  allowedActions.value = actionMap[bug.value?.status] || []
}

async function handleStatusChange(targetStatus) {
  try {
    const res = await updateBugStatus(route.params.id, targetStatus)
    if (res.code === 200) {
      ElMessage.success('状态已更新')
      await fetchBug()
    } else {
      ElMessage.error(res.message || '状态更新失败')
    }
  } catch {
    ElMessage.error('状态更新失败')
  }
}

function statusType(status) {
  const map = { '待处理': 'info', '处理中': 'warning', '已解决': 'success', '关闭': '', '重新打开': 'danger' }
  return map[status] || 'info'
}

function priorityType(priority) {
  const map = { '低': 'info', '中': 'warning', '高': 'danger' }
  return map[priority] || 'info'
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
h4 {
  margin: 0 0 10px;
}
p {
  margin: 0;
  line-height: 1.6;
}
</style>
