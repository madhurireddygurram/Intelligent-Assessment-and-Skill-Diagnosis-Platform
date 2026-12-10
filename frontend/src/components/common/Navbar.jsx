import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Menu, X, ShieldCheck, ArrowRight } from 'lucide-react';
import { BrandLogo } from './BrandLogo';
import { useAuth } from '../../context/AuthContext';
import './Navbar.css';

export function Navbar() {
  const [mobileOpen, setMobileOpen] = useState(false);
  const { isAuthenticated, isStudent, isAdmin, user } = useAuth();

  const dashboardPath = isAdmin ? '/admin/dashboard' : '/student/dashboard';

  return (
    <header className="site-nav">
      <div className="container site-nav-inner">
        <Link to="/" onClick={() => setMobileOpen(false)}>
          <BrandLogo subtitle="Online Assessment Platform" />
        </Link>

        <nav className="site-nav-links" aria-label="Primary navigation">
          <a href="/#home" className="site-nav-link">
            Home
          </a>
          <a href="/#about" className="site-nav-link">
            About
          </a>
          <a href="/#features" className="site-nav-link">
            Features
          </a>
          <Link to="/admin/login" className="site-nav-link">
            Admin Portal
          </Link>
        </nav>

        <div className="site-nav-actions">
          {isAuthenticated ? (
            <Link to={dashboardPath} className="btn btn-primary">
              <span>{isStudent || isAdmin ? `${user?.name?.split(' ')[0]}'s Dashboard` : 'Dashboard'}</span>
              <ArrowRight size={16} />
            </Link>
          ) : (
            <>
              <Link to="/admin/login" className="btn btn-ghost">
                <ShieldCheck size={16} />
                Admin Login
              </Link>
              <Link to="/student/login" className="btn btn-secondary">
                Student Login
              </Link>
              <Link to="/student/register" className="btn btn-primary">
                Register
              </Link>
            </>
          )}
        </div>

        <button
          type="button"
          className="btn btn-ghost site-nav-mobile-btn"
          onClick={() => setMobileOpen((prev) => !prev)}
          aria-label={mobileOpen ? 'Close navigation menu' : 'Open navigation menu'}
        >
          {mobileOpen ? <X size={22} /> : <Menu size={22} />}
        </button>
      </div>

      {mobileOpen ? (
        <div className="site-nav-mobile-drawer">
          <a href="/#home" onClick={() => setMobileOpen(false)}>
            Home
          </a>
          <a href="/#about" onClick={() => setMobileOpen(false)}>
            About
          </a>
          <a href="/#features" onClick={() => setMobileOpen(false)}>
            Features
          </a>
          <div className="site-nav-mobile-actions">
            {isAuthenticated ? (
              <Link to={dashboardPath} className="btn btn-primary" onClick={() => setMobileOpen(false)}>
                Go to Dashboard
              </Link>
            ) : (
              <>
                <Link to="/student/login" className="btn btn-secondary" onClick={() => setMobileOpen(false)}>
                  Student Login
                </Link>
                <Link to="/student/register" className="btn btn-primary" onClick={() => setMobileOpen(false)}>
                  Student Registration
                </Link>
                <Link to="/admin/login" className="btn btn-ghost" onClick={() => setMobileOpen(false)}>
                  Admin Login
                </Link>
              </>
            )}
          </div>
        </div>
      ) : null}
    </header>
  );
}

