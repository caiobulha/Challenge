import { useState } from 'react'
import { createReceivable, priceReceivable } from '../services/receivableService'

// Estado inicial do formulário — separado do componente para facilitar o reset
const INITIAL_FORM = {
  type: 'DUPLICATA',
  faceValue: '',
  currency: 'BRL',
  dueDate: '',
  assignor: '',
}

// Formata número para exibição em pt-BR (ex: 9756.0978 → "9.756,0978")
function formatNumber(value) {
  return Number(value).toLocaleString('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 4 })
}

// Converte o spread retornado pela API (decimal) para porcentagem (ex: 0.015 → "1.50%")
function formatPercent(value) {
  return (Number(value) * 100).toFixed(2) + '%'
}

export default function ReceivablesPage() {
  const [form, setForm] = useState(INITIAL_FORM)
  const [loading, setLoading] = useState(false)
  const [result, setResult] = useState(null)
  const [error, setError] = useState(null)

  // A API exige dueDate estritamente futuro — o atributo min do input já bloqueia datas passadas no browser
  const minDate = new Date(Date.now() + 86400000).toISOString().split('T')[0]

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
      // Passo 1: cria o recebível com status PENDING
      const receivable = await createReceivable({
        type: form.type,
        faceValue: parseFloat(form.faceValue),
        currency: form.currency.toUpperCase(),
        dueDate: form.dueDate,
        assignor: form.assignor,
      })

      // Passo 2: aciona a precificação — a API calcula VP = VF / (1 + (taxa + spread) × prazo / 360)
      // e retorna um snapshot imutável com todos os parâmetros usados no cálculo
      const transaction = await priceReceivable(receivable.id)
      setResult(transaction)
    } catch (err) {
      // err.response?.data?.message vem do GlobalExceptionHandler do backend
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

      {/* Layout em linha: formulário à esquerda, resultado à direita quando disponível */}
      <div style={{ display: 'flex', gap: '2rem', flexWrap: 'wrap', alignItems: 'flex-start' }}>
        <div className="card" style={{ flex: '0 0 420px' }}>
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
                {/* Taxa de câmbio só aparece quando a moeda do recebível não é BRL */}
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
