import { useState, useEffect } from 'react'
import { getStatements } from '../services/statementService'

const INITIAL_FILTERS = { startDate: '', endDate: '', assignor: '', currency: '' }
const PAGE_SIZE = 10

function formatNumber(value) {
  return Number(value).toLocaleString('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 4 })
}

function formatPercent(value) {
  return (Number(value) * 100).toFixed(2) + '%'
}

export default function StatementsPage() {
  // `filters` = estado do formulário (enquanto o usuário digita)
  // `appliedFilters` = filtros que de fato disparam a busca (aplicados ao clicar em "Filtrar")
  const [filters, setFilters]               = useState(INITIAL_FILTERS)
  const [appliedFilters, setAppliedFilters] = useState(INITIAL_FILTERS)
  const [page, setPage]   = useState(0)
  const [data, setData]   = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError]     = useState(null)

  // Recarrega sempre que a página ou os filtros aplicados mudarem
  useEffect(() => {
    async function load() {
      setLoading(true)
      setError(null)
      try {
        const result = await getStatements({ ...appliedFilters, page, pageSize: PAGE_SIZE })
        setData(result)
      } catch (err) {
        setError(err.response?.data?.message ?? 'Erro ao carregar transações.')
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [page, appliedFilters])

  function handleStartDateChange(e) { setFilters(prev => ({ ...prev, startDate: e.target.value })) }
  function handleEndDateChange(e)   { setFilters(prev => ({ ...prev, endDate:   e.target.value })) }
  function handleAssignorChange(e)  { setFilters(prev => ({ ...prev, assignor:  e.target.value })) }
  function handleCurrencyChange(e)  { setFilters(prev => ({ ...prev, currency:  e.target.value })) }

  function handleApplyFilters(e) {
    e.preventDefault()
    setPage(0) // volta para a primeira página ao aplicar novos filtros
    setAppliedFilters(filters)
  }

  function handleClearFilters() {
    setFilters(INITIAL_FILTERS)
    setPage(0)
    setAppliedFilters(INITIAL_FILTERS)
  }

  return (
    <div>
      <h2 style={{ marginBottom: '1.5rem' }}>Extrato de Transações</h2>

      <div className="card" style={{ marginBottom: '1.5rem' }}>
        <form onSubmit={handleApplyFilters} style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap', alignItems: 'flex-end' }}>
          <div className="form-group" style={{ margin: 0, flex: 1 }}>
            <label>Data inicial</label>
            <input type="date" value={filters.startDate} onChange={handleStartDateChange} />
          </div>
          <div className="form-group" style={{ margin: 0, flex: 1 }}>
            <label>Data final</label>
            <input type="date" value={filters.endDate} onChange={handleEndDateChange} />
          </div>
          <div className="form-group" style={{ margin: 0, flex: 2 }}>
            <label>Cedente</label>
            <input type="text" value={filters.assignor} onChange={handleAssignorChange} placeholder="Busca parcial..." />
          </div>
          <div className="form-group" style={{ margin: 0, flex: 1 }}>
            <label>Moeda</label>
            <select value={filters.currency} onChange={handleCurrencyChange}>
              <option value="">Todas</option>
              <option value="BRL">BRL</option>
              <option value="USD">USD</option>
              <option value="EUR">EUR</option>
            </select>
          </div>
          <div style={{ display: 'flex', gap: '0.5rem' }}>
            <button type="submit">Filtrar</button>
            <button type="button" className="secondary" onClick={handleClearFilters}>Limpar</button>
          </div>
        </form>
      </div>

      {error && <div className="error-msg">{error}</div>}
      {loading && <p style={{ color: '#6b7280' }}>Carregando...</p>}

      {!loading && data && (
        <>
          <table>
            <thead>
              <tr>
                <th>Cedente</th>
                <th>Tipo</th>
                <th>Moeda</th>
                <th>Valor de Face</th>
                <th>Valor Presente</th>
                <th>Spread</th>
                <th>Taxa de Câmbio</th>
                <th>Líquido BRL</th>
                <th>Calculado em</th>
              </tr>
            </thead>
            <tbody>
              {data.content.length === 0 ? (
                <tr>
                  <td colSpan={8} style={{ textAlign: 'center', color: '#9ca3af', padding: '2rem' }}>
                    Nenhuma transação encontrada.
                  </td>
                </tr>
              ) : (
                data.content.map(row => (
                  <tr key={row.transactionId}>
                    <td>{row.assignor}</td>
                    <td>
                      <span className={`badge ${row.receivableType === 'DUPLICATA' ? 'badge-pending' : 'badge-priced'}`}>
                        {row.receivableType}
                      </span>
                    </td>
                    <td>{row.currency}</td>
                    <td>{formatNumber(row.faceValue)}</td>
                    <td>{formatNumber(row.presentValue)}</td>
                    <td>{formatPercent(row.spread)}</td>
                    <td>{row.currency === 'BRL' ? '—' : formatNumber(row.exchangeRateUsed)}</td>
                    <td>R$ {formatNumber(row.netValueBrl)}</td>
                    <td>{new Date(row.calculatedAt).toLocaleString('pt-BR')}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>

          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginTop: '1rem' }}>
            <span style={{ fontSize: '0.875rem', color: '#6b7280' }}>
              Página {data.page + 1} de {data.totalPages} — {data.total} registro(s)
            </span>
            <div style={{ display: 'flex', gap: '0.5rem' }}>
              <button className="secondary" onClick={() => setPage(p => p - 1)} disabled={data.page === 0}>
                Anterior
              </button>
              <button className="secondary" onClick={() => setPage(p => p + 1)} disabled={data.page + 1 >= data.totalPages}>
                Próximo
              </button>
            </div>
          </div>
        </>
      )}
    </div>
  )
}
