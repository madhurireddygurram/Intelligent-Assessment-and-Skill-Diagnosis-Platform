import { useState } from 'react';
import { Link } from 'react-router-dom';
import { AlertCircle, ArrowRight, CheckCircle2, Eye, EyeOff, Lock, Mail, User } from 'lucide-react';
import { extractApiError } from '../../services/apiClient';

const EMAIL_PATTERN = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$/;

export function RegisterForm({
  role = 'student',
  onSubmitRegistration,
  loginPath,
  loginLabel,
  otherPortalPath,
  otherPortalLabel,
}) {
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);

  const [fieldErrors, setFieldErrors] = useState({});
  const [apiError, setApiError] = useState('');
  const [createdAccount, setCreatedAccount] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const validate = () => {
    const errors = {};
    const trimmedName = name.trim();
    const trimmedEmail = email.trim();

    if (!trimmedName) {
      errors.name = 'Please enter your full name.';
    }

    if (!trimmedEmail) {
      errors.email = 'Please enter your email address.';
    } else if (!EMAIL_PATTERN.test(trimmedEmail)) {
      errors.email = 'Please enter a valid email address.';
    }

    if (!password) {
      errors.password = 'Please enter a password.';
    } else if (password.length < 6) {
      errors.password = 'Password must be at least 6 characters long.';
    }

    if (!confirmPassword) {
      errors.confirmPassword = 'Please confirm your password.';
    } else if (confirmPassword !== password) {
      errors.confirmPassword = 'Passwords do not match.';
    }

    setFieldErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setApiError('');
    setCreatedAccount(null);

    if (!validate()) return;

    setSubmitting(true);
    try {
      const response = await onSubmitRegistration({
        name: name.trim(),
        email: email.trim(),
        password,
      });

      setCreatedAccount(response);
      setName('');
      setEmail('');
      setPassword('');
      setConfirmPassword('');
      setFieldErrors({});
    } catch (err) {
      setApiError(
        extractApiError(err, 'Registration failed. Email may already exist or details are invalid.')
      );
    } finally {
      setSubmitting(false);
    }
  };

  const isAdmin = role === 'admin';

  return (
    <form className="auth-form" onSubmit={handleSubmit} noValidate>
      {createdAccount ? (
        <div className="alert alert-success" role="status" style={{ flexDirection: 'column', gap: '10px' }}>
          <div style={{ display: 'flex', alignItems: 'flex-start', gap: '10px' }}>
            <CheckCircle2 size={18} style={{ flexShrink: 0, marginTop: '2px' }} />
            <div>
              <strong>Registration successful!</strong> Account created for{' '}
              <strong>{createdAccount.name}</strong> ({createdAccount.email}).
            </div>
          </div>
          <Link
            to={loginPath}
            state={{
              registeredEmail: createdAccount.email,
              successMessage: 'Account created successfully. Please sign in to continue.',
            }}
            className={`btn btn-sm ${isAdmin ? 'btn-teal' : 'btn-primary'}`}
            style={{ alignSelf: 'flex-start' }}
          >
            Continue to {loginLabel}
            <ArrowRight size={15} />
          </Link>
        </div>
      ) : null}

      {apiError ? (
        <div className="alert alert-error" role="alert">
          <AlertCircle size={18} style={{ flexShrink: 0, marginTop: '2px' }} />
          <span>{apiError}</span>
        </div>
      ) : null}

      <div className="form-group">
        <label htmlFor={`${role}-reg-name`} className="form-label">
          Full Name
        </label>
        <div className="input-icon-wrap">
          <User size={17} className="input-leading-icon" />
          <input
            id={`${role}-reg-name`}
            type="text"
            autoComplete="name"
            className={`form-control has-leading-icon ${fieldErrors.name ? 'is-invalid' : ''}`}
            placeholder={isAdmin ? 'Enter administrator name' : 'Enter your full name'}
            value={name}
            onChange={(e) => {
              setName(e.target.value);
              if (fieldErrors.name) setFieldErrors((prev) => ({ ...prev, name: '' }));
            }}
            disabled={submitting}
          />
        </div>
        {fieldErrors.name ? <span className="form-error">{fieldErrors.name}</span> : null}
      </div>

      <div className="form-group">
        <label htmlFor={`${role}-reg-email`} className="form-label">
          Email Address
        </label>
        <div className="input-icon-wrap">
          <Mail size={17} className="input-leading-icon" />
          <input
            id={`${role}-reg-email`}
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
        <label htmlFor={`${role}-reg-password`} className="form-label">
          Password
        </label>
        <div className="input-icon-wrap">
          <Lock size={17} className="input-leading-icon" />
          <input
            id={`${role}-reg-password`}
            type={showPassword ? 'text' : 'password'}
            autoComplete="new-password"
            className={`form-control has-leading-icon has-trailing-btn ${
              fieldErrors.password ? 'is-invalid' : ''
            }`}
            placeholder="Minimum 6 characters"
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

      <div className="form-group">
        <label htmlFor={`${role}-reg-confirm`} className="form-label">
          Confirm Password
        </label>
        <div className="input-icon-wrap">
          <Lock size={17} className="input-leading-icon" />
          <input
            id={`${role}-reg-confirm`}
            type={showPassword ? 'text' : 'password'}
            autoComplete="new-password"
            className={`form-control has-leading-icon ${
              fieldErrors.confirmPassword ? 'is-invalid' : ''
            }`}
            placeholder="Re-enter your password"
            value={confirmPassword}
            onChange={(e) => {
              setConfirmPassword(e.target.value);
              if (fieldErrors.confirmPassword) {
                setFieldErrors((prev) => ({ ...prev, confirmPassword: '' }));
              }
            }}
            disabled={submitting}
          />
        </div>
        {fieldErrors.confirmPassword ? (
          <span className="form-error">{fieldErrors.confirmPassword}</span>
        ) : null}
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
            <span>Creating account...</span>
          </>
        ) : (
          <>
            <span>Create Account</span>
            <ArrowRight size={17} />
          </>
        )}
      </button>

      <div className="auth-footer-links">
        <div>
          Already registered?{' '}
          <Link to={loginPath} className="auth-link">
            Sign in to {loginLabel}
          </Link>
        </div>
        <div>
          <Link to={otherPortalPath} className="auth-link">
            {otherPortalLabel}
          </Link>
        </div>
      </div>
    </form>
  );
}

