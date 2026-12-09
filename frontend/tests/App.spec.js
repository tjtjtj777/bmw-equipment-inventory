import { mount, flushPromises } from '@vue/test-utils'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from '../src/App.vue'

const INVENTORY = {
  areaName: '器具暂存区',
  items: [
    { itemCode: 'BIN-001', itemName: '小型周转箱', systemQuantity: 100 },
    { itemCode: 'BIN-002', itemName: '标准托盘', systemQuantity: 40 },
    { itemCode: 'BIN-003', itemName: '可折叠容器', systemQuantity: 0 }
  ]
}

const SUCCESS_RESULT = {
  areaName: '器具暂存区',
  results: [
    {
      itemCode: 'BIN-001',
      itemName: '小型周转箱',
      systemQuantity: 100,
      countedQuantity: 95,
      difference: -5,
      result: 'SHORTAGE',
      resultLabel: '盘亏'
    },
    {
      itemCode: 'BIN-002',
      itemName: '标准托盘',
      systemQuantity: 40,
      countedQuantity: 46,
      difference: 6,
      result: 'SURPLUS',
      resultLabel: '盘盈'
    },
    {
      itemCode: 'BIN-003',
      itemName: '可折叠容器',
      systemQuantity: 0,
      countedQuantity: 0,
      difference: 0,
      result: 'MATCH',
      resultLabel: '一致'
    }
  ]
}

function jsonResponse(body, status = 200) {
  return {
    ok: status >= 200 && status < 300,
    status,
    json: () => Promise.resolve(body)
  }
}

async function mountApp(fetchMock) {
  vi.stubGlobal('fetch', fetchMock)
  const wrapper = mount(App)
  await flushPromises()
  return wrapper
}

async function fill(wrapper, values) {
  for (const [itemCode, value] of Object.entries(values)) {
    await wrapper.get(`input[data-code="${itemCode}"]`).setValue(value)
  }
}

async function clickSubmit(wrapper) {
  await wrapper.get('[data-testid="submit"]').trigger('click')
  await flushPromises()
}

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('App 盘点页面', () => {
  it('加载并展示库存，初始状态显示未盘点', async () => {
    const fetchMock = vi.fn().mockResolvedValueOnce(jsonResponse(INVENTORY))
    const wrapper = await mountApp(fetchMock)

    expect(fetchMock).toHaveBeenCalledTimes(1)
    expect(fetchMock).toHaveBeenCalledWith('/api/inventory', undefined)
    expect(wrapper.text()).toContain('器具暂存区')
    expect(wrapper.text()).toContain('BIN-001')
    expect(wrapper.text()).toContain('小型周转箱')
    expect(wrapper.text()).toContain('BIN-002')
    expect(wrapper.text()).toContain('BIN-003')
    expect(wrapper.findAll('input')).toHaveLength(3)
    expect(wrapper.findAll('.badge-muted')).toHaveLength(3)
  })

  it('存在未填写项时拦截提交并提示原因', async () => {
    const fetchMock = vi.fn().mockResolvedValueOnce(jsonResponse(INVENTORY))
    const wrapper = await mountApp(fetchMock)

    await fill(wrapper, { 'BIN-001': '95', 'BIN-002': '46' })
    await clickSubmit(wrapper)

    expect(fetchMock).toHaveBeenCalledTimes(1)
    expect(wrapper.text()).toContain('未盘点，请填写实盘数量')
    expect(wrapper.find('[data-testid="results"]').exists()).toBe(false)
  })

  it('负数不能提交', async () => {
    const fetchMock = vi.fn().mockResolvedValueOnce(jsonResponse(INVENTORY))
    const wrapper = await mountApp(fetchMock)

    await fill(wrapper, { 'BIN-001': '95', 'BIN-002': '-1', 'BIN-003': '0' })
    await clickSubmit(wrapper)

    expect(fetchMock).toHaveBeenCalledTimes(1)
    expect(wrapper.text()).toContain('实盘数量必须为大于等于 0 的整数')
  })

  it('非整数不能提交', async () => {
    const fetchMock = vi.fn().mockResolvedValueOnce(jsonResponse(INVENTORY))
    const wrapper = await mountApp(fetchMock)

    await fill(wrapper, { 'BIN-001': '95', 'BIN-002': '1.5', 'BIN-003': '0' })
    await clickSubmit(wrapper)

    expect(fetchMock).toHaveBeenCalledTimes(1)
    expect(wrapper.text()).toContain('实盘数量必须为大于等于 0 的整数')
  })

  it('带前导 0 的输入（如 09）不能提交', async () => {
    const fetchMock = vi.fn().mockResolvedValueOnce(jsonResponse(INVENTORY))
    const wrapper = await mountApp(fetchMock)

    await fill(wrapper, { 'BIN-001': '09', 'BIN-002': '46', 'BIN-003': '0' })
    await clickSubmit(wrapper)

    expect(fetchMock).toHaveBeenCalledTimes(1)
    expect(wrapper.text()).toContain('实盘数量不能有前导 0')
  })

  it('全部填写合法（含 0）时提交并展示盘盈/盘亏/一致', async () => {
    const fetchMock = vi
      .fn()
      .mockResolvedValueOnce(jsonResponse(INVENTORY))
      .mockResolvedValueOnce(jsonResponse(SUCCESS_RESULT))

    const wrapper = await mountApp(fetchMock)

    await fill(wrapper, { 'BIN-001': '95', 'BIN-002': '46', 'BIN-003': '0' })
    expect(wrapper.findAll('.badge-filled')).toHaveLength(3)
    await clickSubmit(wrapper)

    expect(fetchMock).toHaveBeenCalledTimes(2)
    const [url, options] = fetchMock.mock.calls[1]
    expect(url).toBe('/api/stocktake')
    expect(options.method).toBe('POST')
    expect(JSON.parse(options.body)).toEqual({
      items: [
        { itemCode: 'BIN-001', countedQuantity: 95 },
        { itemCode: 'BIN-002', countedQuantity: 46 },
        { itemCode: 'BIN-003', countedQuantity: 0 }
      ]
    })

    const results = wrapper.get('[data-testid="results"]')
    expect(results.text()).toContain('盘亏')
    expect(results.text()).toContain('-5')
    expect(results.text()).toContain('盘盈')
    expect(results.text()).toContain('+6')
    expect(results.text()).toContain('一致')
  })

  it('展示后端返回的按器具校验错误', async () => {
    const fetchMock = vi
      .fn()
      .mockResolvedValueOnce(jsonResponse(INVENTORY))
      .mockResolvedValueOnce(
        jsonResponse(
          {
            code: 'VALIDATION_ERROR',
            message: '盘点数据校验失败',
            errors: [{ itemCode: 'BIN-003', message: '未填写实盘数量' }]
          },
          400
        )
      )

    const wrapper = await mountApp(fetchMock)
    await fill(wrapper, { 'BIN-001': '95', 'BIN-002': '46', 'BIN-003': '0' })
    await clickSubmit(wrapper)

    expect(wrapper.text()).toContain('未填写实盘数量')
    expect(wrapper.find('[data-testid="results"]').exists()).toBe(false)
  })

  it('展示后端返回的格式错误（如非整数）', async () => {
    const fetchMock = vi
      .fn()
      .mockResolvedValueOnce(jsonResponse(INVENTORY))
      .mockResolvedValueOnce(
        jsonResponse(
          {
            code: 'INVALID_FORMAT',
            message: '请求数据格式错误：实盘数量必须为大于等于 0 的整数',
            errors: []
          },
          400
        )
      )

    const wrapper = await mountApp(fetchMock)
    await fill(wrapper, { 'BIN-001': '95', 'BIN-002': '46', 'BIN-003': '0' })
    await clickSubmit(wrapper)

    expect(wrapper.text()).toContain('请求数据格式错误')
    expect(wrapper.find('[data-testid="results"]').exists()).toBe(false)
  })
})
