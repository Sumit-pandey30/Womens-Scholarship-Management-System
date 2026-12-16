import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { ArrowDownToLine, ArrowRight, Award, Check, Clock3, Pencil, Plus, Trash2, Users, X } from 'lucide-react'
import api, { errorMessage } from '../api'
import { Alert, EmptyState, PageLoader, SearchBox, SectionTitle, StatusBadge } from '../components/ui'

const money = (amount) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(Number(amount || 0))
const prettyDate = (date) => date ? new Date(`${date}T00:00:00`).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' }) : '—'
const blankScholarship = { scholarshipName: '', description: '', amount: '', minimumPercentage: '', maxFamilyIncome: '', eligibilityCriteria: '' }

export function AdminDashboard() {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  const [remarks, setRemarks] = useState({})
  const [busyId, setBusyId] = useState(null)
  const [notice, setNotice] = useState('')
  const load = () => api.get('/api/admin/dashboard').then((r) => setData(r.data)).catch((e) => setError(errorMessage(e)))
  useEffect(() => { load() }, [])
  const decide = async (id, action) => {
    setBusyId(id); setError(''); setNotice('')
    try {
      const { data: result } = await api.post(`/api/admin/applications/${id}/${action}`, { remarks: remarks[id] || '' })
      setNotice(result.message)
      await load()
    } catch (reason) { setError(errorMessage(reason)) } finally { setBusyId(null) }
  }
  if (!data && !error) return <PageLoader label="Admin dashboard load ho raha hai..." />
  const report = data?.report
  const chartMax = Math.max(1, ...(report?.scholarshipStats || []).map((s) => Number(s.totalApplications)))
  return <>
    <SectionTitle eyebrow="ADMINISTRATION" title="Admin dashboard" description="Scholarship program ka live overview aur pending reviews." />
    <Alert>{error}</Alert><Alert type="success">{notice}</Alert>
    {report && <>
      <div className="mb-7 grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
        <AdminMetric label="Total students" value={report.totalStudents} icon={Users} tint="brand" />
        <AdminMetric label="Scholarships" value={report.totalScholarships} icon={Award} tint="rose" />
        <AdminMetric label="Total applications" value={report.totalApplications} icon={ArrowDownToLine} tint="blue" />
        <AdminMetric label="Pending applications" value={report.pendingCount} icon={Clock3} tint="amber" />
        <AdminMetric label="Approved" value={report.approvedCount} icon={Check} tint="green" />
        <AdminMetric label="Rejected" value={report.rejectedCount} icon={X} tint="red" />
      </div>
      <div className="grid gap-6 xl:grid-cols-[1.15fr_.85fr]">
        <section className="rounded-2xl border border-slate-100 bg-white p-5 shadow-card sm:p-6">
          <div className="mb-6"><h2 className="text-lg font-bold text-slate-900">Applications by scholarship</h2><p className="mt-1 text-sm text-slate-500">Database-backed application totals across active schemes.</p></div>
          {report.scholarshipStats?.length ? <div className="space-y-5">{report.scholarshipStats.map((row) => <div key={row.scholarshipCode}><div className="mb-2 flex items-center justify-between gap-3"><div className="min-w-0"><p className="truncate text-sm font-semibold text-slate-800">{row.scholarshipName}</p><p className="text-xs text-slate-400">{row.scholarshipCode}</p></div><span className="text-sm font-bold text-slate-700">{row.totalApplications}</span></div><div className="h-2.5 overflow-hidden rounded-full bg-slate-100"><div className="h-full rounded-full bg-gradient-to-r from-brand-600 to-rose-400" style={{ width: `${Math.max(3, (row.totalApplications / chartMax) * 100)}%` }} /></div><div className="mt-2 flex gap-4 text-[11px] text-slate-500"><span>{row.pendingCount} pending</span><span>{row.approvedCount} approved</span><span>{row.rejectedCount} rejected</span></div></div>)}</div> : <EmptyState title="No scholarship data" description="Statistics will appear when scholarships are available." />}
        </section>
        <section className="rounded-2xl border border-slate-100 bg-white p-5 shadow-card sm:p-6">
          <h2 className="text-lg font-bold text-slate-900">Program snapshot</h2><p className="mt-1 text-sm text-slate-500">Summary from the live report endpoint.</p>
          <div className="mt-5 grid grid-cols-2 gap-3"><Summary label="Approved grants" value={money(report.totalApprovedAmount)} /><Summary label="Avg. academic score" value={`${Number(report.averagePercentage || 0).toFixed(1)}%`} /><Summary label="Avg. family income" value={money(report.averageFamilyIncome)} /><Summary label="Applications per student" value={report.totalStudents ? (report.totalApplications / report.totalStudents).toFixed(1) : '0'} /></div>
          <div className="mt-5 rounded-xl bg-brand-50 p-4"><p className="text-sm font-bold text-brand-800">Review queue</p><p className="mt-1 text-sm leading-6 text-brand-700">{report.pendingCount ? `${report.pendingCount} application(s) are waiting for your decision.` : 'All caught up! No pending applications right now.'}</p></div>
        </section>
      </div>
    </>}
    <section className="mt-6 rounded-2xl border border-slate-100 bg-white p-5 shadow-card sm:p-6"><div className="mb-5 flex flex-wrap items-center justify-between gap-3"><div><h2 className="text-lg font-bold text-slate-900">Pending applications</h2><p className="mt-1 text-sm text-slate-500">Review each applicant and leave a clear decision remark.</p></div><Link to="/admin/applications" className="text-sm font-bold text-brand-700">Open application manager <ArrowRight className="ml-1 inline" size={15} /></Link></div>
      {data?.pendingApplications?.length ? <div className="space-y-4">{data.pendingApplications.slice(0, 5).map((app) => <div key={app.id} className="rounded-xl border border-slate-100 p-4"><div className="flex flex-wrap items-start justify-between gap-3"><div><p className="font-bold text-slate-800">{app.studentName} <span className="font-normal text-slate-400">· {app.studentCode}</span></p><p className="mt-1 text-sm text-slate-600">{app.scholarshipName} · {money(app.scholarshipAmount)}</p><p className="mt-1 text-xs text-slate-400">{app.applicationCode} · {prettyDate(app.applicationDate)}</p></div><StatusBadge status={app.status} /></div><div className="mt-3 flex flex-col gap-2 sm:flex-row"><input className="form-input flex-1" placeholder="Admin remarks (optional)" value={remarks[app.id] || ''} onChange={(e) => setRemarks({ ...remarks, [app.id]: e.target.value })} /><button disabled={busyId === app.id} onClick={() => decide(app.id, 'approve')} className="button-primary !py-2.5"><Check size={15} />Approve</button><button disabled={busyId === app.id} onClick={() => decide(app.id, 'reject')} className="button-danger !py-2.5">Reject</button></div></div>)}</div> : <EmptyState title="No pending applications" description="There are no applications waiting for review." />}
    </section>
  </>
}

export function AdminApplications() {
  const [status, setStatus] = useState('ALL')
  const [apps, setApps] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [remarks, setRemarks] = useState({})
  const [busyId, setBusyId] = useState(null)
  const load = async (value = status) => {
    setError('')
    try { setApps((await api.get('/api/admin/applications', { params: { status: value } })).data) } catch (e) { setError(errorMessage(e)) }
  }
  useEffect(() => { load(status) }, [status])
  const decide = async (id, action) => {
    setBusyId(id); setError(''); setNotice('')
    try {
      const { data } = await api.post(`/api/admin/applications/${id}/${action}`, { remarks: remarks[id] || '' })
      setNotice(data.message)
      await load()
    } catch (reason) { setError(errorMessage(reason)) } finally { setBusyId(null) }
  }
  return <>
    <SectionTitle eyebrow="REVIEW CENTER" title="Manage applications" description="Student applications review karein, approve/reject karein, aur remarks share karein." />
    <Alert>{error}</Alert><Alert type="success">{notice}</Alert>
    <div className="mb-5 flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-slate-100 bg-white p-4 shadow-card"><p className="text-sm text-slate-500">{apps?.length ?? '—'} application(s)</p><select className="form-input sm:w-52" value={status} onChange={(e) => setStatus(e.target.value)} aria-label="Filter by status"><option value="ALL">All statuses</option><option value="PENDING">Pending</option><option value="APPROVED">Approved</option><option value="REJECTED">Rejected</option></select></div>
    {apps === null && !error ? <PageLoader label="Applications load ho rahi hain..." /> : error ? null : apps?.length ? <div className="overflow-hidden rounded-2xl border border-slate-100 bg-white shadow-card"><div className="overflow-x-auto"><table className="data-table"><thead><tr><th>Applicant</th><th>Scholarship</th><th>Application</th><th>Eligibility details</th><th>Status</th><th>Remarks / decision</th></tr></thead><tbody>{apps.map((app) => <tr key={app.id}><td><span className="font-semibold text-slate-800">{app.studentName}</span><span className="mt-1 block text-xs text-slate-500">{app.studentCode} · {app.studentCourse}</span></td><td><span className="font-medium text-slate-800">{app.scholarshipName}</span><span className="mt-1 block text-xs text-slate-500">{money(app.scholarshipAmount)}</span></td><td>{app.applicationCode}<span className="mt-1 block text-xs text-slate-500">{prettyDate(app.applicationDate)}</span></td><td>{app.studentPercentage}% marks<span className="mt-1 block text-xs text-slate-500">Family income {money(app.studentIncome)}</span></td><td><StatusBadge status={app.status} /></td><td className="min-w-[220px]">{app.status === 'PENDING' ? <div className="space-y-2"><input className="form-input !py-2 text-xs" placeholder="Add remarks" value={remarks[app.id] || ''} onChange={(e) => setRemarks({ ...remarks, [app.id]: e.target.value })} /><div className="flex gap-2"><button disabled={busyId === app.id} onClick={() => decide(app.id, 'approve')} className="button-primary !px-3 !py-2 !text-xs"><Check size={13} />Approve</button><button disabled={busyId === app.id} onClick={() => decide(app.id, 'reject')} className="button-danger !px-3 !py-2 !text-xs">Reject</button></div></div> : app.adminRemarks || <span className="text-slate-400">No remarks</span>}</td></tr>)}</tbody></table></div></div> : <EmptyState title="No applications here" description="Applications matching this status will appear here." />}
  </>
}

export function AdminScholarships() {
  const [scholarships, setScholarships] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [form, setForm] = useState(null)
  const [busy, setBusy] = useState(false)
  const load = async () => { setError(''); try { setScholarships((await api.get('/api/admin/scholarships')).data) } catch (e) { setError(errorMessage(e)) } }
  useEffect(() => { load() }, [])
  const openNew = () => { setForm({ id: null, ...blankScholarship }) }
  const openEdit = (item) => setForm({ id: item.id, scholarshipName: item.scholarshipName, description: item.description, amount: item.amount, minimumPercentage: item.minimumPercentage, maxFamilyIncome: item.maxFamilyIncome, eligibilityCriteria: item.eligibilityCriteria })
  const closeForm = () => setForm(null)
  const updateForm = (e) => setForm({ ...form, [e.target.name]: e.target.value })
  const save = async (e) => {
    e.preventDefault(); setBusy(true); setError(''); setNotice('')
    const payload = { scholarshipName: form.scholarshipName.trim(), description: form.description.trim(), amount: Number(form.amount), minimumPercentage: Number(form.minimumPercentage), maxFamilyIncome: Number(form.maxFamilyIncome), eligibilityCriteria: form.eligibilityCriteria.trim() }
    try {
      const { data } = form.id ? await api.put(`/api/admin/scholarships/${form.id}`, payload) : await api.post('/api/admin/scholarships', payload)
      setNotice(data.message); setForm(null); await load()
    } catch (reason) { setError(errorMessage(reason)) } finally { setBusy(false) }
  }
  const remove = async (item) => {
    if (!window.confirm(`"${item.scholarshipName}" delete karni hai?`)) return
    setError(''); setNotice('')
    try { const { data } = await api.delete(`/api/admin/scholarships/${item.id}`); setNotice(data.message); await load() } catch (reason) { setError(errorMessage(reason)) }
  }
  return <>
    <SectionTitle eyebrow="PROGRAM MANAGEMENT" title="Scholarships" description="Scholarship schemes create, update ya remove karein." action={<button className="button-primary" onClick={openNew}><Plus size={17} />Add scholarship</button>} />
    <Alert>{error}</Alert><Alert type="success">{notice}</Alert>
    {scholarships === null && !error ? <PageLoader label="Scholarships load ho rahi hain..." /> : error ? null : scholarships?.length ? <div className="overflow-hidden rounded-2xl border border-slate-100 bg-white shadow-card"><div className="overflow-x-auto"><table className="data-table"><thead><tr><th>Scholarship</th><th>Award amount</th><th>Minimum marks</th><th>Maximum family income</th><th>Eligibility criteria</th><th>Actions</th></tr></thead><tbody>{scholarships.map((item) => <tr key={item.id}><td><span className="font-semibold text-slate-800">{item.scholarshipName}</span><span className="mt-1 block text-xs text-slate-500">{item.scholarshipCode}</span></td><td className="font-semibold text-brand-800">{money(item.amount)}</td><td>{item.minimumPercentage}%</td><td>{money(item.maxFamilyIncome)}</td><td className="max-w-[260px] whitespace-normal">{item.eligibilityCriteria}</td><td><div className="flex gap-2"><button className="icon-button" title="Edit scholarship" aria-label="Edit scholarship" onClick={() => openEdit(item)}><Pencil size={16} /></button><button className="icon-button !text-rose-600 hover:!bg-rose-50" title="Delete scholarship" aria-label="Delete scholarship" onClick={() => remove(item)}><Trash2 size={16} /></button></div></td></tr>)}</tbody></table></div></div> : <EmptyState title="No scholarships found" description="Add a scholarship to make it available in the portal." />}
    {form && <div className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-slate-950/40 p-4"><div role="dialog" aria-modal="true" aria-labelledby="scholarship-form-title" className="my-auto w-full max-w-2xl rounded-2xl bg-white p-5 shadow-soft sm:p-7"><div className="mb-5 flex items-center justify-between"><div><h2 id="scholarship-form-title" className="text-xl font-bold text-slate-900">{form.id ? 'Edit scholarship' : 'Add scholarship'}</h2><p className="mt-1 text-sm text-slate-500">Details are saved to the scholarship database.</p></div><button onClick={closeForm} className="rounded-lg p-2 text-slate-400 hover:bg-slate-100" aria-label="Close"><X size={20} /></button></div>
      <form onSubmit={save} className="grid gap-4 sm:grid-cols-2"><AdminField label="Scholarship name"><input className="form-input" name="scholarshipName" maxLength={150} required value={form.scholarshipName} onChange={updateForm} /></AdminField><AdminField label="Award amount (₹)"><input className="form-input" name="amount" type="number" min="1" step="0.01" required value={form.amount} onChange={updateForm} /></AdminField><AdminField label="Minimum academic percentage"><input className="form-input" name="minimumPercentage" type="number" min="0" max="100" step="0.01" required value={form.minimumPercentage} onChange={updateForm} /></AdminField><AdminField label="Maximum family income (₹)"><input className="form-input" name="maxFamilyIncome" type="number" min="0" step="0.01" required value={form.maxFamilyIncome} onChange={updateForm} /></AdminField><AdminField label="Description"><textarea className="form-input min-h-24 resize-y" name="description" maxLength={1000} required value={form.description} onChange={updateForm} /></AdminField><AdminField label="Eligibility criteria"><textarea className="form-input min-h-24 resize-y" name="eligibilityCriteria" maxLength={1000} required value={form.eligibilityCriteria} onChange={updateForm} /></AdminField><div className="flex justify-end gap-2 pt-2 sm:col-span-2"><button type="button" className="button-secondary" onClick={closeForm}>Cancel</button><button className="button-primary" disabled={busy}>{busy ? 'Saving...' : form.id ? 'Save changes' : 'Create scholarship'}</button></div></form>
    </div></div>}
  </>
}

export function AdminStudents() {
  const [keyword, setKeyword] = useState('')
  const [minPercentage, setMinPercentage] = useState('')
  const [maxIncome, setMaxIncome] = useState('')
  const [students, setStudents] = useState(null)
  const [error, setError] = useState('')
  const load = async (event) => {
    event?.preventDefault()
    setError('')
    const params = {}
    const hasRange = minPercentage !== '' || maxIncome !== ''
    if (hasRange && (minPercentage === '' || maxIncome === '')) {
      setError('Percentage aur family income range dono enter karein.')
      return
    }
    if (hasRange && keyword.trim()) {
      setError('Current backend API keyword aur range ko ek saath filter nahi karta. Keyword ya range mein se ek choose karein.')
      return
    }
    if (hasRange) { params.minPercentage = Number(minPercentage); params.maxIncome = Number(maxIncome) }
    else if (keyword.trim()) params.keyword = keyword.trim()
    try { setStudents((await api.get('/api/admin/students', { params })).data) } catch (reason) { setError(errorMessage(reason)) }
  }
  useEffect(() => { load() }, [])
  return <>
    <SectionTitle eyebrow="STUDENT DIRECTORY" title="Manage students" description="Registered students dekhein aur keyword ya eligibility metrics se search karein." />
    <Alert>{error}</Alert>
    <form onSubmit={load} className="mb-5 grid gap-3 rounded-2xl border border-slate-100 bg-white p-4 shadow-card md:grid-cols-[1.4fr_.65fr_.8fr_auto]">
      <SearchBox value={keyword} onChange={setKeyword} placeholder="Search name, ID, email, course..." />
      <input className="form-input" type="number" min="0" max="100" step="0.1" value={minPercentage} onChange={(e) => setMinPercentage(e.target.value)} placeholder="Min. percentage" aria-label="Minimum percentage" />
      <input className="form-input" type="number" min="0" step="1000" value={maxIncome} onChange={(e) => setMaxIncome(e.target.value)} placeholder="Max. family income" aria-label="Maximum family income" />
      <button className="button-primary"><Search size={16} />Search</button>
    </form>
    <p className="mb-3 text-sm text-slate-500">{students?.length ?? '—'} student(s)</p>
    {students === null && !error ? <PageLoader label="Students load ho rahe hain..." /> : error ? null : students?.length ? <div className="overflow-hidden rounded-2xl border border-slate-100 bg-white shadow-card"><div className="overflow-x-auto"><table className="data-table"><thead><tr><th>Student</th><th>Contact</th><th>College / course</th><th>Academic score</th><th>Family income</th></tr></thead><tbody>{students.map((student) => <tr key={student.id}><td><span className="font-semibold text-slate-800">{student.fullName}</span><span className="mt-1 block text-xs text-slate-500">{student.studentCode}</span></td><td>{student.email}<span className="mt-1 block text-xs text-slate-500">{student.phoneNumber}</span></td><td>{student.collegeName}<span className="mt-1 block text-xs text-slate-500">{student.course}</span></td><td><span className="font-semibold">{student.academicPercentage}%</span><div className="mt-2 h-1.5 w-28 rounded-full bg-slate-100"><div className="h-1.5 rounded-full bg-brand-500" style={{ width: `${Math.min(100, Number(student.academicPercentage || 0))}%` }} /></div></td><td>{money(student.annualFamilyIncome)}</td></tr>)}</tbody></table></div></div> : <EmptyState title="No students found" description="Try another search or clear the current filters." />}
  </>
}

function AdminMetric({ label, value, icon: Icon, tint }) {
  const colors = { brand: 'bg-brand-50 text-brand-700', rose: 'bg-rose-50 text-rose-600', blue: 'bg-sky-50 text-sky-600', amber: 'bg-amber-50 text-amber-600', green: 'bg-emerald-50 text-emerald-600', red: 'bg-red-50 text-red-600' }
  return <div className="rounded-2xl border border-slate-100 bg-white p-5 shadow-card"><div className="flex items-start justify-between"><p className="text-sm font-medium text-slate-500">{label}</p><span className={`grid h-10 w-10 place-items-center rounded-xl ${colors[tint]}`}><Icon size={19} /></span></div><p className="mt-3 text-3xl font-extrabold tracking-tight text-slate-900">{value ?? '—'}</p></div>
}

function Summary({ label, value }) {
  return <div className="rounded-xl border border-slate-100 p-3"><p className="text-xs text-slate-500">{label}</p><p className="mt-1 text-lg font-bold text-slate-800">{value}</p></div>
}

function AdminField({ label, children }) {
  return <label className="block text-sm font-semibold text-slate-700">{label}<span className="mt-1.5 block">{children}</span></label>
}
