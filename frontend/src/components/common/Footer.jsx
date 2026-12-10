import { Link } from 'react-router-dom';
import { GraduationCap } from 'lucide-react';
import './Footer.css';

export function Footer() {
  const year = new Date().getFullYear();

  return (
    <footer className="site-footer">
      <div className="container">
        <div className="site-footer-grid">
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '14px' }}>
              <div
                style={{
                  width: 36,
                  height: 36,
                  borderRadius: '9px',
                  background: '#4f46e5',
                  color: '#ffffff',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                }}
              >
                <GraduationCap size={20} />
              </div>
              <span
                style={{
                  fontFamily: 'var(--font-display)',
                  fontWeight: 800,
                  fontSize: '19px',
                  color: '#ffffff',
                }}
              >
                ExamVault
              </span>
            </div>
            <p style={{ fontSize: '14px', color: '#94a3b8', maxWidth: '320px', lineHeight: 1.65 }}>
              A modern online examination and assessment platform powered by Java Spring Boot,
              MySQL, and React for reliable timed MCQ evaluations and real-time reporting.
            </p>
          </div>

          <div>
            <h4 className="site-footer-heading">Platform</h4>
            <ul className="site-footer-list">
              <li>
                <a href="/#home">Home</a>
              </li>
              <li>
                <a href="/#about">About System</a>
              </li>
              <li>
                <a href="/#features">Key Features</a>
              </li>
            </ul>
          </div>

          <div>
            <h4 className="site-footer-heading">Portals</h4>
            <ul className="site-footer-list">
              <li>
                <Link to="/student/login">Student Login</Link>
              </li>
              <li>
                <Link to="/student/register">Student Registration</Link>
              </li>
              <li>
                <Link to="/admin/login">Admin Login</Link>
              </li>
              <li>
                <Link to="/admin/register">Admin Registration</Link>
              </li>
            </ul>
          </div>

          <div>
            <h4 className="site-footer-heading">Architecture</h4>
            <ul className="site-footer-list">
              <li>RESTful Assessment Services</li>
              <li>MySQL Relational Storage</li>
              <li>Server-Enforced Exam Timers</li>
              <li>Automated MCQ Evaluation</li>
            </ul>
          </div>
        </div>

        <div className="site-footer-bottom">
          <span>© {year} ExamVault — Online Examination & Assessment System.</span>
          <span>Online Examination &amp; Assessment Platform</span>
        </div>
      </div>
    </footer>
  );
}

