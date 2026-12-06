import { useEffect, useState } from 'react'
import api, { errorText } from '../api/axios'

function Count({ value, suffix = '' }) {
  const target = Number(value) || 0
  const [k, setK] = useState(0)
  useEffect(() => {
    const t0 = Date.now()
    let raf
    const step = () => {
      const p = Math.min(1, (Date.now() - t0) / 1100)
      setK(1 - Math.pow(1 - p, 3))
      if (p < 1) raf = requestAnimationFrame(step)
    }
    raf = requestAnimationFrame(step)
    return () => cancelAnimationFrame(raf)
  }, [target])
  const v = target * k
  return <>{Number.isInteger(target) ? Math.round(v) : v.toFixed(2)}{suffix}</>
}

export default function Reports() {
  const [summary, setSummary] = useState(null)
  const [overdue, setOverdue] = useState([])
  const [popular, setPopular] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([
      api.get('/api/reports/summary'),
      api.get('/api/reports/overdue'),
      api.get('/api/reports/popular-books', { params: { limit: 5 } })
    ])
      .then(([s, o, p]) => {
        setSummary(s.data)
        setOverdue(o.data)
        setPopular(p.data)
      })
      .catch((e) => setError(errorText(e)))
  }, [])

  const max = Math.max(1, ...popular.map((p) => p.borrowCount))

  return (
    <div>
      <h1>Dashboard</h1>
      <div className="card">
        {error && <p className="error">{error}</p>}
        {summary && (
          <div className="stats">
            <div className="stat"><span>Total fines</span><strong><Count value={summary.totalFines} /></strong></div>
            <div className="stat"><span>Unpaid amount</span><strong><Count value={summary.unpaidAmount} /> EGP</strong></div>
            <div className="stat"><span>Paid amount</span><strong><Count value={summary.paidAmount} /> EGP</strong></div>
            <div className="stat"><span>Late borrowings</span><strong><Count value={summary.overdueBorrowings} /></strong></div>
          </div>
        )}
      </div>

      <div className="two-col">
      <div className="card">
        <h2>Overdue borrowings</h2>
        <table>
          <thead><tr><th>#</th><th>Member</th><th>Book</th><th>Due date</th><th>Late days</th></tr></thead>
          <tbody>
            {overdue.map((row) => (
              <tr key={row.id}>
                <td>{row.id}</td><td>{row.memberId}</td><td>{row.bookId}</td>
                <td>{row.dueDate}</td><td>{row.daysLate}</td>
              </tr>
            ))}
            {overdue.length === 0 && <tr><td colSpan="5" className="muted">Nothing is late</td></tr>}
          </tbody>
        </table>
      </div>

      <div className="card">
        <h2>Most borrowed books</h2>
        <table>
          <thead><tr><th>Book id</th><th>Title</th><th>Times borrowed</th></tr></thead>
          <tbody>
            {popular.map((row) => (
              <tr key={row.bookId}>
                <td>{row.bookId}</td><td>{row.title}</td><td><div className="bar-cell"><div className="bar" style={{ width: (row.borrowCount / max * 70) + 'px' }} />{row.borrowCount}</div></td>
              </tr>
            ))}
            {popular.length === 0 && <tr><td colSpan="3" className="muted">No data yet</td></tr>}
          </tbody>
        </table>
      </div>
      </div>
    </div>
  )
}
