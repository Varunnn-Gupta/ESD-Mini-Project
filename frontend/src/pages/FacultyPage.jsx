import { useEffect, useState } from 'react'
import api, { errorMessage } from '../api/client'
import AppHeader from '../components/AppHeader'

const money = (n) =>
  n == null ? '-' : Number(n).toLocaleString('en-IN', { style: 'currency', currency: 'INR' })

// Read-only view of the faculty member's own disbursed salary.
export default function FacultyPage() {
  const [rows, setRows] = useState([])
  const [error, setError] = useState('')
  const [adminMsg, setAdminMsg] = useState('')

  useEffect(() => {
    api.get('/api/salary/me')
      .then((r) => setRows(r.data))
      .catch((e) => setError(errorMessage(e)))
  }, [])

  // Access check for the demo: a faculty user must be refused here.
  const tryAdmin = async () => {
    try {
      await api.get('/api/faculty')
      setAdminMsg('Unexpected: access was allowed')
    } catch (e) {
      setAdminMsg(errorMessage(e))
    }
  }

  return (
    <>
      <AppHeader />
      <main className="page">
        <h1>My salary</h1>
        <p className="sub">Salary payments disbursed to you.</p>

        {error && <div className="alert">{error}</div>}

        <div className="panel">
          <table>
            <thead>
              <tr>
                <th>Month</th>
                <th className="num">Amount</th>
                <th>Paid on</th>
                <th>Description</th>
              </tr>
            </thead>
            <tbody>
              {rows.length === 0 && (
                <tr>
                  <td colSpan={4} className="empty">
                    No salary has been disbursed yet.
                  </td>
                </tr>
              )}
              {rows.map((r) => (
                <tr key={r.payMonth}>
                  <td>{r.payMonth}</td>
                  <td className="num">{money(r.amount)}</td>
                  <td>{new Date(r.paymentDate).toLocaleString()}</td>
                  <td>{r.description}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <div className="access-check">
          <button onClick={tryAdmin}>Try an admin-only endpoint</button>
          {adminMsg && <p>Server response: {adminMsg}</p>}
        </div>
      </main>
    </>
  )
}
