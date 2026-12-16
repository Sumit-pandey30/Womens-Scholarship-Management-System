import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { ArrowRight, Award, BookOpen, CheckCircle2, Clock3, GraduationCap, UserRound, XCircle } from 'lucide-react'
import api, { errorMessage } from '../api'
import { Alert, EmptyState, PageLoader, SearchBox, SectionTitle, StatusBadge } from '../components/ui'
import { useAuth } from '../AuthContext'

const money = (amount) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(Number(amount || 0))
const prettyDate = (date) => date ? new Date(`${date}T00:00:00`).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' }) : '—'

export function StudentDashboard() {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  useEffect(() => { api.get('/api/student/dashboard').then((r) => setData(r.data)).catch((e) => setError(errorMessage(e))) }, [])
  if (!data && !error) return <PageLoader label="Dashboard data load ho raha hai..." />
  return <>
    <SectionTitle eyebrow="STUDENT OVERVIEW" title={`Namaste, ${data?.student?.fullName?.split(' ')[0] || 'Student'}!`} description="Yahan se apni scholarship journey ka har update track karein." action={<Link to="/student/scholarships" className="button-primary">Find scholarships <ArrowRight size={16} /></Link>} />
    <Alert>{error}</Alert>
    {data && <>
      <div className="mb-7 grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <Metric label="Total applications" value={data.totalApplications} icon={BookOpen} accent="brand" detail="Submitted so far" />
        <Metric label="Pending review" value={data.pendingCount} icon={Clock3} accent="amber" detail="Awaiting a decision" />
        <Metric label="Approved" value={data.approvedCount} icon={CheckCircle2} accent="green" detail="Congratulations!" />
        <Metric label="Rejected" value={data.rejectedCount} icon={XCircle} accent="rose" detail="Keep exploring options" />
      </div>
      <div className="grid gap-6 xl:grid-cols-[1.4fr_.8fr]">
        <section className="rounded-2xl border border-slate-100 bg-white p-5 shadow-card sm:p-6">
          <div className="mb-5 flex items-center justify-between"><div><h2 className="text-lg font-bold text-slate-900">Recent applications</h2><p className="mt-1 text-sm text-slate-500">A quick look at your latest submissions.</p></div><Link to="/student/applications" className="text-sm font-bold text-brand-700 hover:text-rose-600">View all <ArrowRight className="ml-1 inline" size={15} /></Link></div>
          {data.recentApplications?.length ? <div className="space-y-3">{data.recentApplications.slice(0, 5).map((app) => <div key={app.id} className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-slate-100 p-4"><div className="flex items-center gap-3"><span className="grid h-10 w-10 place-items-center rounded-xl bg-brand-50 text-brand-700"><Award size={19} /></span><div><p className="font-semibold text-slate-800">{app.scholarshipName}</p><p className="mt-0.5 text-xs text-slate-500">{app.applicationCode} · {prettyDate(app.applicationDate)}</p></div></div><StatusBadge status={app.status} /></div>)}</div> : <EmptyState title="No applications yet" description="Browse scholarships that match your goals and submit your first application." />}
        </section>
        <section className="rounded-2xl bg-gradient-to-br from-brand-800 to-[#9c4c91] p-6 text-white shadow-soft">
          <div className="flex items-center justify-between"><div><p className="text-sm font-medium text-white/75">Opportunities for you</p><p className="mt-1 text-4xl font-extrabold">{data.eligibleCount}</p><p className="mt-1 text-sm text-white/75">eligible scholarships available</p></div><span className="grid h-14 w-14 place-items-center rounded-2xl bg-white/15"><GraduationCap size={28} /></span></div>
          <div className="my-6 h-px bg-white/20" /><p className="text-sm leading-6 text-white/80">Your profile is your key to finding financial support. Keep your details current to see opportunities that fit.</p>
          <Link to="/student/scholarships?filter=eligible" className="mt-5 inline-flex items-center gap-2 rounded-xl bg-white px-4 py-2.5 text-sm font-bold text-brand-800 hover:bg-brand-50">See eligible scholarships <ArrowRight size={16} /></Link>
        </section>
      </div>
      <section className="mt-6 rounded-2xl border border-slate-100 bg-white p-5 shadow-card sm:p-6"><div className="mb-4 flex items-center justify-between"><div><h2 className="text-lg font-bold text-slate-900">Scholarships to explore</h2><p className="mt-1 text-sm text-slate-500">Live opportunities from the scholarship portal.</p></div><Link to="/student/scholarships" className="text-sm font-bold text-brand-700">Browse all <ArrowRight className="ml-1 inline" size={15} /></Link></div>
        {data.availableScholarships?.length ? <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">{data.availableScholarships.slice(0, 3).map((scholarship) => <ScholarshipTile key={scholarship.id} scholarship={scholarship} />)}</div> : <EmptyState title="No scholarships listed" description="Please check again later." />}
      </section>
    </>}
  </>
}

export function StudentScholarships() {
  const params = new URLSearchParams(window.location.search)
  const [search, setSearch] = useState('')
  const [filter, setFilter] = useState(params.get('filter') === 'eligible' ? 'eligible' : 'all')
  const [scholarships, setScholarships] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [busyId, setBusyId] = useState(null)

  const fetchScholarships = async (keyword = search, currentFilter = filter) => {
    setError('')
    try {
      const { data } = await api.get('/api/student/scholarships', { params: { search: keyword, filter: currentFilter } })
      setScholarships(data.scholarships)
    } catch (reason) { setError(errorMessage(reason)) }
  }
  useEffect(() => { fetchScholarships('', filter) }, [filter])
  useEffect(() => {
    const timer = setTimeout(() => fetchScholarships(search, filter), 250)
    return () => clearTimeout(timer)
  }, [search])

  const apply = async (scholarship) => {
    if (scholarship.alreadyApplied || !scholarship.eligible) return
    if (!window.confirm(`"${scholarship.scholarshipName}" ke liye application submit karein?`)) return
    setBusyId(scholarship.id)
    setError('')
    setNotice('')
    try {
      const { data } = await api.post(`/api/student/apply/${scholarship.id}`)
      setNotice(data.message)
      await fetchScholarships()
    } catch (reason) { setError(errorMessage(reason)) } finally { setBusyId(null) }
  }

  return <>
    <SectionTitle eyebrow="EXPLORE OPPORTUNITIES" title="Find your scholarship" description="Eligibility check karein, scholarship details dekhein, aur yahin se apply karein." />
    <Alert>{error}</Alert><Alert type="success">{notice}</Alert>
    <div className="mb-6 flex flex-col gap-3 rounded-2xl border border-slate-100 bg-white p-4 shadow-card sm:flex-row">
      <SearchBox value={search} onChange={setSearch} placeholder="Scholarship name, description, or code..." />
      <select className="form-input sm:w-52" value={filter} onChange={(e) => setFilter(e.target.value)} aria-label="Filter scholarships"><option value="all">All scholarships</option><option value="eligible">Eligible for me</option></select>
    </div>
    {scholarships === null && !error ? <PageLoader label="Scholarships load ho rahi hain..." /> : error ? null : scholarships?.length ? <div className="grid gap-5 md:grid-cols-2 xl:grid-cols-3">{scholarships.map((scholarship) => <ScholarshipCard key={scholarship.id} scholarship={scholarship} onApply={apply} busy={busyId === scholarship.id} />)}</div> : <EmptyState title="No scholarships found" description={search ? "Search terms ya filter badal kar dekhein." : "Is filter mein abhi koi scholarship available nahi hai."} />}
  </>
}

export function StudentApplications() {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  useEffect(() => { api.get('/api/student/applications').then((r) => setData(r.data)).catch((e) => setError(errorMessage(e))) }, [])
  if (!data && !error) return <PageLoader label="Applications load ho rahi hain..." />
  return <>
    <SectionTitle eyebrow="APPLICATION TRACKER" title="My applications" description="Har application ka status, submission date aur administrator remarks yahan dekhein." action={<Link to="/student/scholarships" className="button-primary">Find scholarships <ArrowRight size={16} /></Link>} />
    <Alert>{error}</Alert>
    {data && <><div className="mb-6 grid gap-4 sm:grid-cols-2 xl:grid-cols-4"><Metric label="All applications" value={data.totalCount} icon={BookOpen} accent="brand" /><Metric label="Pending" value={data.pendingCount} icon={Clock3} accent="amber" /><Metric label="Approved" value={data.approvedCount} icon={CheckCircle2} accent="green" /><Metric label="Rejected" value={data.rejectedCount} icon={XCircle} accent="rose" /></div>
      {data.applications?.length ? <div className="overflow-hidden rounded-2xl border border-slate-100 bg-white shadow-card"><div className="overflow-x-auto"><table className="data-table"><thead><tr><th>Scholarship</th><th>Application ID</th><th>Submitted</th><th>Award amount</th><th>Status</th><th>Admin remarks</th></tr></thead><tbody>{data.applications.map((app) => <tr key={app.id}><td><span className="font-semibold text-slate-800">{app.scholarshipName}</span><span className="mt-1 block text-xs text-slate-500">{app.scholarshipCode}</span></td><td>{app.applicationCode}</td><td>{prettyDate(app.applicationDate)}</td><td className="font-semibold">{money(app.scholarshipAmount)}</td><td><StatusBadge status={app.status} /></td><td className="max-w-[240px] whitespace-normal">{app.adminRemarks || <span className="text-slate-400">No remarks yet</span>}</td></tr>)}</tbody></table></div></div> : <EmptyState title="No applications submitted" description="Browse the scholarship catalogue and apply for opportunities that suit you." />}</>}
  </>
}

export function StudentProfile() {
  const { refreshUser } = useAuth()
  const [form, setForm] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [busy, setBusy] = useState(false)
  useEffect(() => { api.get('/api/student/profile').then(({ data }) => setForm({ ...data, newPassword: '' })).catch((e) => setError(errorMessage(e))) }, [])
  const update = (e) => setForm({ ...form, [e.target.name]: e.target.value })
  const submit = async (e) => {
    e.preventDefault()
    setError('')
    setNotice('')
    setBusy(true)
    const payload = {
      fullName: form.fullName,
      phoneNumber: form.phoneNumber,
      course: form.course,
      collegeName: form.collegeName,
      annualFamilyIncome: Number(form.annualFamilyIncome),
      academicPercentage: Number(form.academicPercentage)
    }
    if (form.newPassword) payload.newPassword = form.newPassword
    try {
      const { data } = await api.put('/api/student/profile', payload)
      setForm({ ...data.student, newPassword: '' })
      await refreshUser()
      setNotice(data.message)
    } catch (reason) { setError(errorMessage(reason)) } finally { setBusy(false) }
  }
  if (!form && !error) return <PageLoader label="Profile load ho rahi hai..." />
  return <><SectionTitle eyebrow="YOUR ACCOUNT" title="My profile" description="Apni student details updated rakhein taaki eligibility accurate rahe." /><Alert>{error}</Alert><Alert type="success">{notice}</Alert>
    {form && <form onSubmit={submit} className="max-w-3xl rounded-2xl border border-slate-100 bg-white p-5 shadow-card sm:p-7"><div className="mb-6 flex items-center gap-4 border-b border-slate-100 pb-5"><span className="grid h-14 w-14 place-items-center rounded-2xl bg-brand-50 text-brand-700"><UserRound size={25} /></span><div><h2 className="font-bold text-slate-900">{form.fullName}</h2><p className="text-sm text-slate-500">{form.studentCode} · {form.email}</p></div></div>
      <div className="grid gap-4 sm:grid-cols-2"><ProfileField label="Full name"><input className="form-input" name="fullName" value={form.fullName} onChange={update} required maxLength={120} /></ProfileField><ProfileField label="Phone number"><input className="form-input" name="phoneNumber" value={form.phoneNumber} onChange={update} required pattern="[0-9]{10}" maxLength={10} /></ProfileField><ProfileField label="College"><input className="form-input" name="collegeName" value={form.collegeName} onChange={update} required maxLength={180} /></ProfileField><ProfileField label="Course"><input className="form-input" name="course" value={form.course} onChange={update} required maxLength={120} /></ProfileField><ProfileField label="Annual family income (₹)"><input className="form-input" name="annualFamilyIncome" type="number" min="0" step="0.01" value={form.annualFamilyIncome} onChange={update} required /></ProfileField><ProfileField label="Academic percentage (%)"><input className="form-input" name="academicPercentage" type="number" min="0" max="100" step="0.01" value={form.academicPercentage} onChange={update} required /></ProfileField><ProfileField label="New password (optional)"><input className="form-input" name="newPassword" type="password" minLength={6} maxLength={100} value={form.newPassword} onChange={update} placeholder="Leave blank to keep current" /></ProfileField></div><button className="button-primary mt-6" disabled={busy}>{busy ? 'Saving...' : 'Save profile changes'} <ArrowRight size={16} /></button>
    </form>}</>
}

function Metric({ label, value, icon: Icon, accent, detail }) {
  const colors = { brand: 'bg-brand-50 text-brand-700', amber: 'bg-amber-50 text-amber-600', green: 'bg-emerald-50 text-emerald-600', rose: 'bg-rose-50 text-rose-600' }
  return <div className="rounded-2xl border border-slate-100 bg-white p-5 shadow-card"><div className="flex items-start justify-between"><span className="text-sm font-medium text-slate-500">{label}</span><span className={`grid h-10 w-10 place-items-center rounded-xl ${colors[accent]}`}><Icon size={19} /></span></div><p className="mt-3 text-3xl font-extrabold tracking-tight text-slate-900">{value ?? '—'}</p>{detail && <p className="mt-1 text-xs text-slate-400">{detail}</p>}</div>
}

function ScholarshipTile({ scholarship }) {
  return <div className="flex flex-col rounded-xl border border-slate-100 p-4"><div className="flex items-start justify-between gap-3"><span className="font-bold text-slate-800">{scholarship.scholarshipName}</span>{scholarship.eligible ? <span className="text-[11px] font-bold text-emerald-600">ELIGIBLE</span> : <span className="text-[11px] font-semibold text-slate-400">CHECK FIT</span>}</div><p className="mt-2 line-clamp-2 text-sm text-slate-500">{scholarship.description}</p><div className="mt-auto flex items-center justify-between pt-4"><span className="font-bold text-brand-800">{money(scholarship.amount)}</span><Link to="/student/scholarships" className="text-xs font-bold text-brand-700">Details <ArrowRight className="ml-1 inline" size={13} /></Link></div></div>
}

function ScholarshipCard({ scholarship, onApply, busy }) {
  const applied = scholarship.alreadyApplied
  const eligible = scholarship.eligible
  return <article className="flex flex-col rounded-2xl border border-slate-100 bg-white p-5 shadow-card transition hover:shadow-soft"><div className="mb-4 flex items-start justify-between gap-3"><span className="grid h-11 w-11 place-items-center rounded-xl bg-gradient-to-br from-brand-100 to-rose-100 text-brand-700"><Award size={21} /></span><span className={`rounded-full px-3 py-1 text-[11px] font-bold ${applied ? 'bg-brand-50 text-brand-700' : eligible ? 'bg-emerald-50 text-emerald-700' : 'bg-amber-50 text-amber-700'}`}>{applied ? 'APPLIED' : eligible ? 'ELIGIBLE' : 'NOT ELIGIBLE'}</span></div><p className="text-xs font-bold uppercase tracking-wider text-brand-600">{scholarship.scholarshipCode}</p><h2 className="mt-1 text-lg font-bold text-slate-900">{scholarship.scholarshipName}</h2><p className="mt-2 min-h-12 text-sm leading-6 text-slate-500">{scholarship.description}</p>
    <div className="my-4 grid grid-cols-2 gap-3 rounded-xl bg-slate-50 p-3"><div><span className="block text-xs text-slate-500">Award amount</span><strong className="mt-1 block text-lg text-brand-800">{money(scholarship.amount)}</strong></div><div><span className="block text-xs text-slate-500">Minimum marks</span><strong className="mt-1 block text-sm text-slate-800">{scholarship.minimumPercentage}%</strong></div></div>
    <div className="mb-4 flex-1"><p className="text-xs font-bold uppercase tracking-wider text-slate-500">Eligibility</p><p className="mt-1 text-sm leading-5 text-slate-600">{scholarship.eligibilityCriteria}</p><p className="mt-2 text-xs text-slate-500">Family income up to {money(scholarship.maxFamilyIncome)}</p>{!eligible && scholarship.ineligibilityReason && <p className="mt-2 text-xs font-medium text-amber-700">{scholarship.ineligibilityReason}</p>}</div>
    <button onClick={() => onApply(scholarship)} disabled={!eligible || applied || busy} className={`mt-auto w-full ${eligible && !applied ? 'button-primary' : 'button-disabled'}`}>{busy ? 'Submitting...' : applied ? `Applied · ${scholarship.applicationStatus || 'PENDING'}` : eligible ? 'Apply now' : 'Not eligible'}{eligible && !applied && !busy && <ArrowRight size={15} />}</button>
  </article>
}

function ProfileField({ label, children }) {
  return <label className="block text-sm font-semibold text-slate-700">{label}<span className="mt-1.5 block">{children}</span></label>
}
