import { AlertCircle, CheckCircle2, LoaderCircle, Search } from 'lucide-react'

export function PageLoader({ label = 'Loading...' }) {
  return <div className="flex min-h-[220px] items-center justify-center gap-3 text-brand-700"><LoaderCircle className="animate-spin" size={21} />{label}</div>
}

export function Alert({ type = 'error', children, onClose }) {
  if (!children) return null
  const success = type === 'success'
  const Icon = success ? CheckCircle2 : AlertCircle
  return (
    <div role="status" className={`mb-5 flex items-start gap-2 rounded-xl border px-4 py-3 text-sm ${success ? 'border-emerald-200 bg-emerald-50 text-emerald-800' : 'border-rose-200 bg-rose-50 text-rose-800'}`}>
      <Icon className="mt-0.5 shrink-0" size={17} />
      <span className="flex-1">{children}</span>
      {onClose && <button className="font-semibold" onClick={onClose} aria-label="Dismiss">×</button>}
    </div>
  )
}

export function SearchBox({ value, onChange, placeholder = 'Search...' }) {
  return <label className="relative block"><Search className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={17} /><input className="form-input pl-10" value={value} onChange={(event) => onChange(event.target.value)} placeholder={placeholder} /></label>
}

export function SectionTitle({ eyebrow, title, description, action }) {
  return <div className="mb-7 flex flex-wrap items-end justify-between gap-4"><div>{eyebrow && <p className="mb-1 text-xs font-bold uppercase tracking-[.16em] text-brand-600">{eyebrow}</p>}<h1 className="text-2xl font-bold tracking-tight text-slate-900 sm:text-3xl">{title}</h1>{description && <p className="mt-2 max-w-2xl text-sm text-slate-500">{description}</p>}</div>{action}</div>
}

export function StatusBadge({ status }) {
  const styles = { PENDING: 'bg-amber-50 text-amber-700 ring-amber-200', APPROVED: 'bg-emerald-50 text-emerald-700 ring-emerald-200', REJECTED: 'bg-rose-50 text-rose-700 ring-rose-200' }
  return <span className={`inline-flex rounded-full px-2.5 py-1 text-xs font-semibold ring-1 ring-inset ${styles[status] || 'bg-slate-100 text-slate-600 ring-slate-200'}`}>{status || 'N/A'}</span>
}

export function EmptyState({ title, description }) {
  return <div className="rounded-2xl border border-dashed border-slate-200 bg-white px-6 py-12 text-center"><div className="mx-auto mb-3 grid h-12 w-12 place-items-center rounded-2xl bg-brand-50 text-brand-700">✦</div><h3 className="font-semibold text-slate-800">{title}</h3><p className="mt-1 text-sm text-slate-500">{description}</p></div>
}
