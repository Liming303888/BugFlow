<template>
  <div>
    <el-button
      type="info"
      size="small"
      :loading="loading"
      :disabled="loading"
      @click="handleAnalyze"
    >
      {{ loading ? 'AI分析中...' : 'AI分析' }}
    </el-button>

    <el-collapse v-if="analysis" style="margin-top:12px" accordion>
      <el-collapse-item title="总结摘要" name="summary">
        <p style="margin:0;line-height:1.6">{{ analysis.summary || '无' }}</p>
      </el-collapse-item>
      <el-collapse-item v-if="analysis.reason" title="根因分析" name="reason">
        <p style="margin:0;line-height:1.6;white-space:pre-wrap">{{ analysis.reason }}</p>
      </el-collapse-item>
      <el-collapse-item v-if="analysis.suggestion" title="修复建议" name="suggestion">
        <p style="margin:0;line-height:1.6;white-space:pre-wrap">{{ analysis.suggestion }}</p>
      </el-collapse-item>
      <el-collapse-item v-if="analysis.priority" title="优先级建议" name="priority">
        <p style="margin:0;line-height:1.6;white-space:pre-wrap">{{ analysis.priority }}</p>
      </el-collapse-item>
    </el-collapse>

    <p v-else-if="!loading && !analysis" style="color:#999;font-size:13px;margin-top:8px">
      点击「AI分析」按钮获取智能分析
    </p>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { analyzeBug, getAnalysis } from '../api/ai'

const props = defineProps({
  bugId: { type: [Number, String], required: true }
})

const emit = defineEmits(['analysis-done'])
const loading = ref(false)
const analysis = ref(null)

function mapAnalysis(data) {
  if (!data) return null
  return {
    summary: data.summary,
    reason: data.rootCause,
    suggestion: data.suggestion,
    priority: data.prioritySuggestion
  }
}

async function handleAnalyze() {
  loading.value = true
  try {
    const res = await analyzeBug(props.bugId)
    if (res.code === 200) {
      analysis.value = mapAnalysis(res.data)
      ElMessage.success('AI分析完成')
      emit('analysis-done', res.data)
    } else {
      ElMessage.error(res.message || 'AI分析失败')
    }
  } catch {
    ElMessage.error('AI分析请求失败')
  } finally {
    loading.value = false
  }
}

async function fetchAnalysis() {
  try {
    const res = await getAnalysis(props.bugId)
    if (res.code === 200 && res.data) {
      analysis.value = mapAnalysis(res.data)
    }
  } catch {
    // 没有分析结果，忽略
  }
}

fetchAnalysis()
</script>

<style scoped>
.el-collapse-item p {
  font-size: 13px;
}
</style>