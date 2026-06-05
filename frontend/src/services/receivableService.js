import api from './api'

export async function createReceivable(data) {
  const res = await api.post('/receivables', data)
  return res.data
}

export async function priceReceivable(id) {
  const res = await api.post(`/receivables/${id}/price`)
  return res.data
}
