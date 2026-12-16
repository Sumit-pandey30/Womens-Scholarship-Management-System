import { useState } from 'react'
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom'
import { Bell, BookOpen, ChevronDown, CircleHelp, LayoutDashboard, LogOut, Menu, Settings, ShieldCheck, Users, X } from 'lucide-react'
import { useAuth } from '../AuthContext'

const studentLinks = [
  { to: '/student/dashboard', label: 'Overview', icon: LayoutDashboard },
  { to: '/student/scholarships', label: 'Find scholarships', icon: BookOpen },
  { to: '/student/applications', label: 'My applications', icon: ShieldCheck },
  { to: '/student/profile', label: 'My profile', icon: Settings }
]
const adminLinks = [
  { to: '/admin/dashboard', label: 'Overview', icon: LayoutDashboard },
  { to: '/admin/applications', label: 'Applications', icon: ShieldCheck },
  { to: '/admin/scholarships', label: 'Scholarships', icon: BookOpen },
  { to: '/admin/students', label: 'Students', icon: Users }
]

export function PortalLayout({ role }) {
  const { user, logout } = useAuth()
  const [open, setOpen] = useState(false)
  const [menu, setMenu] = useState(false)
  const navigate = useNavigate()
  const links = role === 'ADMIN' ? adminLinks : studentLinks
  const signOut = async () => {
    try { await logout() } finally { navigate('/') }
  }

  return (
    <div className="min-h-screen bg-[#f8f6fa]">
      {open && <button className="fixed inset-0 z-30 bg-slate-950/30 lg:hidden" onClick={() => setOpen(false)} aria-label="Close navigation" />}
      <aside className={`fixed inset-y-0 left-0 z-40 flex w-[260px] flex-col border-r border-brand-100 bg-white px-5 py-6 transition-transform lg:translate-x-0 ${open ? 'translate-x-0' : '-translate-x-full'}`}>
        <div className="mb-9 flex items-center justify-between px-1">
          <Link to="/" className="flex items-center gap-3">
            <span className="grid h-10 w-10 place-items-center rounded-2xl bg-gradient-to-br from-brand-700 to-rose-500 text-white"><span className="text-lg font-bold">S</span></span>
            <span><span className="block text-lg font-extrabold tracking-tight text-slate-900">SheScholar</span><span className="block text-[10px] font-semibold uppercase tracking-[.15em] text-brand-600">Empowering her future</span></span>
          </Link>
          <button onClick={() => setOpen(false)} className="text-slate-400 lg:hidden" aria-label="Close menu"><X size={20} /></button>
        </div>
        <div className="mb-3 px-3 text-[10px] font-bold uppercase tracking-[.18em] text-slate-400">{role === 'ADMIN' ? 'Administration' : 'Student portal'}</div>
        <nav className="space-y-1">
          {links.map(({ to, label, icon: Icon }) => <NavLink key={to} to={to} onClick={() => setOpen(false)} className={({ isActive }) => `nav-link ${isActive ? 'nav-link-active' : ''}`}><Icon size={18} strokeWidth={1.8} />{label}</NavLink>)}
        </nav>
        <div className="mt-auto">
          <div className="rounded-2xl bg-brand-50 p-4">
            <div className="mb-2 flex items-center gap-2 text-sm font-bold text-brand-800"><CircleHelp size={17} />Need help?</div>
            <p className="mb-3 text-xs leading-5 text-brand-700">Questions about your scholarship application?</p>
            <a href="mailto:support@wscholars.org" className="text-xs font-bold text-brand-800 underline underline-offset-2">Contact support</a>
          </div>
          <div className="mt-5 flex items-center gap-3 border-t border-slate-100 pt-4">
            <div className="grid h-10 w-10 shrink-0 place-items-center rounded-full bg-gradient-to-br from-brand-200 to-rose-100 font-bold text-brand-800">{user?.fullName?.charAt(0)?.toUpperCase() || 'U'}</div>
            <div className="min-w-0 flex-1"><p className="truncate text-sm font-semibold text-slate-800">{user?.fullName}</p><p className="text-xs text-slate-500">{role === 'ADMIN' ? 'Administrator' : user?.userCode}</p></div>
            <button onClick={signOut} title="Sign out" className="rounded-lg p-2 text-slate-400 hover:bg-rose-50 hover:text-rose-600"><LogOut size={17} /></button>
          </div>
        </div>
      </aside>
      <div className="lg:pl-[260px]">
        <header className="sticky top-0 z-20 flex h-[70px] items-center justify-between border-b border-slate-100 bg-white/90 px-4 backdrop-blur-md sm:px-8">
          <div className="flex items-center gap-3"><button className="rounded-lg p-2 text-slate-600 hover:bg-slate-100 lg:hidden" onClick={() => setOpen(true)} aria-label="Open menu"><Menu size={21} /></button><div className="text-sm text-slate-500">Welcome back, <span className="font-semibold text-slate-800">{user?.fullName?.split(' ')[0]}</span></div></div>
          <div className="relative flex items-center gap-3">
            <Link to={role === 'ADMIN' ? '/admin/applications' : '/student/applications'} className="relative rounded-xl p-2.5 text-slate-500 hover:bg-brand-50" title="View applications" aria-label="View applications"><Bell size={18} /></Link>
            <button onClick={() => setMenu(!menu)} className="flex items-center gap-2 rounded-xl p-1.5 hover:bg-slate-50"><span className="grid h-8 w-8 place-items-center rounded-full bg-brand-100 text-sm font-bold text-brand-800">{user?.fullName?.charAt(0)}</span><ChevronDown size={15} className="text-slate-400" /></button>
            {menu && <div className="absolute right-0 top-12 z-30 w-44 rounded-xl border border-slate-100 bg-white p-1.5 shadow-soft"><button onClick={signOut} className="flex w-full items-center gap-2 rounded-lg px-3 py-2 text-sm text-slate-600 hover:bg-rose-50 hover:text-rose-600"><LogOut size={16} />Sign out</button></div>}
          </div>
        </header>
        <main className="mx-auto max-w-[1440px] px-4 py-7 sm:px-8 sm:py-9"><Outlet /></main>
      </div>
    </div>
  )
}

export function PublicLayout() {
  return <Outlet />
}
