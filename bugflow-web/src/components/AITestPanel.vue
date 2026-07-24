<template>
  <div>
    <el-button
      type="success"
      size="small"
      :loading="loading"
      :disabled="loading"
      @click="handleGenerate"
    >
      {{ loading ? 'AI生成中...' : 'AI生成测试用例' }}
    </el-button>

    <el-button
      v-if="suggestion"
      type="primary"
      size="small"
      :loading="saving"
      :disabled="saving"
      style="margin-top:12px"
      @click="handleSave"
    >
      {{ saving ? '保存中...' : '保存为测试用例' }}
    </el-button>

    <el-collapse v-if="suggestion" style="margin-top:12px" accordion>
      <el-collapse-item title="测试目标" name="summary">
        <p style="margin:0;line-height:1.6">{{ suggestion.summary || '无' }}</p>
      </el-collapse-item>
      <el-collapse-item v-if="suggestion.testCases" title="测试用例" name="testCases">
        <p style="margin:0;line-height:1.6;white-space:pre-wrap">{{ suggestion.testCases }}</p>
      </el-collapse-item>
      <el-collapse-item v-if="suggestion.testStrategy" title="测试策略" name="testStrategy">
        <p style="margin:0;line-height:1.6;white-space:pre-wrap">{{ suggestion.testStrategy }}</p>
      </el-collapse-item>
      <el-collapse-item v-if="suggestion.edgeCases" title="边界情况" name="edgeCases">
        <p style="margin:0;line-height:1.6;white-space:pre-wrap">{{ suggestion.edgeCases }}</p>
      </el-collapse-item>
    </el-collapse>

    <p v-else-if="!loading && !suggestion" style="color:#999;font-size:13px;margin-top:8px">
      点击「AI生成测试用例」按钮获取测试建议
    </p>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { generateTestSuggestion, getTestSuggestion, saveTestCase } from '../api/ai-test'

const props = defineProps({
  bugId: { type: [Number, String], required: true }
})

const emit = defineEmits(['test-suggestion-done'])
const loading = ref(false)
const saving = ref(false)
const suggestion = ref(null)

async function handleGenerate() {
  loading.value = true
  try {
    const res = await generateTestSuggestion(props.bugId)
    if (res.code === 200) {
      suggestion.value = res.data || {}
      ElMessage.success('测试用例生成完成')
      emit('test-suggestion-done', res.data)
    } else {
      ElMessage.error(res.message || '生成失败')
    }
  } catch {
    ElMessage.error('生成测试用例请求失败')
  } finally {
    loading.value = false
  }
}

async function handleSave() {
  saving.value = true
  try {
    const res = await saveTestCase({
      bugId: props.bugId,
      caseName: suggestion.value.summary || '',
      precondition: suggestion.value.testStrategy || '',
      steps: suggestion.value.testCases || '',
      expectedResult: suggestion.value.edgeCases || ''
    })
    if (res.code === 200) {
      ElMessage.success('保存成功')
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

async function fetchSuggestion() {
  try {
    const res = await getTestSuggestion(props.bugId)
    if (res.code === 200 && res.data) {
      suggestion.value = res.data
    }
  } catch {
    // 没有测试建议，忽略
  }
}

fetchSuggestion()
</script>

<style scoped>
.el-collapse-item p {
  font-size: 13px;
}
</style>