import api from './api'

export async function getCurrentRates() {
  const res = await api.get('/exchange-rates/current')
  return res.data
}

export async function updateRate({ fromCurrency, toCurrency, rate }) {
  const res = await api.put('/exchange-rates', { fromCurrency, toCurrency, rate })
  return res.data
}
