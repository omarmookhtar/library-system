import { useEffect, useState } from 'react'
import api, { errorText } from '../api/axios'

export default function Fines() {
  const [rows, setRows] = useState([])
  const [status, setStatus] = useState('UNPAID')
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  async function load() {
    try {
      const { data } = await api.get('/api/fines', { params: status ? { status } : {} })
      setRows(data)
    } catch (e) {
      setError(errorText(e))
    }
  }

  useEffect(() => { load() }, [status])

  async function pay(id) {
    setError('')
    setMessage('')
    try {
      await api.post(`/api/fines/${id}/pay`)
      setMessage('Fine marked as paid')
      load()
    } catch (e) {
      // 409 when somebody already paid it
      setError(errorText(e))
    }
  }

  return (
    <>
      <h1>Fines</h1>
      <div className="card">
      <select value={status} onChange={(e) => setStatus(e.target.value)} style={{ maxWidth: 200 }}>
        <option value="">All</option>
        <option value="UNPAID">Unpaid</option>
        <option value="PAID">Paid</option>
      </select>
      {error && <p className="error">{error}</p>}
      {message && <p className="ok">{message}</p>}
      <table>
        <thead>
          <tr><th>#</th><th>Member</th><th>Borrowing</th><th>Late days</th><th>Amount</th><th>Status</th><th></th></tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <tr key={row.id}>
              <td>{row.id}</td>
              <td>{row.memberId}</td>
              <td>{row.borrowingId}</td>
              <td>{row.daysLate}</td>
              <td>{row.amount} EGP</td>
              <td><span className={row.status === 'PAID' ? 'badge green' : 'badge red'}>{row.status}</span></td>
              <td>{row.status === 'UNPAID' && <button onClick={() => pay(row.id)}>Mark paid</button>}</td>
            </tr>
          ))}
          {rows.length === 0 && <tr><td colSpan="7" className="muted">No fines</td></tr>}
        </tbody>
      </table>
    </div>
    </>
  )
}
