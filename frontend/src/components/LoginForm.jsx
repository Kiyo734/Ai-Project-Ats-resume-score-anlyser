import React, { useState } from 'react';
import './LoginForm.css';

export default function LoginForm({ onSubmit, onNavigateToSignup, isLoading, apiError }) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [errors, setErrors] = useState({});

  const validate = () => {
    const tempErrors = {};
    if (!email) {
      tempErrors.email = 'Email is required.';
    } else if (!/\S+@\S+\.\S+/.test(email)) {
      tempErrors.email = 'Please provide a valid email address.';
    }
    if (!password) {
      tempErrors.password = 'Password is required.';
    } else if (password.length < 6) {
      tempErrors.password = 'Password must be at least 6 characters.';
    }
    setErrors(tempErrors);
    return Object.keys(tempErrors).length === 0;
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    if (validate()) {
      onSubmit({ email, password });
    }
  };

  return (
    <div className="auth-card glass-panel">
      <h2 className="auth-title">Welcome Back</h2>
      <p className="auth-subtitle">Sign in to your account to review recruiter dashboards.</p>

      {apiError && <div className="auth-api-error">{apiError}</div>}

      <form onSubmit={handleSubmit} className="auth-form">
        <div className="form-group">
          <label htmlFor="login-email" className="form-label">Email Address</label>
          <input
            id="login-email"
            type="email"
            className={`form-input ${errors.email ? 'input-error' : ''}`}
            placeholder="name@company.com"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            disabled={isLoading}
          />
          {errors.email && <span className="error-text">{errors.email}</span>}
        </div>

        <div className="form-group">
          <label htmlFor="login-password" className="form-label">Password</label>
          <input
            id="login-password"
            type="password"
            className={`form-input ${errors.password ? 'input-error' : ''}`}
            placeholder="••••••••"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            disabled={isLoading}
          />
          {errors.password && <span className="error-text">{errors.password}</span>}
        </div>

        <button 
          type="submit" 
          className="btn-submit-auth"
          disabled={isLoading}
        >
          {isLoading ? (
            <span className="auth-spinner-container">
              <span className="auth-spinner"></span> Signing In...
            </span>
          ) : (
            'Sign In'
          )}
        </button>
      </form>

      <p className="auth-footer-text">
        Don't have an account?{' '}
        <span className="auth-link" onClick={onNavigateToSignup}>
          Create account
        </span>
      </p>
    </div>
  );
}
