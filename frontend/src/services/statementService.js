import api from './api'

export async function getStatements({ startDate, endDate, assignor, currency, page, pageSize = 10 }) {
  const params = { page, pageSize }
  if (startDate) params.startDate = startDate
  if (endDate)   params.endDate   = endDate
  if (assignor)  params.assignor  = assignor
  if (currency)  params.currency  = currency

  const res = await api.get('/statements', { params })
  return res.data
}
