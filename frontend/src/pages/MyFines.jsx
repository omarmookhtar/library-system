import { useEffect, useState } from 'react'
import api, { errorText } from '../api/axios'

export default function MyFines() {
  const [rows, setRows] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    api.get('/api/fines/my')
      .then(({ data }) => setRows(data))
      .catch((e) => setError(errorText(e)))
  }, [])

  const total = rows.filter((r) => r.status === 'UNPAID').reduce((sum, r) => sum + Number(r.amount), 0)

  return (
    <>
      <h1>My fines</h1>
      <div className="card">
      {error && <p className="error">{error}</p>}
      <p className="muted">Unpaid total: {total} EGP. Fines are paid at the library desk.</p>
      <table>
        <thead>
          <tr><th>#</th><th>Borrowing</th><th>Late days</th><th>Amount</th><th>Status</th><th>Paid at</th></tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <tr key={row.id}>
              <td>{row.id}</td>
              <td>{row.borrowingId}</td>
              <td>{row.daysLate}</td>
              <td>{row.amount} EGP</td>
              <td><span className={row.status === 'PAID' ? 'badge green' : 'badge red'}>{row.status}</span></td>
              <td>{row.paidAt || '-'}</td>
            </tr>
          ))}
          {rows.length === 0 && <tr><td colSpan="6" className="muted">No fines, good job</td></tr>}
        </tbody>
      </table>
    </div>
    </>
  )
}
