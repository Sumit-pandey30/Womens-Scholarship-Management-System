import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { ArrowDown, ArrowRight, Award, BookOpenCheck, Check, ChevronRight, GraduationCap, HeartHandshake, Landmark, ShieldCheck, Sparkles, UsersRound } from 'lucide-react'
import api, { errorMessage } from '../api'
import { useAuth } from '../AuthContext'
import { Alert, PageLoader } from '../components/ui'

const money = (amount) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(Number(amount || 0))

export function HomePage() {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  useEffect(() => {
    api.get('/api/public/home').then((response) => setData(response.data)).catch((reason) => setError(errorMessage(reason)))
  }, [])

  return (
    <div className="min-h-screen bg-white">
      <header className="absolute inset-x-0 top-0 z-10">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-5 py-5 sm:px-8">
          <Link to="/" className="flex items-center gap-2.5"><span className="grid h-10 w-10 place-items-center rounded-2xl bg-brand-700 text-white"><Sparkles size={20} /></span><span className="text-xl font-extrabold tracking-tight text-slate-900">SheScholar</span></Link>
          <nav className="hidden items-center gap-8 text-sm font-medium text-slate-600 md:flex"><a href="#about" className="hover:text-brand-700">About</a><a href="#scholarships" className="hover:text-brand-700">Scholarships</a><a href="#how-it-works" className="hover:text-brand-700">How it works</a></nav>
          <div className="flex items-center gap-2 sm:gap-3"><Link to="/login" className="button-quiet px-3 sm:px-4">Log in</Link><Link to="/register" className="button-primary !py-2.5 !px-4">Get started <ArrowRight size={16} /></Link></div>
        </div>
      </header>

      <section className="relative overflow-hidden bg-gradient-to-br from-[#faf6fc] via-white to-[#fff3f6] pt-32 sm:pt-40">
        <div className="pointer-events-none absolute -right-36 -top-20 h-[480px] w-[480px] rounded-full bg-brand-100/60 blur-3xl" />
        <div className="pointer-events-none absolute -bottom-48 left-[-6rem] h-[400px] w-[400px] rounded-full bg-rose-100/70 blur-3xl" />
        <div className="relative mx-auto grid max-w-7xl items-center gap-12 px-5 pb-20 sm:px-8 lg:grid-cols-[1.05fr_.95fr] lg:pb-28">
          <div><div className="mb-6 inline-flex items-center gap-2 rounded-full border border-brand-100 bg-white/80 px-3 py-1.5 text-xs font-semibold text-brand-700 shadow-card"><Sparkles size={14} /> A brighter future starts with opportunity</div>
            <h1 className="max-w-2xl text-4xl font-extrabold leading-[1.12] tracking-[-.04em] text-slate-950 sm:text-5xl lg:text-[62px]">Her ambition deserves <span className="bg-gradient-to-r from-brand-700 to-rose-500 bg-clip-text text-transparent">every opportunity.</span></h1>
            <p className="mt-6 max-w-xl text-base leading-7 text-slate-600 sm:text-lg">Discover scholarships made to support women in education. Find the right opportunity, apply with confidence, and follow your progress in one place.</p>
            <div className="mt-8 flex flex-wrap gap-3"><Link to="/register" className="button-primary">Explore opportunities <ArrowRight size={17} /></Link><a href="#about" className="button-secondary">Discover our mission</a></div>
            <div className="mt-9 flex flex-wrap items-center gap-x-7 gap-y-3 text-sm text-slate-500"><span className="flex items-center gap-2"><Check size={16} className="text-emerald-600" /> Simple online application</span><span className="flex items-center gap-2"><Check size={16} className="text-emerald-600" /> Transparent status tracking</span></div>
          </div>
          <div className="relative mx-auto w-full max-w-[500px]">
            <div className="absolute -left-7 top-12 z-10 hidden rounded-2xl border border-white bg-white p-4 shadow-soft sm:block"><div className="mb-1 flex items-center gap-2 text-xs font-semibold text-slate-500"><span className="h-2 w-2 rounded-full bg-emerald-500" /> Applications open</div><p className="text-sm font-bold text-slate-800">Your next chapter awaits</p></div>
            <div className="rounded-[2rem] bg-gradient-to-br from-brand-700 via-brand-600 to-rose-500 p-3 shadow-[0_30px_90px_rgba(113,63,142,.25)]">
              <div className="relative min-h-[370px] overflow-hidden rounded-[1.55rem] bg-gradient-to-br from-[#f3e8f8] via-[#f9eff5] to-[#fce5ea] p-6 sm:min-h-[450px] sm:p-9">
                <div className="absolute right-[-35px] top-[-15px] h-56 w-56 rounded-full border-[35px] border-white/40" /><div className="absolute bottom-[-50px] left-[-32px] h-72 w-72 rounded-full bg-rose-200/50" />
                <div className="relative flex h-full min-h-[320px] flex-col justify-between sm:min-h-[380px]">
                  <div className="flex items-center justify-between"><div className="grid h-12 w-12 place-items-center rounded-2xl bg-white/80 text-brand-700 shadow-card"><GraduationCap size={24} /></div><div className="rounded-full bg-white/75 px-3 py-1.5 text-xs font-bold text-brand-700">Your future, funded</div></div>
                  <div className="relative z-10 max-w-xs"><p className="text-sm font-semibold text-brand-700">INVEST IN HER POTENTIAL</p><p className="mt-3 text-3xl font-extrabold leading-tight tracking-tight text-slate-900 sm:text-4xl">Big dreams.<br />Real support.</p><div className="mt-5 flex items-center gap-3 rounded-2xl border border-white/80 bg-white/80 p-3 shadow-card"><span className="grid h-10 w-10 place-items-center rounded-xl bg-rose-100 text-rose-600"><Award size={20} /></span><span><b className="block text-sm text-slate-800">Scholarships for her</b><small className="text-xs text-slate-500">A path to make it happen</small></span><ChevronRight className="ml-auto text-brand-500" size={18} /></div></div>
                </div>
              </div>
            </div>
            <div className="absolute -bottom-5 right-4 hidden rounded-2xl border border-white bg-white px-4 py-3 shadow-soft sm:flex sm:items-center sm:gap-3"><span className="grid h-10 w-10 place-items-center rounded-xl bg-emerald-50 text-emerald-600"><HeartHandshake size={21} /></span><span className="text-sm font-semibold text-slate-700">Helping her move forward</span></div>
          </div>
        </div>
      </section>

      <div className="relative z-10 mx-auto -mt-7 max-w-5xl px-5 sm:px-8"><div className="grid grid-cols-1 divide-y divide-slate-100 rounded-2xl border border-slate-100 bg-white px-5 py-4 shadow-soft sm:grid-cols-3 sm:divide-x sm:divide-y-0 sm:px-8 sm:py-6">
        <div className="flex items-center gap-3 py-3 sm:justify-center sm:py-0"><span className="grid h-11 w-11 place-items-center rounded-xl bg-brand-50 text-brand-700"><BookOpenCheck size={20} /></span><div><p className="text-xl font-extrabold text-slate-900">{data ? data.totalScholarships : '—'}</p><p className="text-xs text-slate-500">Active scholarships</p></div></div>
        <div className="flex items-center gap-3 py-3 sm:justify-center sm:py-0"><span className="grid h-11 w-11 place-items-center rounded-xl bg-rose-50 text-rose-500"><UsersRound size={20} /></span><div><p className="text-xl font-extrabold text-slate-900">{data ? data.totalStudents : '—'}</p><p className="text-xs text-slate-500">Students in our community</p></div></div>
        <div className="flex items-center gap-3 py-3 sm:justify-center sm:py-0"><span className="grid h-11 w-11 place-items-center rounded-xl bg-emerald-50 text-emerald-600"><Landmark size={20} /></span><div><p className="text-xl font-extrabold text-slate-900">{data ? money(data.totalAwardPool) : '—'}</p><p className="text-xs text-slate-500">Scholarship award pool</p></div></div>
      </div></div>

      <section id="about" className="mx-auto max-w-7xl px-5 py-20 sm:px-8 sm:py-28">
        <div className="grid gap-12 lg:grid-cols-[.8fr_1.2fr] lg:items-center"><div><p className="eyebrow">ABOUT THE PORTAL</p><h2 className="section-heading">Education opens doors.<br /><span className="text-brand-700">We help her walk through.</span></h2><p className="mt-5 leading-7 text-slate-600">SheScholar connects women students with scholarship opportunities that support their education and ambitions. Our portal makes it easier to discover programs, submit applications, and stay up to date at every step.</p><Link to="/register" className="mt-6 inline-flex items-center gap-2 text-sm font-bold text-brand-700 hover:text-rose-600">Start your journey <ArrowRight size={16} /></Link></div>
          <div className="grid gap-4 sm:grid-cols-2"><Benefit icon={ShieldCheck} title="A clear process" text="Understand eligibility and know what to expect before you apply." /><Benefit icon={HeartHandshake} title="Built for support" text="Opportunities focused on helping women students reach their goals." /><Benefit icon={BookOpenCheck} title="Everything in one place" text="Explore available scholarships and keep applications organized." /><Benefit icon={UsersRound} title="Your progress, visible" text="Check decisions and administrator remarks through your portal." /></div>
        </div>
      </section>

      <section id="scholarships" className="bg-[#faf8fb] py-20 sm:py-24"><div className="mx-auto max-w-7xl px-5 sm:px-8">
        <div className="mb-9 flex flex-wrap items-end justify-between gap-5"><div><p className="eyebrow">FIND YOUR OPPORTUNITY</p><h2 className="section-heading">Scholarships that support <span className="text-brand-700">your next step.</span></h2></div><Link to="/register" className="button-secondary">View all opportunities <ArrowRight size={16} /></Link></div>
        {error && <Alert>{error}</Alert>}
        {!data && !error ? <PageLoader label="Scholarships load ho rahi hain..." /> : data?.scholarships?.length ? <div className="grid gap-5 md:grid-cols-2 lg:grid-cols-3">{data.scholarships.slice(0, 3).map((scholarship) => <ScholarshipCard key={scholarship.id} scholarship={scholarship} />)}</div> : <div className="rounded-2xl bg-white p-8 text-center text-slate-500">Abhi koi scholarship available nahi hai.</div>}
      </div></section>

      <section id="how-it-works" className="mx-auto max-w-7xl px-5 py-20 sm:px-8 sm:py-24"><div className="mx-auto max-w-2xl text-center"><p className="eyebrow">YOUR JOURNEY</p><h2 className="section-heading">From discovery to <span className="text-brand-700">possibility.</span></h2><p className="mt-4 text-slate-500">Three simple steps to move closer to your education goals.</p></div><div className="mt-12 grid gap-6 md:grid-cols-3"><Step number="01" title="Create your account" text="Tell us a little about yourself and your education." /><Step number="02" title="Find your fit" text="Browse scholarships and review their eligibility requirements." /><Step number="03" title="Apply & follow along" text="Submit your application and track its status from your dashboard." /></div></section>
      <section className="mx-5 mb-16 overflow-hidden rounded-[2rem] bg-gradient-to-r from-brand-800 via-brand-700 to-[#a74786] sm:mx-8"><div className="mx-auto flex max-w-7xl flex-col items-start justify-between gap-7 px-7 py-12 sm:px-12 md:flex-row md:items-center md:py-14"><div><p className="mb-2 text-sm font-semibold text-white/70">YOUR FUTURE IS WORTH INVESTING IN</p><h2 className="max-w-xl text-3xl font-extrabold tracking-tight text-white sm:text-4xl">Ready to discover what's possible?</h2></div><Link to="/register" className="inline-flex items-center gap-2 rounded-xl bg-white px-5 py-3 text-sm font-bold text-brand-800 shadow-card hover:bg-brand-50">Create your free account <ArrowRight size={17} /></Link></div></section>
      <footer className="border-t border-slate-100 px-5 py-7 text-center text-sm text-slate-500">© {new Date().getFullYear()} SheScholar · Empowering her future, one opportunity at a time.</footer>
    </div>
  )
}

function Benefit({ icon: Icon, title, text }) {
  return <div className="rounded-2xl border border-slate-100 bg-white p-5 shadow-card"><span className="mb-4 grid h-11 w-11 place-items-center rounded-xl bg-brand-50 text-brand-700"><Icon size={20} /></span><h3 className="font-bold text-slate-900">{title}</h3><p className="mt-2 text-sm leading-6 text-slate-500">{text}</p></div>
}

function ScholarshipCard({ scholarship }) {
  return <article className="flex flex-col rounded-2xl border border-slate-100 bg-white p-5 shadow-card transition hover:-translate-y-1 hover:shadow-soft"><div className="mb-4 flex items-start justify-between gap-3"><span className="grid h-11 w-11 place-items-center rounded-xl bg-gradient-to-br from-brand-100 to-rose-100 text-brand-700"><Award size={21} /></span><span className="rounded-full bg-emerald-50 px-3 py-1 text-[11px] font-bold text-emerald-700">OPEN</span></div><p className="mb-1 text-xs font-bold uppercase tracking-wider text-brand-600">{scholarship.scholarshipCode}</p><h3 className="text-lg font-bold text-slate-900">{scholarship.scholarshipName}</h3><p className="mt-2 line-clamp-2 min-h-12 text-sm leading-6 text-slate-500">{scholarship.description}</p><div className="mt-5 flex items-end justify-between border-t border-slate-100 pt-4"><div><p className="text-xs text-slate-500">Award amount</p><p className="text-xl font-extrabold text-brand-800">{money(scholarship.amount)}</p></div><Link to="/register" className="button-secondary !px-3 !py-2 !text-xs">Explore <ArrowRight size={14} /></Link></div></article>
}

function Step({ number, title, text }) {
  return <div className="rounded-2xl border border-slate-100 bg-white p-6 shadow-card"><p className="mb-6 text-3xl font-extrabold text-brand-200">{number}</p><h3 className="text-lg font-bold text-slate-900">{title}</h3><p className="mt-2 text-sm leading-6 text-slate-500">{text}</p></div>
}

export function LoginPage() {
  const location = useLocation()
  const [portal, setPortal] = useState('STUDENT')
  const [identifier, setIdentifier] = useState(location.state?.identifier || '')
  const [password, setPassword] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const { login } = useAuth()
  const navigate = useNavigate()
  const submit = async (event) => {
    event.preventDefault()
    setError('')
    setBusy(true)
    try {
      const user = await login(identifier, password, portal)
      navigate(user.role === 'ADMIN' ? '/admin/dashboard' : '/student/dashboard', { replace: true })
    } catch (reason) { setError(errorMessage(reason)) } finally { setBusy(false) }
  }
  return <AuthFrame title="Welcome back" subtitle="Log in to continue your scholarship journey.">
    <div className="mb-5 grid grid-cols-2 rounded-xl bg-slate-100 p-1"><button type="button" onClick={() => setPortal('STUDENT')} className={`rounded-lg py-2.5 text-sm font-semibold ${portal === 'STUDENT' ? 'bg-white text-brand-800 shadow-card' : 'text-slate-500'}`}>Student login</button><button type="button" onClick={() => setPortal('ADMIN')} className={`rounded-lg py-2.5 text-sm font-semibold ${portal === 'ADMIN' ? 'bg-white text-brand-800 shadow-card' : 'text-slate-500'}`}>Admin login</button></div>
    <Alert>{error}</Alert>
    <form onSubmit={submit} className="space-y-4"><Field label="Email or Student / Admin ID"><input className="form-input" required autoComplete="username" value={identifier} onChange={(e) => setIdentifier(e.target.value)} placeholder="you@example.com or STU1001" /></Field><Field label="Password"><input className="form-input" type="password" required autoComplete="current-password" value={password} onChange={(e) => setPassword(e.target.value)} placeholder="Enter your password" /></Field><button className="button-primary mt-2 w-full" disabled={busy}>{busy ? 'Logging in...' : 'Log in to your account'} {!busy && <ArrowRight size={16} />}</button></form>
    <p className="mt-6 text-center text-sm text-slate-500">New to SheScholar? <Link to="/register" className="font-bold text-brand-700 hover:text-rose-600">Create an account</Link></p>
  </AuthFrame>
}

export function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ fullName: '', email: '', password: '', phoneNumber: '', collegeName: '', course: '', annualFamilyIncome: '', academicPercentage: '' })
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const update = (event) => setForm({ ...form, [event.target.name]: event.target.value })
  const submit = async (event) => {
    event.preventDefault()
    setError('')
    setBusy(true)
    try {
      const result = await register({ ...form, annualFamilyIncome: Number(form.annualFamilyIncome), academicPercentage: Number(form.academicPercentage) })
      setSuccess(`${result.message} Ab aap login kar sakti hain.`)
      setTimeout(() => navigate('/login', { state: { identifier: form.email } }), 1200)
    } catch (reason) { setError(errorMessage(reason)) } finally { setBusy(false) }
  }
  return <AuthFrame title="Start your journey" subtitle="Create your student account and find your opportunity." wide>
    <Alert>{error}</Alert><Alert type="success">{success}</Alert>
    <form onSubmit={submit} className="grid gap-4 sm:grid-cols-2">
      <Field label="Full name"><input className="form-input" name="fullName" required maxLength={120} value={form.fullName} onChange={update} placeholder="Your full name" /></Field>
      <Field label="Email address"><input className="form-input" name="email" type="email" required maxLength={150} value={form.email} onChange={update} placeholder="you@example.com" /></Field>
      <Field label="Password"><input className="form-input" name="password" type="password" minLength={6} maxLength={100} required value={form.password} onChange={update} placeholder="At least 6 characters" /></Field>
      <Field label="Phone number"><input className="form-input" name="phoneNumber" inputMode="numeric" pattern="[0-9]{10}" maxLength={10} required value={form.phoneNumber} onChange={update} placeholder="10-digit mobile number" /></Field>
      <Field label="College"><input className="form-input" name="collegeName" maxLength={180} required value={form.collegeName} onChange={update} placeholder="College or university" /></Field>
      <Field label="Course"><input className="form-input" name="course" maxLength={120} required value={form.course} onChange={update} placeholder="e.g. B.Tech Computer Science" /></Field>
      <Field label="Annual family income (₹)"><input className="form-input" name="annualFamilyIncome" type="number" min="0" step="0.01" required value={form.annualFamilyIncome} onChange={update} placeholder="e.g. 250000" /></Field>
      <Field label="Academic percentage (%)"><input className="form-input" name="academicPercentage" type="number" min="0" max="100" step="0.01" required value={form.academicPercentage} onChange={update} placeholder="0–100" /></Field>
      <div className="mt-2 sm:col-span-2"><button className="button-primary w-full" disabled={busy}>{busy ? 'Creating account...' : 'Create student account'} {!busy && <ArrowRight size={16} />}</button><p className="mt-3 text-center text-xs text-slate-500">By creating an account, you agree to provide accurate application information.</p></div>
    </form>
  </AuthFrame>
}

function AuthFrame({ title, subtitle, children, wide = false }) {
  return <div className="flex min-h-screen items-center justify-center bg-gradient-to-br from-[#faf6fc] via-white to-[#fff2f5] px-4 py-10"><div className={`w-full ${wide ? 'max-w-3xl' : 'max-w-md'}`}><Link to="/" className="mb-6 flex items-center justify-center gap-2 text-xl font-extrabold text-slate-900"><span className="grid h-9 w-9 place-items-center rounded-xl bg-brand-700 text-white"><Sparkles size={18} /></span>SheScholar</Link><div className="rounded-3xl border border-white bg-white p-6 shadow-soft sm:p-8"><h1 className="text-2xl font-extrabold tracking-tight text-slate-900">{title}</h1><p className="mb-6 mt-2 text-sm text-slate-500">{subtitle}</p>{children}</div><p className="mt-5 text-center text-xs text-slate-400"><Link to="/" className="inline-flex items-center gap-1 hover:text-brand-700"><ArrowDown className="rotate-90" size={13} />Back to home</Link></p></div></div>
}

function Field({ label, children }) {
  return <label className="block text-sm font-semibold text-slate-700">{label}<span className="mt-1.5 block">{children}</span></label>
}
