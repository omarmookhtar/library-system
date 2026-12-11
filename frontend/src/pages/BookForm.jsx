import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import api, { errorText } from '../api/axios'

const empty = { isbn: '', title: '', author: '', category: '', totalCopies: 1, price: 0 }

export default function BookForm() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [form, setForm] = useState(empty)
  const [error, setError] = useState('')
  const editing = !!id

  useEffect(() => {
    if (!editing) return
    api.get(`/api/books/${id}`)
      .then(({ data }) => setForm(data))
      .catch((e) => setError(errorText(e)))
  }, [id])

  async function submit(event) {
    event.preventDefault()
    setError('')
    const body = { ...form, totalCopies: Number(form.totalCopies), price: Number(form.price) }
    try {
      if (editing) {
        await api.put(`/api/books/${id}`, body)
      } else {
        await api.post('/api/books', body)
      }
      navigate('/books')
    } catch (e) {
      setError(errorText(e))
    }
  }

  return (
    <>
      <h1>{editing ? 'Edit book' : 'Add book'}</h1>
      <div className="card">
      <form className="form-grid" onSubmit={submit}>
        <div className="field"><label>ISBN</label><input value={form.isbn} onChange={(e) => setForm({ ...form, isbn: e.target.value })} /></div>
        <div className="field"><label>Title</label><input value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} /></div>
        <div className="field"><label>Author</label><input value={form.author} onChange={(e) => setForm({ ...form, author: e.target.value })} /></div>
        <div className="field"><label>Category</label><input value={form.category || ''} onChange={(e) => setForm({ ...form, category: e.target.value })} /></div>
        <div className="field"><label>Total copies</label><input type="number" min="1" value={form.totalCopies}
               onChange={(e) => setForm({ ...form, totalCopies: e.target.value })} /></div>
        <div className="field"><label>Price (EGP)</label><input type="number" min="0" step="0.01" value={form.price}
               onChange={(e) => setForm({ ...form, price: e.target.value })} /></div>
        {error && <p className="error">{error}</p>}
        <p className="row">
          <button>Save</button>
          <button type="button" className="secondary" onClick={() => navigate('/books')}>Cancel</button>
        </p>
      </form>
    </div>
    </>
  )
}
