import { Link } from 'react-router-dom';
import { ArrowLeft, Layers } from 'lucide-react';
import { Navbar } from '../components/common/Navbar';

export function StagePlaceholderPage({ title, stageNote }) {
  return (
    <div style={{ minHeight: '100vh', display: 'flex', flexDirection: 'column', background: 'var(--color-bg)' }}>
      <Navbar />
      <main
        className="container"
        style={{
          flex: 1,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          padding: '48px 16px',
        }}
      >
        <div
          className="card card-padded"
          style={{ maxWidth: '520px', width: '100%', textAlign: 'center', display: 'grid', gap: '14px' }}
        >
          <div
            style={{
              width: 48,
              height: 48,
              borderRadius: 12,
              background: 'var(--color-primary-50)',
              color: 'var(--color-primary-600)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              margin: '0 auto',
            }}
          >
            <Layers size={22} />
          </div>
          <h1 style={{ fontSize: '22px', fontWeight: 800 }}>{title}</h1>
          <p style={{ fontSize: '14.5px', color: 'var(--color-ink-600)' }}>{stageNote}</p>
          <div style={{ paddingTop: '6px' }}>
            <Link to="/" className="btn btn-secondary">
              <ArrowLeft size={16} />
              Back to Landing Page
            </Link>
          </div>
        </div>
      </main>
    </div>
  );
}

