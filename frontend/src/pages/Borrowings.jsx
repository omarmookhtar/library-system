import { useEffect, useState } from 'react'
import api, { errorText } from '../api/axios'

export default function Borrowings() {
  const [rows, setRows] = useState([])
  const [status, setStatus] = useState('')
  const [form, setForm] = useState({ memberId: '', bookId: '' })
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  async function load() {
    try {
      const { data } = await api.get('/api/borrowings', { params: status ? { status } : {} })
      setRows(data)
    } catch (e) {
      setError(errorText(e))
    }
  }

  useEffect(() => { load() }, [status])

  async function borrow(event) {
    event.preventDefault()
    setError('')
    setMessage('')
    try {
      await api.post('/api/borrowings', { memberId: Number(form.memberId), bookId: Number(form.bookId) })
      setMessage('Borrowing created')
      setForm({ memberId: '', bookId: '' })
      load()
    } catch (e) {
      setError(errorText(e))
    }
  }

  async function giveBack(id) {
    setError('')
    setMessage('')
    try {
      const { data } = await api.post(`/api/borrowings/${id}/return`)
      setMessage(data.fineAmount > 0
        ? `Returned. ${data.daysLate} late days, fine ${data.fineAmount} EGP`
        : 'Returned')
      load()
    } catch (e) {
      setError(errorText(e))
    }
  }

  return (
    <div>
      <div className="card">
        <h2>Register a borrowing</h2>
        <form className="row" onSubmit={borrow}>
          <input placeholder="Member id" value={form.memberId}
                 onChange={(e) => setForm({ ...form, memberId: e.target.value })} />
          <input placeholder="Book id" value={form.bookId}
                 onChange={(e) => setForm({ ...form, bookId: e.target.value })} />
          <button>Borrow</button>
        </form>
      </div>

      <div className="card">
        <h1>Borrowings</h1>
        <div className="row">
          <select value={status} onChange={(e) => setStatus(e.target.value)} style={{ maxWidth: 200 }}>
            <option value="">All</option>
            <option value="ACTIVE">Active</option>
            <option value="OVERDUE">Overdue</option>
            <option value="RETURNED">Returned</option>
          </select>
        </div>
        {error && <p className="error">{error}</p>}
        {message && <p className="ok">{message}</p>}
        <table>
          <thead>
            <tr><th>#</th><th>Member</th><th>Book</th><th>Borrowed</th><th>Due</th><th>Status</th><th></th></tr>
          </thead>
          <tbody>
            {rows.map((row) => (
              <tr key={row.id}>
                <td>{row.id}</td>
                <td>{row.memberId}</td>
                <td>{row.bookId}</td>
                <td>{row.borrowDate}</td>
                <td>{row.dueDate}</td>
                <td>
                  <span className={row.status === 'OVERDUE' ? 'badge red' : row.status === 'RETURNED' ? 'badge green' : 'badge'}>
                    {row.status}
                  </span>
                </td>
                <td>{row.status !== 'RETURNED' && <button onClick={() => giveBack(row.id)}>Return</button>}</td>
              </tr>
            ))}
            {rows.length === 0 && <tr><td colSpan="7" className="muted">Nothing here</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  )
}
