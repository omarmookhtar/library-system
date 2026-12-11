import { useEffect, useState } from 'react'
import api, { errorText } from '../api/axios'
import { useAuth } from '../context/AuthContext.jsx'

export default function Users() {
  const { user } = useAuth()
  const [rows, setRows] = useState([])
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  async function load() {
    try {
      const { data } = await api.get('/api/users')
      setRows(data)
    } catch (e) {
      setError(errorText(e))
    }
  }

  useEffect(() => { load() }, [])

  async function changeRole(id, role) {
    setError('')
    setMessage('')
    try {
      await api.patch(`/api/users/${id}/role`, { role })
      setMessage('Role updated')
      load()
    } catch (e) {
      setError(errorText(e))
    }
  }

  async function remove(row) {
    if (!window.confirm(`Delete ${row.name}?`)) return
    setError('')
    setMessage('')
    try {
      await api.delete(`/api/users/${row.id}`)
      setMessage('User deleted')
      load()
    } catch (e) {
      setError(errorText(e))
    }
  }

  return (
    <>
      <h1>Users</h1>
      <div className="card">
      {error && <p className="error">{error}</p>}
      {message && <p className="ok">{message}</p>}
      <table>
        <thead><tr><th>#</th><th>Name</th><th>Email</th><th>Role</th><th></th></tr></thead>
        <tbody>
          {rows.map((row) => (
            <tr key={row.id}>
              <td>{row.id}</td>
              <td>{row.name}</td>
              <td>{row.email}</td>
              <td>
                <select value={row.role} disabled={row.id === user.userId}
                        onChange={(e) => changeRole(row.id, e.target.value)} style={{ maxWidth: 140 }}>
                  <option value="ADMIN">ADMIN</option>
                  <option value="LIBRARIAN">LIBRARIAN</option>
                  <option value="MEMBER">MEMBER</option>
                </select>
              </td>
              <td>
                {row.id !== user.userId && <button className="danger" onClick={() => remove(row)}>Delete</button>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
    </>
  )
}
