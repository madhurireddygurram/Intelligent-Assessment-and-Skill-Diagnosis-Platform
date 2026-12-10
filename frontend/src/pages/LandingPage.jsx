import { Link } from 'react-router-dom';
import {
  ArrowRight,
  BarChart3,
  BookOpenCheck,
  CheckCircle2,
  Clock,
  FileCheck2,
  History,
  Lock,
  ShieldCheck,
  Sparkles,
  Users,
} from 'lucide-react';
import { Navbar } from '../components/common/Navbar';
import { Footer } from '../components/common/Footer';
import './LandingPage.css';

const FEATURES = [
  {
    icon: Clock,
    title: 'Server-Synchronized Exam Timers',
    description:
      'Live countdown tracking synced with backend deadline calculation and automatic submission on time expiry.',
  },
  {
    icon: FileCheck2,
    title: 'Interactive MCQ Workspace',
    description:
      'Clean A/B/C/D answer selection, quick question palette navigation, and immediate server-side answer persistence.',
  },
  {
    icon: Lock,
    title: 'Protected Answer Keys',
    description:
      'Questions delivered to students strictly exclude correct answer keys during active assessments.',
  },
  {
    icon: BarChart3,
    title: 'Automated Evaluation & Analytics',
    description:
      'Instant backend score computation upon submission alongside exam-wise averages, highs, and pass/fail summaries.',
  },
  {
    icon: History,
    title: 'Student Attempt History',
    description:
      'Track attempted assessments, submission statuses, timestamps, and exam outcomes in one place.',
  },
  {
    icon: Users,
    title: 'Dedicated Admin Control Center',
    description:
      'Create examinations, manage MCQ question banks, inspect registered students, and monitor live attempts.',
  },
];

export function LandingPage() {
  return (
    <div className="landing-page">
      <Navbar />

      <main>
        {/* Hero Section */}
        <section id="home" className="hero-section">
          <div className="container hero-grid">
            <div className="animate-fade-up">
              <div className="hero-eyebrow">
                <Sparkles size={15} />
                <span>Online Examination & Assessment Platform</span>
              </div>
              <h1 className="hero-title">
                Reliable Digital Assessments,{' '}
                <span className="hero-title-accent">Engineered for Precision.</span>
              </h1>
              <p className="hero-subtitle">
                Conduct timed MCQ examinations, evaluate responses automatically on the server, and
                deliver actionable performance reports across dedicated Student and Administrator
                portals.
              </p>

              <div className="hero-cta-row">
                <Link to="/student/login" className="btn btn-primary btn-lg">
                  Student Login
                  <ArrowRight size={17} />
                </Link>
                <Link to="/student/register" className="btn btn-secondary btn-lg">
                  Student Registration
                </Link>
                <Link to="/admin/login" className="btn btn-teal btn-lg">
                  <ShieldCheck size={17} />
                  Admin Login
                </Link>
              </div>

              <div className="hero-trust-row">
                <span className="hero-trust-item">
                  <CheckCircle2 size={16} color="#059669" />
                  Spring Boot REST Backend
                </span>
                <span className="hero-trust-item">
                  <CheckCircle2 size={16} color="#059669" />
                  MySQL Persistence
                </span>
                <span className="hero-trust-item">
                  <CheckCircle2 size={16} color="#059669" />
                  Auto-Evaluated MCQ Scoring
                </span>
              </div>
            </div>

            {/* Platform Preview Card */}
            <div className="hero-preview-card animate-fade-up" aria-hidden="true">
              <div className="hero-preview-header">
                <div>
                  <div style={{ fontSize: '12px', fontWeight: 600, color: 'var(--color-ink-500)' }}>
                    LIVE ASSESSMENT PREVIEW
                  </div>
                  <div style={{ fontSize: '16px', fontWeight: 700, color: 'var(--color-ink-900)' }}>
                    Core Java &amp; Spring Fundamentals
                  </div>
                </div>
                <span className="hero-preview-timer">24:18 LEFT</span>
              </div>

              <div>
                <div style={{ fontSize: '12px', fontWeight: 600, color: 'var(--color-primary-600)', marginBottom: '6px' }}>
                  Question 04 of 20 • 2 Marks
                </div>
                <p style={{ fontSize: '14.5px', fontWeight: 600, color: 'var(--color-ink-900)' }}>
                  Which HTTP status code indicates a resource was successfully created by a REST endpoint?
                </p>
              </div>

              <div style={{ display: 'flex', flexDirection: 'column', gap: '9px' }}>
                <div className="hero-preview-option">
                  <span className="hero-preview-key">A</span>
                  <span>200 OK</span>
                </div>
                <div className="hero-preview-option is-selected">
                  <span className="hero-preview-key">B</span>
                  <span>201 Created</span>
                </div>
                <div className="hero-preview-option">
                  <span className="hero-preview-key">C</span>
                  <span>204 No Content</span>
                </div>
                <div className="hero-preview-option">
                  <span className="hero-preview-key">D</span>
                  <span>400 Bad Request</span>
                </div>
              </div>

              <div
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  paddingTop: '10px',
                  borderTop: '1px solid var(--color-border)',
                  fontSize: '12.5px',
                  color: 'var(--color-ink-500)',
                }}
              >
                <span>Answer synced to server</span>
                <span className="badge badge-success">Backend Evaluated</span>
              </div>
            </div>
          </div>
        </section>

        {/* About Section */}
        <section id="about" className="landing-section">
          <div className="container">
            <div className="section-header">
              <div className="section-kicker">About the Platform</div>
              <h2 className="section-title">Two Purpose-Built Portals, One Unified System</h2>
              <p className="section-lead">
                ExamVault connects directly to your existing Java Spring Boot &amp; MySQL backend to
                separate candidate testing from administrative authoring and analytics.
              </p>
            </div>

            <div className="about-grid">
              <div className="card about-role-card card-hover">
                <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
                  <div className="feature-icon">
                    <BookOpenCheck size={22} />
                  </div>
                  <div>
                    <h3 style={{ fontSize: '20px', fontWeight: 700 }}>Student Portal</h3>
                    <p style={{ fontSize: '13.5px', color: 'var(--color-ink-500)' }}>
                      Focused environment for exam preparation &amp; attempt execution
                    </p>
                  </div>
                </div>
                <ul className="about-checklist">
                  <li>
                    <CheckCircle2 size={17} color="#4f46e5" style={{ flexShrink: 0, marginTop: '3px' }} />
                    <span>Register and sign in to view all available examinations and durations.</span>
                  </li>
                  <li>
                    <CheckCircle2 size={17} color="#4f46e5" style={{ flexShrink: 0, marginTop: '3px' }} />
                    <span>Review instructions before starting a timed assessment attempt.</span>
                  </li>
                  <li>
                    <CheckCircle2 size={17} color="#4f46e5" style={{ flexShrink: 0, marginTop: '3px' }} />
                    <span>Navigate questions seamlessly with real-time answer saving &amp; auto-expiry.</span>
                  </li>
                  <li>
                    <CheckCircle2 size={17} color="#4f46e5" style={{ flexShrink: 0, marginTop: '3px' }} />
                    <span>View instant submission score, percentage, pass/fail result, and attempt history.</span>
                  </li>
                </ul>
                <div style={{ display: 'flex', gap: '10px', marginTop: 'auto', paddingTop: '8px' }}>
                  <Link to="/student/login" className="btn btn-primary">
                    Student Login
                  </Link>
                  <Link to="/student/register" className="btn btn-secondary">
                    Create Account
                  </Link>
                </div>
              </div>

              <div className="card about-role-card card-hover">
                <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
                  <div
                    className="feature-icon"
                    style={{ background: 'var(--color-teal-50)', color: 'var(--color-teal-600)' }}
                  >
                    <ShieldCheck size={22} />
                  </div>
                  <div>
                    <h3 style={{ fontSize: '20px', fontWeight: 700 }}>Administrator Portal</h3>
                    <p style={{ fontSize: '13.5px', color: 'var(--color-ink-500)' }}>
                      Centralized assessment authoring, student directory &amp; reporting
                    </p>
                  </div>
                </div>
                <ul className="about-checklist">
                  <li>
                    <CheckCircle2 size={17} color="#0d9488" style={{ flexShrink: 0, marginTop: '3px' }} />
                    <span>Monitor total students, exams, submitted attempts, and active attempts at a glance.</span>
                  </li>
                  <li>
                    <CheckCircle2 size={17} color="#0d9488" style={{ flexShrink: 0, marginTop: '3px' }} />
                    <span>Create examinations with custom durations and total marks.</span>
                  </li>
                  <li>
                    <CheckCircle2 size={17} color="#0d9488" style={{ flexShrink: 0, marginTop: '3px' }} />
                    <span>Build MCQ question banks with four options, marks, and designated answer keys.</span>
                  </li>
                  <li>
                    <CheckCircle2 size={17} color="#0d9488" style={{ flexShrink: 0, marginTop: '3px' }} />
                    <span>Inspect detailed student result tables and visual exam-wise performance charts.</span>
                  </li>
                </ul>
                <div style={{ display: 'flex', gap: '10px', marginTop: 'auto', paddingTop: '8px' }}>
                  <Link to="/admin/login" className="btn btn-teal">
                    Admin Login
                  </Link>
                  <Link to="/admin/register" className="btn btn-secondary">
                    Admin Registration
                  </Link>
                </div>
              </div>
            </div>
          </div>
        </section>

        {/* Features Section */}
        <section id="features" className="landing-section landing-section-white">
          <div className="container">
            <div className="section-header section-header-center">
              <div className="section-kicker">Capabilities</div>
              <h2 className="section-title">Everything Required for Modern Online Testing</h2>
              <p className="section-lead">
                Built around the verified Spring Boot REST workflows to guarantee accurate timing,
                evaluation integrity, and clear reporting.
              </p>
            </div>

            <div className="features-grid">
              {FEATURES.map((feature) => {
                const Icon = feature.icon;
                return (
                  <article key={feature.title} className="card feature-card card-hover">
                    <div className="feature-icon">
                      <Icon size={22} />
                    </div>
                    <h3 style={{ fontSize: '17px', fontWeight: 700 }}>{feature.title}</h3>
                    <p style={{ fontSize: '14px', color: 'var(--color-ink-600)', lineHeight: 1.6 }}>
                      {feature.description}
                    </p>
                  </article>
                );
              })}
            </div>
          </div>
        </section>

        {/* Call to Action */}
        <section className="landing-section">
          <div className="container">
            <div className="portal-cta-banner">
              <div>
                <h2 style={{ fontSize: '26px', fontWeight: 800, color: '#ffffff', marginBottom: '8px' }}>
                  Ready to Begin Your Assessment?
                </h2>
                <p style={{ color: '#e0e7ff', fontSize: '15px', maxWidth: '560px' }}>
                  Sign in as a student to take available exams or log in as an administrator to manage
                  assessments and inspect performance analytics.
                </p>
              </div>
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: '12px' }}>
                <Link
                  to="/student/register"
                  className="btn btn-lg"
                  style={{ background: '#ffffff', color: '#3730a3' }}
                >
                  Register as Student
                </Link>
                <Link
                  to="/student/login"
                  className="btn btn-lg"
                  style={{
                    background: 'rgba(255,255,255,0.14)',
                    color: '#ffffff',
                    borderColor: 'rgba(255,255,255,0.3)',
                  }}
                >
                  Student Sign In
                </Link>
              </div>
            </div>
          </div>
        </section>
      </main>

      <Footer />
    </div>
  );
}

