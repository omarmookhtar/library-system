import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import AuthShell from '../components/AuthShell.jsx'
import { useAuth } from '../context/AuthContext.jsx'
import { errorText } from '../api/axios'

export default function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function submit(event) {
    event.preventDefault()
    setError('')
    setBusy(true)
    try {
      await login(form.email, form.password)
      navigate('/books')
    } catch (e) {
      setError(errorText(e))
    } finally {
      setBusy(false)
    }
  }

  return (
    <AuthShell>
      <h1>Library System</h1>
      <form onSubmit={submit}>
        <label>Email</label>
        <input value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
        <label>Password</label>
        <input type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />
        {error && <p className="error">{error}</p>}
        <p><button disabled={busy}>{busy ? 'Signing in...' : 'Login'}</button></p>
      </form>
      <p className="muted">
        Test accounts: admin@library.com / Admin@123, librarian@library.com / Librarian@123, member@library.com / Member@123
      </p>
      <p className="muted">No account? <Link to="/register">Register as a member</Link></p>
    </AuthShell>
  )
}
