import { useEffect, useState } from 'react'
import api, { errorText } from '../api/axios'

export default function MyBorrowings() {
  const [rows, setRows] = useState([])
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  async function load() {
    try {
      const { data } = await api.get('/api/borrowings/my')
      setRows(data)
    } catch (e) {
      setError(errorText(e))
    }
  }

  useEffect(() => { load() }, [])

  async function renew(id) {
    setMessage('')
    try {
      await api.patch(`/api/borrowings/${id}/renew`)
      setMessage('Due date extended by 7 days')
      setError('')
      load()
    } catch (e) {
      setError(errorText(e))
    }
  }

  return (
    <>
      <h1>My borrowings</h1>
      <div className="card">
      {error && <p className="error">{error}</p>}
      {message && <p className="ok">{message}</p>}
      <table>
        <thead>
          <tr><th>#</th><th>Book id</th><th>Borrowed</th><th>Due</th><th>Status</th><th>Renewed</th><th></th></tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <tr key={row.id}>
              <td>{row.id}</td>
              <td>{row.bookId}</td>
              <td>{row.borrowDate}</td>
              <td>{row.dueDate}</td>
              <td>
                <span className={row.status === 'OVERDUE' ? 'badge red' : row.status === 'RETURNED' ? 'badge green' : 'badge'}>
                  {row.status}
                </span>
              </td>
              <td>{row.renewed ? 'yes' : 'no'}</td>
              <td>
                {row.status !== 'RETURNED' && !row.renewed &&
                  <button onClick={() => renew(row.id)}>Renew</button>}
              </td>
            </tr>
          ))}
          {rows.length === 0 && <tr><td colSpan="7" className="muted">No borrowings yet</td></tr>}
        </tbody>
      </table>
    </div>
    </>
  )
}
