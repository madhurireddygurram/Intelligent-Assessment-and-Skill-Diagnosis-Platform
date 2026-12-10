import { GraduationCap } from 'lucide-react';

export function BrandLogo({ size = 'md', subtitle = '' }) {
  const iconBoxSize = size === 'sm' ? 32 : size === 'lg' ? 44 : 38;
  const iconSize = size === 'sm' ? 18 : size === 'lg' ? 24 : 20;
  const titleSize = size === 'sm' ? '16px' : size === 'lg' ? '22px' : '18px';

  return (
    <div style={{ display: 'inline-flex', alignItems: 'center', gap: '10px' }}>
      <div
        style={{
          width: iconBoxSize,
          height: iconBoxSize,
          borderRadius: '10px',
          background: 'linear-gradient(135deg, #4f46e5 0%, #3730a3 100%)',
          color: '#ffffff',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          boxShadow: '0 4px 10px rgba(79, 70, 229, 0.25)',
          flexShrink: 0,
        }}
      >
        <GraduationCap size={iconSize} strokeWidth={2.2} />
      </div>
      <div style={{ display: 'flex', flexDirection: 'column', lineHeight: 1.15 }}>
        <span
          style={{
            fontFamily: 'var(--font-display)',
            fontWeight: 800,
            fontSize: titleSize,
            color: 'var(--color-ink-900)',
            letterSpacing: '-0.025em',
          }}
        >
          Exam<span style={{ color: 'var(--color-primary-600)' }}>Vault</span>
        </span>
        {subtitle ? (
          <span
            style={{
              fontSize: '11px',
              fontWeight: 600,
              color: 'var(--color-ink-500)',
              letterSpacing: '0.02em',
            }}
          >
            {subtitle}
          </span>
        ) : null}
      </div>
    </div>
  );
}

