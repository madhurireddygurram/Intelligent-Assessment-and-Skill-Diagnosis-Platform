import { AlertCircle, RefreshCw } from 'lucide-react';

export function ErrorBanner({ message, onRetry, className = '' }) {
  if (!message) return null;

  return (
    <div className={`alert alert-error ${className}`} role="alert">
      <AlertCircle size={18} style={{ flexShrink: 0, marginTop: '2px' }} />
      <div style={{ flex: 1 }}>
        <div style={{ fontWeight: 600, marginBottom: onRetry ? '6px' : 0 }}>{message}</div>
        {onRetry ? (
          <button type="button" className="btn btn-sm btn-secondary" onClick={onRetry}>
            <RefreshCw size={14} />
            Retry
          </button>
        ) : null}
      </div>
    </div>
  );
}

export function LoadingSpinner({ label = 'Loading...', fullHeight = false }) {
  return (
    <div
      style={{
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        gap: '12px',
        padding: fullHeight ? '64px 24px' : '32px 16px',
        color: 'var(--color-ink-500)',
        fontSize: '14px',
        fontWeight: 500,
      }}
    >
      <div className="spinner spinner-lg" />
      <span>{label}</span>
    </div>
  );
}

export function EmptyState({ icon: Icon, title, description, action }) {
  return (
    <div
      className="card"
      style={{
        padding: '48px 24px',
        textAlign: 'center',
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        gap: '10px',
      }}
    >
      {Icon ? (
        <div
          style={{
            width: '52px',
            height: '52px',
            borderRadius: '14px',
            background: 'var(--color-primary-50)',
            color: 'var(--color-primary-600)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            marginBottom: '4px',
          }}
        >
          <Icon size={24} />
        </div>
      ) : null}
      <h3 style={{ fontSize: '17px', fontWeight: 700 }}>{title}</h3>
      {description ? (
        <p style={{ fontSize: '14px', color: 'var(--color-ink-500)', maxWidth: '420px' }}>
          {description}
        </p>
      ) : null}
      {action ? <div style={{ marginTop: '8px' }}>{action}</div> : null}
    </div>
  );
}

