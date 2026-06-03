import React, { useState, useEffect } from 'react';
import Navbar from './components/Navbar';
import LoginForm from './components/LoginForm';
import SignupForm from './components/SignupForm';
import UploadForm from './components/UploadForm';
import AnalysisCard from './components/AnalysisCard';
import DashboardStats from './components/DashboardStats';
import HistoryTable from './components/HistoryTable';

import authService from './services/auth.service';
import resumeService from './services/resume.service';
import analysisService from './services/analysis.service';

export default function App() {
  const [page, setPage] = useState('landing');
  const [isAuthenticated, setIsAuthenticated] = useState(authService.isAuthenticated());
  const [user, setUser] = useState(authService.getCurrentUser());
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState('');
  const [activeAnalysis, setActiveAnalysis] = useState(null);

  // Dashboard Data
  const [resumes, setResumes] = useState([]);
  const [historyItems, setHistoryItems] = useState([]);
  const [stats, setStats] = useState({
    totalResumes: 0,
    averageScore: 0,
    highMatches: 0,
    needsReview: 0
  });

  useEffect(() => {
    // Capture session expiration events from Axios interceptors
    const handleAuthExpired = () => {
      setIsAuthenticated(false);
      setUser(null);
      setPage('login');
      setError('Your session has expired. Please sign in again.');
    };

    window.addEventListener('auth-expired', handleAuthExpired);
    
    if (isAuthenticated) {
      setPage('dashboard');
      fetchDashboardData();
    } else {
      setPage('landing');
    }

    return () => {
      window.removeEventListener('auth-expired', handleAuthExpired);
    };
  }, [isAuthenticated]);

  const fetchDashboardData = async () => {
    setIsLoading(true);
    setError('');
    try {
      // 1. Fetch Resumes List
      const resumesPage = await resumeService.getResumes(0, 50);
      const resumeList = resumesPage.content || [];
      setResumes(resumeList);

      // 2. Fetch History Reports
      const historyPage = await analysisService.getAnalysisHistory(0, 50);
      const historyList = historyPage.content || [];
      setHistoryItems(historyList);

      // 3. Compute Metrics Heuristics
      const scores = historyList.map(h => h.atsScore).filter(s => s != null);
      const average = scores.length > 0 ? Math.round(scores.reduce((a, b) => a + b, 0) / scores.length) : 0;
      const high = scores.filter(s => s >= 80).length;
      const low = scores.filter(s => s < 60).length;

      setStats({
        totalResumes: resumeList.length,
        averageScore: average,
        highMatches: high,
        needsReview: low
      });
    } catch (err) {
      console.error("Failed to load dashboard parameters:", err);
      // Fallback details if backend is offline/locally starting
      setStats({
        totalResumes: 0,
        averageScore: 0,
        highMatches: 0,
        needsReview: 0
      });
    } finally {
      setIsLoading(false);
    }
  };

  const handleLogin = async (credentials) => {
    setIsLoading(true);
    setError('');
    try {
      const data = await authService.login(credentials.email, credentials.password);
      setIsAuthenticated(true);
      setUser(authService.getCurrentUser());
      setPage('dashboard');
    } catch (err) {
      setError(err.response?.data?.message || 'Invalid email or password.');
    } finally {
      setIsLoading(false);
    }
  };

  const handleSignup = async (details) => {
    setIsLoading(true);
    setError('');
    try {
      await authService.register(details.name, details.email, details.password);
      setPage('login');
      setError('Registration successful! Please sign in with your credentials.');
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed. Email might be in use.');
    } finally {
      setIsLoading(false);
    }
  };

  const handleLogout = () => {
    authService.logout();
    setIsAuthenticated(false);
    setUser(null);
    setPage('landing');
    setError('');
    setActiveAnalysis(null);
    setResumes([]);
    setHistoryItems([]);
  };

  const handleUploadResume = async (file, jd) => {
    setIsLoading(true);
    setError('');
    try {
      // 1. Upload file and clean metadata
      const resumeData = await resumeService.uploadResume(file, jd);
      
      // 2. Perform dynamic scoring calculation
      const auditResult = await analysisService.analyzeResume(resumeData.id, jd);
      
      setActiveAnalysis(auditResult);
      setPage('result');
      fetchDashboardData(); // Refresh list caches
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to scan resume file.');
    } finally {
      setIsLoading(false);
    }
  };

  const handleViewAnalysis = async (item) => {
    setIsLoading(true);
    try {
      const detail = await analysisService.getAnalysisById(item.id);
      setActiveAnalysis(detail);
      setPage('result');
    } catch (err) {
      setError('Failed to load analysis report.');
    } finally {
      setIsLoading(false);
    }
  };

  const handleRunAnalysis = async (item) => {
    setIsLoading(true);
    setError('');
    try {
      // Run analysis on existing file ID
      const auditResult = await analysisService.analyzeResume(item.id, item.jobDescription || '');
      setActiveAnalysis(auditResult);
      setPage('result');
      fetchDashboardData();
    } catch (err) {
      setError('Failed to execute analysis.');
    } finally {
      setIsLoading(false);
    }
  };

  const handleDeleteResume = async (id) => {
    if (!window.confirm("Are you sure you want to delete this resume entry? This deletes the PDF and audit findings permanently.")) return;
    setIsLoading(true);
    try {
      await resumeService.deleteResume(id);
      fetchDashboardData();
    } catch (err) {
      setError('Failed to delete resume entry.');
    } finally {
      setIsLoading(false);
    }
  };

  const renderContent = () => {
    switch (page) {
      case 'landing':
        return (
          <div className="landing-hero" style={{ padding: '80px 20px', textAlign: 'center', maxWidth: '800px', margin: '0 auto' }}>
            <h1 className="gradient-text" style={{ fontSize: '48px', fontWeight: '800', marginBottom: '24px', lineHeight: '1.2' }}>
              Maximize Your Interview Matches
            </h1>
            <p style={{ color: 'var(--text-secondary)', fontSize: '18px', marginBottom: '40px', lineHeight: '1.6' }}>
              AI Resume Analyzer scans your credentials against standard recruiter ATS guidelines, uncovering missing keywords, parsing layout formats, and evaluating impact metrics.
            </p>
            <button 
              onClick={() => setPage('signup')} 
              className="btn-signup" 
              style={{ border: 'none', borderRadius: 'var(--border-radius-sm)', cursor: 'pointer', padding: '16px 36px', fontSize: '16px' }}
            >
              Analyze Your Resume Now
            </button>
          </div>
        );
      case 'login':
        return (
          <LoginForm 
            onSubmit={handleLogin} 
            onNavigateToSignup={() => setPage('signup')} 
            isLoading={isLoading} 
            apiError={error}
          />
        );
      case 'signup':
        return (
          <SignupForm 
            onSubmit={handleSignup} 
            onNavigateToLogin={() => setPage('login')} 
            isLoading={isLoading} 
            apiError={error}
          />
        );
      case 'dashboard':
        return (
          <div style={{ maxWidth: '1200px', margin: '0 auto 48px auto', padding: '0 24px', width: '100%' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
              <h2 style={{ fontFamily: 'var(--font-display)', fontSize: '24px', fontWeight: '700' }}>Workspace Overview</h2>
              <button 
                onClick={() => setPage('upload')} 
                className="btn-signup"
                style={{ border: 'none', borderRadius: 'var(--border-radius-sm)', cursor: 'pointer', padding: '10px 20px', fontSize: '14px' }}
              >
                + Upload PDF
              </button>
            </div>
            <DashboardStats stats={stats} />
            <h3 style={{ fontFamily: 'var(--font-display)', fontSize: '18px', fontWeight: '700', marginBottom: '16px' }}>Audit Scan Logs</h3>
            <HistoryTable 
              items={historyItems} 
              onView={handleViewAnalysis} 
              onDelete={async (id) => {
                // Find matching analysis and delete it, or delete parent resume
                const targetHistory = historyItems.find(h => h.id === id);
                if (targetHistory) {
                  await handleDeleteResume(targetHistory.resumeId);
                }
              }}
              onAnalyze={handleRunAnalysis}
              isLoading={isLoading}
            />
          </div>
        );
      case 'upload':
        return (
          <UploadForm 
            onUpload={handleUploadResume} 
            isLoading={isLoading} 
          />
        );
      case 'result':
        return (
          <AnalysisCard 
            analysis={activeAnalysis} 
            onBackToUpload={() => setPage('dashboard')} 
          />
        );
      default:
        return setPage('landing');
    }
  };

  return (
    <div className="app-shell" style={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      <Navbar 
        isAuthenticated={isAuthenticated} 
        userEmail={user ? user.email : ''} 
        onLogout={handleLogout} 
        onNavigate={(p) => {
          if (!isAuthenticated && p !== 'landing' && p !== 'login' && p !== 'signup') {
            setPage('login');
          } else {
            setPage(p);
          }
        }} 
      />
      <main style={{ flex: '1', display: 'flex', alignItems: 'center', justifyContent: 'center', width: '100%' }}>
        {renderContent()}
      </main>
    </div>
  );
}
