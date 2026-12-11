export function StatusBadge({ status }) {
  const normalized = String(status || '').toUpperCase();

  let badgeClass = 'badge-neutral';
  let label = status || 'Unknown';

  if (normalized === 'PASS' || normalized === 'SUBMITTED') {
    badgeClass = 'badge-success';
  } else if (normalized === 'IN_PROGRESS' || normalized === 'PENDING') {
    badgeClass = 'badge-warning';
  } else if (normalized === 'FAIL' || normalized === 'EXPIRED' || normalized === 'ABANDONED') {
    badgeClass = 'badge-danger';
  }

  if (normalized === 'IN_PROGRESS') label = 'In Progress';
  if (normalized === 'SUBMITTED') label = 'Submitted';
  if (normalized === 'ABANDONED') label = 'Abandoned';

  return <span className={`badge ${badgeClass}`}>{label}</span>;
}

export function StatCard({ label, value, icon: Icon, tone = 'primary', hint }) {
  const toneStyles = {
    primary: { bg: 'var(--color-primary-50)', color: 'var(--color-primary-600)' },
    emerald: { bg: 'var(--color-emerald-50)', color: 'var(--color-emerald-600)' },
    amber: { bg: 'var(--color-amber-50)', color: 'var(--color-amber-600)' },
    teal: { bg: 'var(--color-teal-50)', color: 'var(--color-teal-600)' },
    rose: { bg: 'var(--color-rose-50)', color: 'var(--color-rose-600)' },
  }[tone] || { bg: 'var(--color-primary-50)', color: 'var(--color-primary-600)' };

  return (
    <div className="card card-padded" style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: '12px' }}>
        <span style={{ fontSize: '13px', fontWeight: 600, color: 'var(--color-ink-500)' }}>
          {label}
        </span>
        {Icon ? (
          <div
            style={{
              width: '38px',
              height: '38px',
              borderRadius: '10px',
              background: toneStyles.bg,
              color: toneStyles.color,
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              flexShrink: 0,
            }}
          >
            <Icon size={19} />
          </div>
        ) : null}
      </div>
      <div
        style={{
          fontFamily: 'var(--font-display)',
          fontSize: '28px',
          fontWeight: 800,
          color: 'var(--color-ink-900)',
          lineHeight: 1.1,
        }}
      >
        {value}
      </div>
      {hint ? (
        <span style={{ fontSize: '12.5px', color: 'var(--color-ink-500)' }}>{hint}</span>
      ) : null}
    </div>
  );
}

