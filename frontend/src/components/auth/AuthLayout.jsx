import { CheckCircle2, Info } from 'lucide-react';
import { Navbar } from '../common/Navbar';
import './AuthLayout.css';

export function AuthLayout({
  role = 'student',
  badgeLabel,
  asideTitle,
  asideDescription,
  highlights = [],
  title,
  subtitle,
  children,
}) {
  const isAdmin = role === 'admin';

  return (
    <div className="auth-page">
      <Navbar />

      <main className="auth-main">
        <div className="auth-wrapper animate-fade-up">
          <aside className={`auth-aside ${isAdmin ? 'is-admin' : ''}`}>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '18px' }}>
              <span className="auth-aside-badge">{badgeLabel}</span>
              <h2 style={{ color: '#ffffff', fontSize: '26px', fontWeight: 800, lineHeight: 1.2 }}>
                {asideTitle}
              </h2>
              <p style={{ color: 'rgba(255,255,255,0.88)', fontSize: '14.5px', lineHeight: 1.6 }}>
                {asideDescription}
              </p>

              {highlights.length > 0 ? (
                <ul className="auth-aside-list">
                  {highlights.map((item) => (
                    <li key={item}>
                      <CheckCircle2 size={17} style={{ flexShrink: 0, marginTop: '2px' }} />
                      <span>{item}</span>
                    </li>
                  ))}
                </ul>
              ) : null}
            </div>

            <div className="auth-aside-note">
              <div style={{ display: 'flex', alignItems: 'center', gap: '6px', fontWeight: 600, marginBottom: '4px' }}>
                <Info size={14} />
                Prototype Session Notice
              </div>
              Your session stores only non-sensitive profile details. Passwords are never saved in
              browser storage.
            </div>
          </aside>

          <section className="auth-card">
            <div>
              <span className={`badge ${isAdmin ? 'badge-success' : 'badge-primary'}`} style={{ marginBottom: '12px' }}>
                {badgeLabel}
              </span>
              <h1 style={{ fontSize: '25px', fontWeight: 800, marginBottom: '6px' }}>{title}</h1>
              <p style={{ fontSize: '14px', color: 'var(--color-ink-500)' }}>{subtitle}</p>
            </div>

            {children}
          </section>
        </div>
      </main>
    </div>
  );
}

