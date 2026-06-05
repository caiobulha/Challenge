import { useState, useEffect } from 'react'
import { getCurrentRates, updateRate } from '../services/exchangeRateService'

const INITIAL_FORM = { fromCurrency: 'USD', toCurrency: 'BRL', rate: '' }

function formatNumber(value) {
  return Number(value).toLocaleString('pt-BR', { minimumFractionDigits: 4, maximumFractionDigits: 6 })
}

export default function ExchangeRatesPage() {
  const [rates, setRates]     = useState([])
  const [form, setForm]       = useState(INITIAL_FORM)
  const [loading, setLoading] = useState(false)
  const [error, setError]     = useState(null)
  const [success, setSuccess] = useState(false)

  useEffect(() => { loadRates() }, [])

  async function loadRates() {
    try {
      const data = await getCurrentRates()
      // A API retorna um objeto quando filtrado por par, ou array quando sem filtro
      setRates(Array.isArray(data) ? data : [data])
    } catch {
      // Se não houver taxas cadastradas, mantém lista vazia sem exibir erro
    }
  }

  function handleFromChange(e)  { setForm(prev => ({ ...prev, fromCurrency: e.target.value.toUpperCase() })) }
  function handleToChange(e)    { setForm(prev => ({ ...prev, toCurrency:   e.target.value.toUpperCase() })) }
  function handleRateChange(e)  { setForm(prev => ({ ...prev, rate:         e.target.value })) }

  async function handleSubmit(e) {
    e.preventDefault()
    setLoading(true)
    setError(null)
    setSuccess(false)

    try {
      await updateRate({ ...form, rate: parseFloat(form.rate) })
      setSuccess(true)
      setForm(INITIAL_FORM)
      await loadRates() // atualiza a tabela após inserir nova taxa
    } catch (err) {
      setError(err.response?.data?.message ?? 'Erro ao atualizar taxa.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div>
      <h2 style={{ marginBottom: '1.5rem' }}>Taxas de Câmbio</h2>

      <div style={{ display: 'flex', gap: '2rem', flexWrap: 'wrap', alignItems: 'flex-start' }}>
        <div className="card" style={{ flex: '0 0 360px' }}>
          <h3 style={{ fontSize: '1rem', fontWeight: 600, marginBottom: '1rem' }}>Registrar Nova Taxa</h3>

          <form onSubmit={handleSubmit}>
            <div style={{ display: 'flex', gap: '1rem' }}>
              <div className="form-group" style={{ flex: 1 }}>
                <label>De</label>
                <input value={form.fromCurrency} onChange={handleFromChange} maxLength={3} placeholder="USD" required />
              </div>
              <div className="form-group" style={{ flex: 1 }}>
                <label>Para</label>
                <input value={form.toCurrency} onChange={handleToChange} maxLength={3} placeholder="BRL" required />
              </div>
            </div>

            <div className="form-group">
              <label>Taxa (1 {form.fromCurrency} = ? {form.toCurrency})</label>
              <input
                type="number"
                min="0.000001"
                step="any"
                value={form.rate}
                onChange={handleRateChange}
                placeholder="5.7823"
                required
              />
            </div>

            {error   && <div className="error-msg">{error}</div>}
            {success && <div style={{ color: '#065f46', background: '#d1fae5', border: '1px solid #6ee7b7', borderRadius: 6, padding: '0.5rem 0.75rem', marginBottom: '1rem', fontSize: '0.85rem' }}>Taxa registrada com sucesso.</div>}

            <button type="submit" disabled={loading} style={{ width: '100%' }}>
              {loading ? 'Registrando...' : 'Registrar'}
            </button>
          </form>
        </div>

        <div style={{ flex: '1 1 300px' }}>
          <h3 style={{ fontSize: '1rem', fontWeight: 600, marginBottom: '1rem' }}>Taxas Atuais</h3>
          {rates.length === 0 ? (
            <p style={{ color: '#9ca3af', fontSize: '0.875rem' }}>Nenhuma taxa cadastrada.</p>
          ) : (
            <table>
              <thead>
                <tr>
                  <th>Par</th>
                  <th>Taxa</th>
                  <th>Registrado em</th>
                </tr>
              </thead>
              <tbody>
                {rates.map(r => (
                  <tr key={r.id}>
                    <td><strong>{r.fromCurrency} → {r.toCurrency}</strong></td>
                    <td>1 {r.fromCurrency} = {formatNumber(r.rate)} {r.toCurrency}</td>
                    <td>{new Date(r.recordedAt).toLocaleString('pt-BR')}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </div>
  )
}
