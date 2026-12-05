import { useCallback, useEffect, useState } from 'react'
import api, { errorMessage } from '../api/client'
import AppHeader from '../components/AppHeader'

const currentMonth = () => {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
}
const money = (n) =>
  n == null ? '-' : Number(n).toLocaleString('en-IN', { style: 'currency', currency: 'INR' })

export default function AdminSalaryPage() {
  const [month, setMonth] = useState(currentMonth())
  const [rows, setRows] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [selected, setSelected] = useState(new Set())
  const [editingId, setEditingId] = useState(null)
  const [editValue, setEditValue] = useState('')
  const [editError, setEditError] = useState('')
  const [busy, setBusy] = useState(false)
  const [result, setResult] = useState(null)

  const load = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const { data } = await api.get('/api/faculty', { params: { month } })
      setRows(data)
      setSelected(new Set())
    } catch (e) {
      setError(errorMessage(e))
    } finally {
      setLoading(false)
    }
  }, [month])

  useEffect(() => {
    setResult(null)
    load()
  }, [load])

  const selectable = rows.filter((r) => !r.disbursed)
  const allSelected = selectable.length > 0 && selectable.every((r) => selected.has(r.employeeId))

  const toggle = (id) => {
    const next = new Set(selected)
    next.has(id) ? next.delete(id) : next.add(id)
    setSelected(next)
  }
  const toggleAll = () =>
    setSelected(allSelected ? new Set() : new Set(selectable.map((r) => r.employeeId)))

  const startEdit = (r) => {
    setEditingId(r.employeeId)
    setEditValue(String(r.baseSalary ?? ''))
    setEditError('')
  }

  const saveSalary = async (id) => {
    const v = Number(editValue)
    if (editValue.trim() === '' || !Number.isFinite(v) || v <= 0) {
      setEditError('Enter an amount greater than 0')
      return
    }
    setBusy(true)
    try {
      await api.put(`/api/faculty/${id}/salary`, { baseSalary: v })
      setEditingId(null)
      await load()
    } catch (e) {
      setEditError(errorMessage(e))
    } finally {
      setBusy(false)
    }
  }

  const disburse = async () => {
    if (selected.size === 0) {
      setError('Select at least one faculty member')
      return
    }
    if (!window.confirm(`Disburse ${month} salary to ${selected.size} faculty member(s)?`)) return
    setBusy(true)
    setError('')
    try {
      const { data } = await api.post('/api/salary/disburse', {
        employeeIds: [...selected],
        month,
      })
      setResult(data)
      await load()
    } catch (e) {
      setError(errorMessage(e))
    } finally {
      setBusy(false)
    }
  }

  return (
    <>
      <AppHeader />
      <main className="page">
        <h1>Faculty salary disbursement</h1>
        <p className="sub">
          Pick a month, select the faculty to pay and disburse. Status is shown for the selected month.
        </p>

        <div className="toolbar">
          <label>
            Month{' '}
            <input
              type="month"
              value={month}
              max={currentMonth()}
              onChange={(e) => e.target.value && setMonth(e.target.value)}
            />
          </label>
          <button className="primary" onClick={disburse} disabled={busy || selected.size === 0}>
            Disburse selected ({selected.size})
          </button>
        </div>

        {error && <div className="alert">{error}</div>}

        {result && (
          <div className="panel result">
            <strong>
              {result.month}: {result.successCount} paid, {result.failedCount} not paid
            </strong>
            <ul>
              {result.results.map((r) => (
                <li key={r.employeeId} className={r.status === 'SUCCESS' ? 'ok' : 'bad'}>
                  {r.name ?? `Employee #${r.employeeId}`}: {r.message}
                </li>
              ))}
            </ul>
          </div>
        )}

        <div className="panel">
          {loading ? (
            <p className="empty">Loading...</p>
          ) : (
            <table>
              <thead>
                <tr>
                  <th style={{ width: 36 }}>
                    <input
                      type="checkbox"
                      checked={allSelected}
                      onChange={toggleAll}
                      disabled={selectable.length === 0}
                      aria-label="Select all unpaid"
                    />
                  </th>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Title</th>
                  <th className="num">Base salary</th>
                  <th>Status ({month})</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {rows.length === 0 && (
                  <tr>
                    <td colSpan={7} className="empty">
                      No faculty found.
                    </td>
                  </tr>
                )}
                {rows.map((r) => (
                  <tr key={r.employeeId}>
                    <td>
                      <input
                        type="checkbox"
                        checked={selected.has(r.employeeId)}
                        disabled={r.disbursed}
                        onChange={() => toggle(r.employeeId)}
                        aria-label={`Select ${r.name}`}
                      />
                    </td>
                    <td>{r.name}</td>
                    <td>{r.email}</td>
                    <td>{r.title}</td>
                    <td className="num">
                      {editingId === r.employeeId ? (
                        <>
                          <input
                            type="text"
                            value={editValue}
                            onChange={(e) => setEditValue(e.target.value)}
                            style={{ width: 110, textAlign: 'right' }}
                            autoFocus
                          />
                          <div className="field-error">{editError}</div>
                        </>
                      ) : (
                        money(r.baseSalary)
                      )}
                    </td>
                    <td>
                      {r.disbursed ? (
                        <span className="ok">
                          Paid {money(r.disbursedAmount)} on {new Date(r.paymentDate).toLocaleDateString()}
                        </span>
                      ) : (
                        <span className="warn">Pending</span>
                      )}
                    </td>
                    <td className="num">
                      {editingId === r.employeeId ? (
                        <>
                          <button className="small primary" onClick={() => saveSalary(r.employeeId)} disabled={busy}>
                            Save
                          </button>{' '}
                          <button className="small" onClick={() => setEditingId(null)}>
                            Cancel
                          </button>
                        </>
                      ) : (
                        <button className="small" onClick={() => startEdit(r)}>
                          Edit salary
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </main>
    </>
  )
}
