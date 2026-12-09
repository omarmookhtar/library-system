import { Navigate, Route, Routes } from 'react-router-dom'
import Layout from './components/Layout.jsx'
import ProtectedRoute from './components/ProtectedRoute.jsx'
import { useAuth } from './context/AuthContext.jsx'
import Login from './pages/Login.jsx'
import Register from './pages/Register.jsx'
import Books from './pages/Books.jsx'
import BookForm from './pages/BookForm.jsx'
import MyBorrowings from './pages/MyBorrowings.jsx'
import Borrowings from './pages/Borrowings.jsx'
import MyFines from './pages/MyFines.jsx'
import Fines from './pages/Fines.jsx'
import Reports from './pages/Reports.jsx'
import Users from './pages/Users.jsx'
import Profile from './pages/Profile.jsx'

function Home() {
  const { user } = useAuth()
  return <Navigate to={user ? '/books' : '/login'} replace />
}

function Page({ roles, children }) {
  return (
    <ProtectedRoute roles={roles}>
      <Layout>{children}</Layout>
    </ProtectedRoute>
  )
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Home />} />
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/books" element={<Page><Books /></Page>} />
      <Route path="/books/new" element={<Page roles={['ADMIN', 'LIBRARIAN']}><BookForm /></Page>} />
      <Route path="/books/:id/edit" element={<Page roles={['ADMIN', 'LIBRARIAN']}><BookForm /></Page>} />
      <Route path="/my-borrowings" element={<Page roles={['MEMBER']}><MyBorrowings /></Page>} />
      <Route path="/borrowings" element={<Page roles={['ADMIN', 'LIBRARIAN']}><Borrowings /></Page>} />
      <Route path="/my-fines" element={<Page roles={['MEMBER']}><MyFines /></Page>} />
      <Route path="/fines" element={<Page roles={['ADMIN', 'LIBRARIAN']}><Fines /></Page>} />
      <Route path="/reports" element={<Page roles={['ADMIN']}><Reports /></Page>} />
      <Route path="/users" element={<Page roles={['ADMIN']}><Users /></Page>} />
      <Route path="/profile" element={<Page><Profile /></Page>} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
