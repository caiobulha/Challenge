import { useState } from 'react'
import { createReceivable, priceReceivable } from '../services/receivableService'

const INITIAL_FORM = {
  type: 'DUPLICATA',
  faceValue: '',
  currency: 'BRL',
  dueDate: '',
  assignor: '',
}

// Taxa base configurada em application.properties (pricing.base-rate=0.0100)
const BASE_RATE = 0.01
const SPREADS = { DUPLICATA: 0.015, CHEQUE: 0.025 }

function formatNumber(value) {
  return Number(value).toLocaleString('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 4 })
}

function formatPercent(value) {
  return (Number(value) * 100).toFixed(2) + '%'
}

// Replica a fórmula do backend em tempo real: VP = VF / (1 + taxa + spread)^(prazo_meses)
// O resultado é apenas uma estimativa — o valor oficial vem do backend no momento do cadastro
function computeSimulation(form) {
  const fv = parseFloat(form.faceValue)
  if (!form.dueDate || !fv || fv <= 0) return null

  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const due = new Date(form.dueDate + 'T00:00:00')
  const termInDays = Math.floor((due - today) / 86400000)
  if (termInDays <= 0) return null

  const spread = SPREADS[form.type] ?? 0
  const prazoMeses = termInDays / 30
  const divisor = Math.pow(1 + BASE_RATE + spread, prazoMeses)
  const vp = fv / divisor

  return { vp, termInDays, spread }
}

export default function ReceivablesPage() {
  const [form, setForm] = useState(INITIAL_FORM)
  const [loading, setLoading] = useState(false)
  const [result, setResult] = useState(null)
  const [error, setError] = useState(null)

  const minDate = new Date(Date.now() + 86400000).toISOString().split('T')[0]
  const simulation = computeSimulation(form)

  function handleTypeChange(e)     { setForm(prev => ({ ...prev, type:      e.target.value })) }
  function handleAssignorChange(e)  { setForm(prev => ({ ...prev, assignor:  e.target.value })) }
  function handleFaceValueChange(e) { setForm(prev => ({ ...prev, faceValue: e.target.value })) }
  function handleCurrencyChange(e)  { setForm(prev => ({ ...prev, currency:  e.target.value })) }
  function handleDueDateChange(e)   { setForm(prev => ({ ...prev, dueDate:   e.target.value })) }

  async function handleSubmit(e) {
    e.preventDefault()
    setLoading(true)
    setError(null)
    setResult(null)

    try {
      const receivable = await createReceivable({
        type: form.type,
        faceValue: parseFloat(form.faceValue),
        currency: form.currency.toUpperCase(),
        dueDate: form.dueDate,
        assignor: form.assignor,
      })

      // Aciona a precificação — a API calcula VP = VF / (1 + taxa + spread)^(prazo_meses)
      // e retorna um snapshot imutável com todos os parâmetros usados no cálculo
      const transaction = await priceReceivable(receivable.id)
      setResult(transaction)
    } catch (err) {
      setError(err.response?.data?.message ?? 'Erro inesperado. Tente novamente.')
    } finally {
      setLoading(false)
    }
  }

  function handleReset() {
    setForm(INITIAL_FORM)
    setResult(null)
    setError(null)
  }

  return (
    <div>
      <h2 style={{ marginBottom: '1.5rem' }}>Cadastrar e Precificar Recebível</h2>

      <div style={{ display: 'flex', gap: '2rem', flexWrap: 'wrap', alignItems: 'flex-start' }}>
        <div style={{ flex: '0 0 420px', display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div className="card">
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Tipo</label>
                <select name="type" value={form.type} onChange={handleTypeChange} required>
                  <option value="DUPLICATA">DUPLICATA (spread 1,5%)</option>
                  <option value="CHEQUE">CHEQUE (spread 2,5%)</option>
                </select>
              </div>

              <div className="form-group">
                <label>Cedente</label>
                <input
                  name="assignor"
                  value={form.assignor}
                  onChange={handleAssignorChange}
                  placeholder="Empresa ABC Ltda"
                  required
                />
              </div>

              <div className="form-group">
                <label>Valor de Face</label>
                <input
                  name="faceValue"
                  type="number"
                  min="0.01"
                  step="0.01"
                  value={form.faceValue}
                  onChange={handleFaceValueChange}
                  placeholder="10000.00"
                  required
                />
              </div>

              <div style={{ display: 'flex', gap: '1rem' }}>
                <div className="form-group" style={{ flex: 1 }}>
                  <label>Moeda</label>
                  <select name="currency" value={form.currency} onChange={handleCurrencyChange}>
                    <option value="BRL">BRL</option>
                    <option value="USD">USD</option>
                    <option value="EUR">EUR</option>
                  </select>
                </div>
                <div className="form-group" style={{ flex: 2 }}>
                  <label>Vencimento</label>
                  <input
                    name="dueDate"
                    type="date"
                    value={form.dueDate}
                    onChange={handleDueDateChange}
                    min={minDate}
                    required
                  />
                </div>
              </div>

              <button type="submit" disabled={loading} style={{ width: '100%', marginTop: '0.5rem' }}>
                {loading ? 'Processando...' : 'Cadastrar e Precificar'}
              </button>
            </form>
          </div>

          {/* Simulação em tempo real — atualiza conforme o formulário é preenchido */}
          {simulation && !result && (
            <div className="card" style={{ borderLeft: '3px solid #6366f1' }}>
              <p style={{ fontSize: '0.7rem', color: '#9ca3af', marginBottom: '0.5rem', textTransform: 'uppercase', letterSpacing: '0.05em' }}>
                Simulação (estimativa)
              </p>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'baseline' }}>
                <span style={{ fontSize: '0.85rem', color: '#6b7280' }}>Valor Presente estimado</span>
                <span style={{ fontSize: '1.2rem', fontWeight: 700, color: '#6366f1' }}>
                  {form.currency} {formatNumber(simulation.vp)}
                </span>
              </div>
              <div style={{ display: 'flex', gap: '1.5rem', marginTop: '0.4rem', fontSize: '0.8rem', color: '#9ca3af' }}>
                <span>Prazo: {simulation.termInDays} dias</span>
                <span>Spread: {formatPercent(simulation.spread)}</span>
                <span>Taxa base: {formatPercent(BASE_RATE)}</span>
              </div>
            </div>
          )}
        </div>

        {error && (
          <div className="error-msg" style={{ flex: '1 1 300px', alignSelf: 'flex-start' }}>
            {error}
          </div>
        )}

        {result && (
          <div className="card" style={{ flex: '1 1 300px' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
              <h3 style={{ fontSize: '1rem', fontWeight: 600 }}>Resultado da Precificação</h3>
              <button className="secondary" onClick={handleReset} style={{ fontSize: '0.8rem', padding: '0.3rem 0.8rem' }}>
                Novo
              </button>
            </div>

            <table>
              <tbody>
                <tr>
                  <td>Valor de Face</td>
                  <td><strong>{result.currency} {formatNumber(result.faceValue)}</strong></td>
                </tr>
                <tr>
                  <td>Valor Presente</td>
                  <td><strong>{result.currency} {formatNumber(result.presentValue)}</strong></td>
                </tr>
                <tr>
                  <td>Spread</td>
                  <td>{formatPercent(result.spread)}</td>
                </tr>
                {result.currency !== 'BRL' && (
                  <tr>
                    <td>Taxa de Câmbio</td>
                    <td>1 {result.currency} = R$ {formatNumber(result.exchangeRateUsed)}</td>
                  </tr>
                )}
                <tr>
                  <td>Valor Líquido BRL</td>
                  <td><strong>R$ {formatNumber(result.netValueBrl)}</strong></td>
                </tr>
              </tbody>
            </table>

            <p style={{ fontSize: '0.75rem', color: '#9ca3af', marginTop: '0.75rem' }}>
              Calculado em {new Date(result.calculatedAt).toLocaleString('pt-BR')}
            </p>
          </div>
        )}
      </div>
    </div>
  )
}

