async function request(url, options) {
  const response = await fetch(url, options)

  let body = null
  try {
    body = await response.json()
  } catch {
    // 非 JSON 响应（如代理转发失败），保持 body 为 null
  }

  if (!response.ok) {
    const error = new Error(body?.message || `请求失败（HTTP ${response.status}）`)
    error.code = body?.code
    error.details = body?.errors || []
    throw error
  }
  return body
}

export function fetchInventory() {
  return request('/api/inventory')
}

/**
 * @param {Record<string, string>} counts 器具编号 -> 实盘数量（已通过前端校验的数字字符串）
 */
export function submitStocktake(counts) {
  return request('/api/stocktake', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      items: Object.entries(counts).map(([itemCode, raw]) => ({
        itemCode,
        countedQuantity: Number(raw)
      }))
    })
  })
}
