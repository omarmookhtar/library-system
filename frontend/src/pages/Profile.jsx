import { useEffect, useState } from 'react'
import api, { errorText } from '../api/axios'

export default function Profile() {
  const [me, setMe] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    api.get('/api/users/me')
      .then(({ data }) => setMe(data))
      .catch((e) => setError(errorText(e)))
  }, [])

  return (
    <>
      <h1>My profile</h1>
      <div className="card">
      {error && <p className="error">{error}</p>}
      {me && (
        <>
        <div className="profile-head"><span className="avatar big">{(me.name || '?').charAt(0).toUpperCase()}</span><div><div className="serif">{me.name}</div><span className="muted">{me.email}</span></div></div>
        <table>
          <tbody>
            <tr><th>Id</th><td>{me.id}</td></tr>
            <tr><th>Name</th><td>{me.name}</td></tr>
            <tr><th>Email</th><td>{me.email}</td></tr>
            <tr><th>Role</th><td>{me.role}</td></tr>
            <tr><th>Member since</th><td>{me.createdAt}</td></tr>
          </tbody>
        </table>
        </>
      )}
    </div>
    </>
  )
}
