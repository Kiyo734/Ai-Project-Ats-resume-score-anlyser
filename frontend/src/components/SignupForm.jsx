import React, { useState } from 'react';
import './SignupForm.css';

export default function SignupForm({ onSubmit, onNavigateToLogin, isLoading, apiError }) {
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [errors, setErrors] = useState({});

  const validate = () => {
    const tempErrors = {};
    if (!name.trim()) {
      tempErrors.name = 'Name is required.';
    }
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
    if (password !== confirmPassword) {
      tempErrors.confirmPassword = 'Passwords do not match.';
    }
    setErrors(tempErrors);
    return Object.keys(tempErrors).length === 0;
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    if (validate()) {
      onSubmit({ name, email, password });
    }
  };

  return (
    <div className="auth-card glass-panel">
      <h2 className="auth-title">Create Recruiter Account</h2>
      <p className="auth-subtitle">Get started by setting up your profile analyzer workspace.</p>

      {apiError && <div className="auth-api-error">{apiError}</div>}

      <form onSubmit={handleSubmit} className="auth-form">
        <div className="form-group">
          <label htmlFor="signup-name" className="form-label">Full Name</label>
          <input
            id="signup-name"
            type="text"
            className={`form-input ${errors.name ? 'input-error' : ''}`}
            placeholder="Jane Doe"
            value={name}
            onChange={(e) => setName(e.target.value)}
            disabled={isLoading}
          />
          {errors.name && <span className="error-text">{errors.name}</span>}
        </div>

        <div className="form-group">
          <label htmlFor="signup-email" className="form-label">Email Address</label>
          <input
            id="signup-email"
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
          <label htmlFor="signup-password" className="form-label">Password</label>
          <input
            id="signup-password"
            type="password"
            className={`form-input ${errors.password ? 'input-error' : ''}`}
            placeholder="Min. 6 characters"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            disabled={isLoading}
          />
          {errors.password && <span className="error-text">{errors.password}</span>}
        </div>

        <div className="form-group">
          <label htmlFor="signup-confirm-password" className="form-label">Confirm Password</label>
          <input
            id="signup-confirm-password"
            type="password"
            className={`form-input ${errors.confirmPassword ? 'input-error' : ''}`}
            placeholder="••••••••"
            value={confirmPassword}
            onChange={(e) => setConfirmPassword(e.target.value)}
            disabled={isLoading}
          />
          {errors.confirmPassword && <span className="error-text">{errors.confirmPassword}</span>}
        </div>

        <button 
          type="submit" 
          className="btn-submit-auth"
          disabled={isLoading}
        >
          {isLoading ? (
            <span className="auth-spinner-container">
              <span className="auth-spinner"></span> Creating Account...
            </span>
          ) : (
            'Create Account'
          )}
        </button>
      </form>

      <p className="auth-footer-text">
        Already have an account?{' '}
        <span className="auth-link" onClick={onNavigateToLogin}>
          Sign In
        </span>
      </p>
    </div>
  );
}
