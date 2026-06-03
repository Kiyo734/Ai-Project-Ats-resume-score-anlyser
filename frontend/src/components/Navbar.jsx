import React, { useState } from 'react';
import './Navbar.css';

export default function Navbar({ isAuthenticated, userEmail, onLogout, onNavigate }) {
  const [isOpen, setIsOpen] = useState(false);

  const handleLinkClick = (page) => {
    setIsOpen(false);
    onNavigate(page);
  };

  return (
    <nav className="navbar glass-panel">
      <div className="navbar-container">
        <div className="navbar-brand" onClick={() => handleLinkClick('landing')}>
          <span className="brand-logo">⚡</span>
          <span className="brand-name gradient-text">AI Resume Analyzer</span>
        </div>

        <button 
          className={`menu-toggle ${isOpen ? 'is-active' : ''}`} 
          onClick={() => setIsOpen(!isOpen)}
          aria-label="Toggle menu"
        >
          <span className="bar"></span>
          <span className="bar"></span>
          <span className="bar"></span>
        </button>

        <div className={`navbar-links ${isOpen ? 'is-open' : ''}`}>
          {isAuthenticated ? (
            <>
              <button onClick={() => handleLinkClick('dashboard')} className="nav-link">Dashboard</button>
              <button onClick={() => handleLinkClick('upload')} className="nav-link">Analyze Resume</button>
              <button onClick={() => handleLinkClick('history')} className="nav-link">History</button>
              <div className="user-profile">
                <span className="user-email" title={userEmail}>{userEmail}</span>
                <button onClick={onLogout} className="btn-logout">Logout</button>
              </div>
            </>
          ) : (
            <>
              <button onClick={() => handleLinkClick('login')} className="nav-link">Sign In</button>
              <button onClick={() => handleLinkClick('signup')} className="nav-link btn-signup">Get Started</button>
            </>
          )}
        </div>
      </div>
    </nav>
  );
}
