// 通用列表查询 Composable：统一管理 loading / 分页 / 数据
import { ref, reactive } from 'vue'

interface UseTableOptions<Q> {
  query: Q
  fetchData: (params: Q) => Promise<{ list: any[]; total: number; page: number; pageSize: number }>
  immediate?: boolean
}

export function useTable<T = any, Q extends Record<string, any> = Record<string, any>>(options: UseTableOptions<Q>) {
  const { query: initialQuery, fetchData, immediate = true } = options

  const loading = ref(false)
  const list = ref<T[]>([]) as any
  const total = ref(0)
  const query = reactive<Q>({ ...initialQuery }) as Q

  const load = async () => {
    loading.value = true
    try {
      const res = await fetchData(query)
      list.value = res.list
      total.value = res.total
    } finally {
      loading.value = false
    }
  }

  const handleSearch = () => {
    ;(query as any).page = 1
    load()
  }

  const handleReset = (resetQuery: Partial<Q> = {}) => {
    Object.assign(query, { ...initialQuery, ...resetQuery })
    ;(query as any).page = 1
    load()
  }

  const handlePageChange = (page: number) => {
    ;(query as any).page = page
    load()
  }

  const handleSizeChange = (size: number) => {
    ;(query as any).pageSize = size
    ;(query as any).page = 1
    load()
  }

  if (immediate) {
    load()
  }

  return {
    loading,
    list,
    total,
    query,
    load,
    handleSearch,
    handleReset,
    handlePageChange,
    handleSizeChange,
  }
}
