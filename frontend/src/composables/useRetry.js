import { ref, computed } from 'vue'

export function useRetry(maxRetries = 3) {
  const retryCount = ref(0)
  const isRetrying = ref(false)
  const maxRetriesVal = maxRetries

  const canRetry = computed(() => retryCount.value < maxRetriesVal)

  async function retryWithBackoff(fn) {
    if (retryCount.value >= maxRetriesVal) throw new Error('Max retries exceeded')
    isRetrying.value = true
    try {
      const result = await fn()
      retryCount.value = 0
      return result
    } catch (e) {
      retryCount.value++
      const delay = Math.pow(2, retryCount.value) * 1000
      await new Promise((r) => setTimeout(r, delay))
      throw e
    } finally {
      isRetrying.value = false
    }
  }

  function reset() {
    retryCount.value = 0
    isRetrying.value = false
  }

  return {
    retryCount,
    isRetrying,
    canRetry,
    maxRetries: maxRetriesVal,
    retryWithBackoff,
    reset,
  }
}
