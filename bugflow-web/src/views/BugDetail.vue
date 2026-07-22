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
        <el-divider />
        <h4>描述</h4>
        <p>{{ bug.description || '无' }}</p>
      </el-card>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getBugById } from '../api/bug'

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
    } else {
      ElMessage.error(res.message || '获取详情失败')
    }
  } catch {
    ElMessage.error('获取Bug详情失败')
  } finally {
    loading.value = false
  }
}

function statusType(status) {
  const map = { '待处理': 'info', '处理中': 'warning', '已解决': 'success', '关闭': '' }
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
