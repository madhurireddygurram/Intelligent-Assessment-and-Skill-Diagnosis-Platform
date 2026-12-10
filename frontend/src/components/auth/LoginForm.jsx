import { useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import {
  AlertCircle,
  ArrowRight,
  Check,
  CheckCircle2,
  Copy,
  Eye,
  EyeOff,
  Lock,
  Mail,
  Sparkles,
} from 'lucide-react';
import { extractApiError } from '../../services/apiClient';

const EMAIL_PATTERN = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$/;

export function LoginForm({
  role = 'student',
  onSubmitCredentials,
  registerPath,
  registerLabel,
  otherPortalPath,
  otherPortalLabel,
  demoCredentials,
}) {
  const location = useLocation();
  const initialEmail = location.state?.registeredEmail || '';
  const initialSuccess = location.state?.successMessage || '';

  const [email, setEmail] = useState(initialEmail);
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [fieldErrors, setFieldErrors] = useState({});
  const [apiError, setApiError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const [copiedField, setCopiedField] = useState('');
  const [demoNotice, setDemoNotice] = useState('');

  const validate = () => {
    const errors = {};
    const trimmedEmail = email.trim();

    if (!trimmedEmail) {
      errors.email = 'Please enter your email address.';
    } else if (!EMAIL_PATTERN.test(trimmedEmail)) {
      errors.email = 'Please enter a valid email address.';
    }

    if (!password) {
      errors.password = 'Please enter your password.';
    }

    setFieldErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setApiError('');
    setDemoNotice('');

    if (!validate()) return;

    setSubmitting(true);
    try {
      await onSubmitCredentials({
        email: email.trim(),
        password,
      });
    } catch (err) {
      setApiError(
        extractApiError(err, 'Unable to sign in. Please check your credentials and try again.')
      );
    } finally {
      setSubmitting(false);
    }
  };

  const handleCopy = async (field, value) => {
    try {
      await navigator.clipboard.writeText(value);
      setCopiedField(field);
      setTimeout(() => setCopiedField(''), 1800);
    } catch {
      setCopiedField('');
    }
  };

  const handleUseDemoAccount = () => {
    if (!demoCredentials) return;
    setEmail(demoCredentials.email);
    setPassword(demoCredentials.password);
    setFieldErrors({});
    setApiError('');
    setDemoNotice('Demo credentials filled. Click Sign In to continue.');
  };

  const isAdmin = role === 'admin';

  return (
    <>
      <form className="auth-form" onSubmit={handleSubmit} noValidate>
        {initialSuccess ? (
          <div className="alert alert-success" role="status">
            <CheckCircle2 size={18} style={{ flexShrink: 0, marginTop: '2px' }} />
            <span>{initialSuccess}</span>
          </div>
        ) : null}

        {demoNotice ? (
          <div className="alert alert-info" role="status">
            <Sparkles size={17} style={{ flexShrink: 0, marginTop: '2px' }} />
            <span>{demoNotice}</span>
          </div>
        ) : null}

        {apiError ? (
          <div className="alert alert-error" role="alert">
            <AlertCircle size={18} style={{ flexShrink: 0, marginTop: '2px' }} />
            <span>{apiError}</span>
          </div>
        ) : null}

        <div className="form-group">
          <label htmlFor={`${role}-login-email`} className="form-label">
            Email Address
          </label>
          <div className="input-icon-wrap">
            <Mail size={17} className="input-leading-icon" />
            <input
              id={`${role}-login-email`}
              type="email"
              autoComplete="email"
              className={`form-control has-leading-icon ${fieldErrors.email ? 'is-invalid' : ''}`}
              placeholder={isAdmin ? 'admin@example.com' : 'student@example.com'}
              value={email}
              onChange={(e) => {
                setEmail(e.target.value);
                if (fieldErrors.email) setFieldErrors((prev) => ({ ...prev, email: '' }));
              }}
              disabled={submitting}
            />
          </div>
          {fieldErrors.email ? <span className="form-error">{fieldErrors.email}</span> : null}
        </div>

        <div className="form-group">
          <label htmlFor={`${role}-login-password`} className="form-label">
            Password
          </label>
          <div className="input-icon-wrap">
            <Lock size={17} className="input-leading-icon" />
            <input
              id={`${role}-login-password`}
              type={showPassword ? 'text' : 'password'}
              autoComplete="current-password"
              className={`form-control has-leading-icon has-trailing-btn ${
                fieldErrors.password ? 'is-invalid' : ''
              }`}
              placeholder="Enter your password"
              value={password}
              onChange={(e) => {
                setPassword(e.target.value);
                if (fieldErrors.password) setFieldErrors((prev) => ({ ...prev, password: '' }));
              }}
              disabled={submitting}
            />
            <button
              type="button"
              className="input-trailing-btn"
              onClick={() => setShowPassword((prev) => !prev)}
              aria-label={showPassword ? 'Hide password' : 'Show password'}
            >
              {showPassword ? <EyeOff size={17} /> : <Eye size={17} />}
            </button>
          </div>
          {fieldErrors.password ? <span className="form-error">{fieldErrors.password}</span> : null}
        </div>

        <button
          type="submit"
          className={`btn btn-lg ${isAdmin ? 'btn-teal' : 'btn-primary'}`}
          disabled={submitting}
          style={{ width: '100%', marginTop: '6px' }}
        >
          {submitting ? (
            <>
              <span className="spinner" style={{ width: 18, height: 18, borderTopColor: '#ffffff' }} />
              <span>Signing in...</span>
            </>
          ) : (
            <>
              <span>Sign In</span>
              <ArrowRight size={17} />
            </>
          )}
        </button>
      </form>

      {demoCredentials ? (
        <section className="demo-box" aria-label="Demo Credentials">
          <div className="demo-box-header">
            <span style={{ fontSize: '13px', fontWeight: 700, color: 'var(--color-ink-900)' }}>
              Demo Credentials
            </span>
            <span className="badge badge-neutral">Sandbox / Development Only</span>
          </div>

          <div className="demo-creds-grid">
            <div className="demo-cred-field">
              <span className="demo-cred-label">Email</span>
              <span className="demo-cred-value" title={demoCredentials.email}>
                {demoCredentials.email}
              </span>
            </div>
            <div className="demo-cred-field">
              <span className="demo-cred-label">Password</span>
              <span className="demo-cred-value">{demoCredentials.password}</span>
            </div>
          </div>

          <div className="demo-actions-row">
            <button
              type="button"
              className="btn btn-sm btn-secondary"
              onClick={() => handleCopy('email', demoCredentials.email)}
              disabled={submitting}
            >
              {copiedField === 'email' ? <Check size={14} /> : <Copy size={14} />}
              {copiedField === 'email' ? 'Copied Email' : 'Copy Email'}
            </button>
            <button
              type="button"
              className="btn btn-sm btn-secondary"
              onClick={() => handleCopy('password', demoCredentials.password)}
              disabled={submitting}
            >
              {copiedField === 'password' ? <Check size={14} /> : <Copy size={14} />}
              {copiedField === 'password' ? 'Copied Password' : 'Copy Password'}
            </button>
            <button
              type="button"
              className={`btn btn-sm ${isAdmin ? 'btn-teal' : 'btn-primary'}`}
              onClick={handleUseDemoAccount}
              disabled={submitting}
              style={{ marginLeft: 'auto' }}
            >
              <Sparkles size={14} />
              Use Demo Account
            </button>
          </div>
        </section>
      ) : null}

      <div className="auth-footer-links">
        <div>
          Don&apos;t have an account?{' '}
          <Link to={registerPath} className="auth-link">
            {registerLabel}
          </Link>
        </div>
        <div>
          <Link to={otherPortalPath} className="auth-link">
            {otherPortalLabel}
          </Link>
        </div>
      </div>
    </>
  );
}
