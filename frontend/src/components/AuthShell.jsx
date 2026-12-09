export default function AuthShell({ children }) {
  return (
    <div className="auth-split">
      <div className="auth-hero">
        <div className="brand">Library</div>
        <div>
          <h1>Every book,<br />in good hands.</h1>
          <p>Borrow, renew and return from one calm place.</p>
        </div>
        <div className="auth-bar" />
      </div>
      <div className="auth-side">
        <div className="auth">{children}</div>
      </div>
    </div>
  )
}
