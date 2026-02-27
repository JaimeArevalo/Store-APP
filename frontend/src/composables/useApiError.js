export function useApiError(error) {
  if (!error) return { message: '', type: 'unknown' }
  const msg = error.message || error
  const status = error.response?.status
  const errors = error.response?.data?.errors
  const detail = errors?.[0]?.detail

  let type = 'unknown'
  if (status === 404) type = 'not_found'
  else if (status === 409) type = 'conflict'
  else if (status === 422) type = 'validation'
  else if (status === 503) type = 'unavailable'
  else if (error.code === 'ECONNABORTED' || msg?.includes('timeout')) type = 'timeout'

  return {
    message: detail || msg || 'Error desconocido',
    type,
  }
}
