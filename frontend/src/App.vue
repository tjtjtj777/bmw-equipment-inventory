<script setup>
import { onMounted, ref } from 'vue'
import { fetchInventory, submitStocktake } from './api'

const areaName = ref('')
const items = ref([])
const counts = ref({})
const rowErrors = ref({})
const generalErrors = ref([])
const results = ref(null)
const loading = ref(true)
const submitting = ref(false)
const loadError = ref('')

onMounted(load)

async function load() {
  loading.value = true
  loadError.value = ''
  try {
    const data = await fetchInventory()
    areaName.value = data.areaName
    items.value = data.items
    counts.value = Object.fromEntries(data.items.map((item) => [item.itemCode, '']))
  } catch (error) {
    loadError.value = error.message
  } finally {
    loading.value = false
  }
}

function isBlank(itemCode) {
  return !String(counts.value[itemCode] ?? '').trim()
}

function onCountChanged(itemCode) {
  if (rowErrors.value[itemCode]) {
    delete rowErrors.value[itemCode]
  }
  generalErrors.value = []
  results.value = null
}

function validate() {
  const errors = {}
  for (const item of items.value) {
    const raw = String(counts.value[item.itemCode] ?? '').trim()
    if (raw === '') {
      errors[item.itemCode] = '未盘点，请填写实盘数量'
    } else if (!/^\d+$/.test(raw)) {
      errors[item.itemCode] = '实盘数量必须为大于等于 0 的整数'
    } else if (raw.length > 1 && raw.startsWith('0')) {
      errors[item.itemCode] = '实盘数量不能有前导 0（如 09 请填写 9）'
    }
  }
  rowErrors.value = errors
  return Object.keys(errors).length === 0
}

async function submit() {
  if (submitting.value) {
    return
  }
  results.value = null
  generalErrors.value = []
  if (!validate()) {
    return
  }

  submitting.value = true
  try {
    results.value = await submitStocktake(counts.value)
  } catch (error) {
    const details = error.details || []
    const fieldErrors = {}
    const general = []

    for (const detail of details) {
      if (detail.itemCode) {
        fieldErrors[detail.itemCode] = fieldErrors[detail.itemCode]
          ? `${fieldErrors[detail.itemCode]}；${detail.message}`
          : detail.message
      } else {
        general.push(detail.message)
      }
    }

    rowErrors.value = { ...rowErrors.value, ...fieldErrors }
    if (Object.keys(fieldErrors).length === 0) {
      general.push(error.message)
    }
    generalErrors.value = general
  } finally {
    submitting.value = false
  }
}

function reset() {
  counts.value = Object.fromEntries(items.value.map((item) => [item.itemCode, '']))
  rowErrors.value = {}
  generalErrors.value = []
  results.value = null
}

function formatDifference(difference) {
  return difference > 0 ? `+${difference}` : String(difference)
}

function outcomeClass(result) {
  return {
    SURPLUS: 'badge-surplus',
    SHORTAGE: 'badge-shortage',
    MATCH: 'badge-match'
  }[result]
}

function differenceClass(difference) {
  if (difference > 0) {
    return 'diff-surplus'
  }
  if (difference < 0) {
    return 'diff-shortage'
  }
  return 'diff-match'
}
</script>

<template>
  <main class="page">
    <header class="page-header">
      <h1>器具盘点</h1>
      <p class="subtitle">{{ areaName || '库存加载中…' }}</p>
    </header>

    <p v-if="loading" class="hint">加载库存中…</p>

    <div v-else-if="loadError" class="alert alert-error" role="alert">
      <span>无法加载库存：{{ loadError }}</span>
      <button class="btn btn-ghost" type="button" @click="load">重试</button>
    </div>

    <template v-else>
      <div v-if="generalErrors.length" class="alert alert-error" role="alert">
        <ul>
          <li v-for="(message, index) in generalErrors" :key="index">{{ message }}</li>
        </ul>
      </div>

      <section class="card">
        <table class="data-table">
          <thead>
            <tr>
              <th>器具编号</th>
              <th>器具名称</th>
              <th class="numeric">系统库存</th>
              <th>实盘数量</th>
              <th>状态</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in items" :key="item.itemCode">
              <td class="code">{{ item.itemCode }}</td>
              <td>{{ item.itemName }}</td>
              <td class="numeric">{{ item.systemQuantity }}</td>
              <td>
                <input
                  v-model="counts[item.itemCode]"
                  :data-code="item.itemCode"
                  type="text"
                  inputmode="numeric"
                  autocomplete="off"
                  placeholder="未盘点"
                  :aria-label="`${item.itemName}实盘数量`"
                  :disabled="submitting"
                  @input="onCountChanged(item.itemCode)"
                />
                <p v-if="rowErrors[item.itemCode]" class="field-error">
                  {{ rowErrors[item.itemCode] }}
                </p>
              </td>
              <td>
                <span v-if="isBlank(item.itemCode)" class="badge badge-muted">未盘点</span>
                <span v-else class="badge badge-filled">已录入</span>
              </td>
            </tr>
          </tbody>
        </table>

        <div class="actions">
          <button
            class="btn btn-primary"
            type="button"
            data-testid="submit"
            :disabled="submitting"
            @click="submit"
          >
            {{ submitting ? '提交中…' : '提交盘点' }}
          </button>
          <button class="btn btn-ghost" type="button" :disabled="submitting" @click="reset">
            重置
          </button>
        </div>
      </section>

      <section v-if="results" class="card" data-testid="results">
        <h2>盘点结果</h2>
        <table class="data-table">
          <thead>
            <tr>
              <th>器具编号</th>
              <th>器具名称</th>
              <th class="numeric">系统库存</th>
              <th class="numeric">实盘数量</th>
              <th class="numeric">差异数量</th>
              <th>盘点结果</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in results.results" :key="row.itemCode" :data-result="row.result">
              <td class="code">{{ row.itemCode }}</td>
              <td>{{ row.itemName }}</td>
              <td class="numeric">{{ row.systemQuantity }}</td>
              <td class="numeric">{{ row.countedQuantity }}</td>
              <td class="numeric" :class="differenceClass(row.difference)">
                {{ formatDifference(row.difference) }}
              </td>
              <td>
                <span class="badge" :class="outcomeClass(row.result)">
                  {{ row.resultLabel }}
                </span>
              </td>
            </tr>
          </tbody>
        </table>
      </section>
    </template>
  </main>
</template>
