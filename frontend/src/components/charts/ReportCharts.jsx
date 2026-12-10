import '../../pages/admin/AdminPortal.css';

/**
 * Horizontal comparison chart showing Average Score and Highest Score
 * against Total Marks per exam from GET /api/admin/reports/performance.
 */
export function ExamPerformanceBarChart({ items = [] }) {
  if (!items.length) {
    return (
      <p style={{ fontSize: '14px', color: 'var(--color-ink-500)', padding: '24px 0', textAlign: 'center' }}>
        No exam performance data available yet.
      </p>
    );
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '18px' }}>
      <div style={{ display: 'flex', flexWrap: 'wrap', gap: '16px', fontSize: '12.5px', color: 'var(--color-ink-600)' }}>
        <span style={{ display: 'inline-flex', alignItems: 'center', gap: '7px' }}>
          <span style={{ width: 10, height: 10, borderRadius: 3, background: 'var(--color-primary-600)' }} />
          Average Score
        </span>
        <span style={{ display: 'inline-flex', alignItems: 'center', gap: '7px' }}>
          <span style={{ width: 10, height: 10, borderRadius: 3, background: '#c7d2fe' }} />
          Highest Score
        </span>
        <span style={{ color: 'var(--color-ink-400)' }}>Scale: 0 to Exam Total Marks</span>
      </div>

      <div className="bar-chart-list">
        {items.map((item) => {
          const max = item.totalMarks > 0 ? item.totalMarks : 1;
          const avgPct = Math.min(100, Math.max(0, (item.averageScore / max) * 100));
          const highPct = Math.min(100, Math.max(0, (item.highestScore / max) * 100));

          return (
            <div key={item.examId} className="bar-chart-row">
              <div style={{ display: 'flex', justifyContent: 'space-between', gap: '10px', fontSize: '13.5px' }}>
                <span style={{ fontWeight: 600, color: 'var(--color-ink-900)' }}>
                  {item.examName}
                </span>
                <span style={{ fontFamily: 'var(--font-mono)', fontSize: '12.5px', color: 'var(--color-ink-600)' }}>
                  Avg {Number(item.averageScore).toFixed(1)} • High {item.highestScore} / {item.totalMarks}
                </span>
              </div>
              <div className="bar-chart-track" title={`Average: ${Number(item.averageScore).toFixed(2)}, Highest: ${item.highestScore}/${item.totalMarks}`}>
                <div className="bar-chart-fill-high" style={{ width: `${highPct}%` }} />
                <div className="bar-chart-fill-avg" style={{ width: `${avgPct}%` }} />
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}

/**
 * SVG Donut chart visualizing Passed vs Failed submitted attempts.
 */
export function PassFailDonutChart({ passed = 0, failed = 0 }) {
  const total = passed + failed;
  const passRate = total > 0 ? Math.round((passed / total) * 100) : 0;

  const radius = 56;
  const circumference = 2 * Math.PI * radius;
  const passStroke = total > 0 ? (passed / total) * circumference : 0;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '18px' }}>
      <div style={{ position: 'relative', width: 156, height: 156 }}>
        <svg width="156" height="156" viewBox="0 0 156 156">
          <circle
            cx="78"
            cy="78"
            r={radius}
            fill="none"
            stroke={total > 0 ? '#ffe4e6' : '#f1f5f9'}
            strokeWidth="18"
          />
          {total > 0 ? (
            <circle
              cx="78"
              cy="78"
              r={radius}
              fill="none"
              stroke="#059669"
              strokeWidth="18"
              strokeDasharray={`${passStroke} ${circumference}`}
              strokeLinecap={passed > 0 && failed > 0 ? 'butt' : 'round'}
              transform="rotate(-90 78 78)"
            />
          ) : null}
        </svg>
        <div
          style={{
            position: 'absolute',
            inset: 0,
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
          }}
        >
          <span style={{ fontFamily: 'var(--font-display)', fontSize: '26px', fontWeight: 800 }}>
            {total > 0 ? `${passRate}%` : '—'}
          </span>
          <span style={{ fontSize: '12px', color: 'var(--color-ink-500)', fontWeight: 600 }}>
            Pass Rate
          </span>
        </div>
      </div>

      <div style={{ width: '100%', display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '10px' }}>
        <div
          style={{
            padding: '10px 12px',
            borderRadius: 'var(--radius-md)',
            background: 'var(--color-emerald-50)',
            border: '1px solid var(--color-emerald-100)',
            textAlign: 'center',
          }}
        >
          <div style={{ fontSize: '12px', color: 'var(--color-emerald-700)', fontWeight: 600 }}>
            Passed
          </div>
          <div style={{ fontFamily: 'var(--font-display)', fontSize: '20px', fontWeight: 800, color: 'var(--color-emerald-700)' }}>
            {passed}
          </div>
        </div>
        <div
          style={{
            padding: '10px 12px',
            borderRadius: 'var(--radius-md)',
            background: 'var(--color-rose-50)',
            border: '1px solid var(--color-rose-100)',
            textAlign: 'center',
          }}
        >
          <div style={{ fontSize: '12px', color: 'var(--color-rose-700)', fontWeight: 600 }}>
            Failed
          </div>
          <div style={{ fontFamily: 'var(--font-display)', fontSize: '20px', fontWeight: 800, color: 'var(--color-rose-700)' }}>
            {failed}
          </div>
        </div>
      </div>
    </div>
  );
}

