import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getCategories } from '@/api/category'

export const useCategoryStore = defineStore('category', () => {
  const categories = ref([])
  const loaded = ref(false)

  async function fetchCategories() {
    if (loaded.value && categories.value.length > 0) return
    try {
      const res = await getCategories()
      categories.value = res.data || []
      loaded.value = true
    } catch (e) {
      // 加载失败，下次可以重试
      loaded.value = false
    }
  }

  function getCategoryName(value) {
    const found = categories.value.find(c => c.categoryName === value)
    return found ? found.categoryName : value
  }

  return { categories, loaded, fetchCategories, getCategoryName }
})
