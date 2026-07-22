<template>
  <el-container>
    <el-header>
      <span>BugFlow 管理系统</span>
      <span style="float:right">
        {{ username }}（{{ role }}）
        <el-button type="primary" size="small" @click="$router.push('/bug/create')" style="margin-right:10px">新增Bug</el-button>
        <el-button type="danger" size="small" @click="handleLogout">退出</el-button>
      </span>
    </el-header>
    <el-main>
      <el-table :data="bugs" v-loading="loading" empty-text="暂无数据" stripe style="width:100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="标题" min-width="160" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="80">
          <template #default="{ row }">
            <el-tag :type="priorityType(row.priority)">{{ row.priority }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="creator" label="创建人" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="$router.push('/bug/detail/' + row.id)">详情</el-button>
            <el-popconfirm title="确认删除?" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getBugs, deleteBug } from '../api/bug'

const router = useRouter()
const username = ref('')
const role = ref('')
const bugs = ref([])
const loading = ref(false)

onMounted(() => {
  username.value = localStorage.getItem('username') || ''
  role.value = localStorage.getItem('role') || ''
  fetchBugs()
})

async function fetchBugs() {
  loading.value = true
  try {
    const res = await getBugs()
    if (res.code === 200) {
      bugs.value = res.data || []
    } else {
      ElMessage.error(res.message)
    }
  } catch {
    ElMessage.error('获取Bug列表失败')
  } finally {
    loading.value = false
  }
}

async function handleDelete(id) {
  try {
    const res = await deleteBug(id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchBugs()
    } else {
      ElMessage.error(res.message)
    }
  } catch {
    ElMessage.error('删除失败')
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
</style>
