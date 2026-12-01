import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

const linkClass = ({ isActive }) => (isActive ? 'on' : '')

export default function Layout({ children }) {
  const { user, logout, hasRole } = useAuth()
  const navigate = useNavigate()

  function handleLogout() {
    logout()
    navigate('/login')
  }

  return (
    <div className="app">
      <nav className="navbar">
        <Link className="brand" to="/">Library</Link>
        <div className="links">
          <NavLink className={linkClass} to="/books">Books</NavLink>
          {hasRole('MEMBER') && <NavLink className={linkClass} to="/my-borrowings">My borrowings</NavLink>}
          {hasRole('MEMBER') && <NavLink className={linkClass} to="/my-fines">My fines</NavLink>}
          {hasRole('ADMIN', 'LIBRARIAN') && <NavLink className={linkClass} to="/borrowings">Borrowings</NavLink>}
          {hasRole('ADMIN', 'LIBRARIAN') && <NavLink className={linkClass} to="/fines">Fines</NavLink>}
          {hasRole('ADMIN') && <NavLink className={linkClass} to="/reports">Reports</NavLink>}
          {hasRole('ADMIN') && <NavLink className={linkClass} to="/users">Users</NavLink>}
          <NavLink className={linkClass} to="/profile">Profile</NavLink>
        </div>
        <div className="who">
          <span className="avatar">{(user?.name || '?').charAt(0).toUpperCase()}</span>
          <div className="who-info">
            <strong>{user?.name}</strong>
            <small>{user?.role}</small>
          </div>
          <button className="logout" onClick={handleLogout}>Logout</button>
        </div>
      </nav>
      <main className="content">{children}</main>
    </div>
  )
}
