import { BrowserRouter, Routes, Route, NavLink } from 'react-router-dom'
import ReceivablesPage from './pages/ReceivablesPage'
import StatementsPage from './pages/StatementsPage'
import ExchangeRatesPage from './pages/ExchangeRatesPage'

function App() {
  return (
    <BrowserRouter>
      <nav className="navbar">
        <span className="brand">Receivables</span>
        <div className="nav-links">
          <NavLink to="/" end>Recebíveis</NavLink>
          <NavLink to="/statements">Extrato</NavLink>
          <NavLink to="/exchange-rates">Câmbio</NavLink>
        </div>
      </nav>
      <main className="container">
        <Routes>
          <Route path="/" element={<ReceivablesPage />} />
          <Route path="/statements" element={<StatementsPage />} />
          <Route path="/exchange-rates" element={<ExchangeRatesPage />} />
        </Routes>
      </main>
    </BrowserRouter>
  )
}

export default App
