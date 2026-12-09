import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api, { errorText } from '../api/axios'
import { useAuth } from '../context/AuthContext.jsx'

export default function Books() {
  const { hasRole } = useAuth()
  const [books, setBooks] = useState([])
  const [filters, setFilters] = useState({ title: '', author: '', category: '' })
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  async function load() {
    try {
      const { data } = await api.get('/api/books', { params: filters })
      setBooks(data)
      setError('')
    } catch (e) {
      setError(errorText(e))
    }
  }

  useEffect(() => { load() }, [])

  async function remove(book) {
    if (!window.confirm(`Delete "${book.title}"?`)) return
    try {
      await api.delete(`/api/books/${book.id}`)
      setMessage('Book deleted')
      load()
    } catch (e) {
      // 409: the book still has borrowed copies
      setError(errorText(e))
      setMessage('')
    }
  }

  return (
    <div>
      <div className="page-head">
        <h1>Books</h1>
        {hasRole('ADMIN', 'LIBRARIAN') && <Link to="/books/new"><button type="button">Add book</button></Link>}
      </div>
      <form className="card row" onSubmit={(e) => { e.preventDefault(); load() }}>
        <input placeholder="Title" value={filters.title}
               onChange={(e) => setFilters({ ...filters, title: e.target.value })} />
        <input placeholder="Author" value={filters.author}
               onChange={(e) => setFilters({ ...filters, author: e.target.value })} />
        <input placeholder="Category" value={filters.category}
               onChange={(e) => setFilters({ ...filters, category: e.target.value })} />
        <button>Search</button>
      </form>

      {error && <p className="error">{error}</p>}
      {message && <p className="ok">{message}</p>}

      <div className="card">
      <table>
        <thead>
          <tr><th>Title</th><th>Author</th><th>Category</th><th>ISBN</th><th>Available</th><th>Price</th><th></th></tr>
        </thead>
        <tbody>
          {books.map((book) => (
            <tr key={book.id}>
              <td>{book.title}</td>
              <td>{book.author}</td>
              <td>{book.category || '-'}</td>
              <td>{book.isbn}</td>
              <td><span className={book.copiesAvailable === 0 ? 'badge red' : book.copiesAvailable < 2 ? 'badge amber' : 'badge green'}>{book.copiesAvailable} / {book.totalCopies}</span></td>
              <td>{book.price} EGP</td>
              <td className="row">
                {hasRole('ADMIN', 'LIBRARIAN') && <Link to={`/books/${book.id}/edit`}>Edit</Link>}
                {hasRole('ADMIN') && <button className="danger" onClick={() => remove(book)}>Delete</button>}
              </td>
            </tr>
          ))}
          {books.length === 0 && <tr><td colSpan="7" className="muted">No books found</td></tr>}
        </tbody>
      </table>
      </div>
    </div>
  )
}
