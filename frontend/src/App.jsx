import { BrowserRouter, Routes, Route, NavLink } from 'react-router-dom'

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
          <Route path="/" element={<div>Página de Recebíveis (em breve)</div>} />
          <Route path="/statements" element={<div>Extrato (em breve)</div>} />
          <Route path="/exchange-rates" element={<div>Câmbio (em breve)</div>} />
        </Routes>
      </main>
    </BrowserRouter>
  )
}

export default App
