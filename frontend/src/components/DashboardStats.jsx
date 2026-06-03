import React from 'react';
import './DashboardStats.css';

export default function DashboardStats({ stats }) {
  const { totalResumes = 0, averageScore = 0, highMatches = 0, needsReview = 0 } = stats || {};

  return (
    <div className="stats-grid">
      <div className="stat-card glass-panel stat-total">
        <div className="stat-icon">📂</div>
        <div className="stat-info">
          <span className="stat-value">{totalResumes}</span>
          <span className="stat-label">Total Resumes</span>
        </div>
        <div className="card-ambient-glow"></div>
      </div>

      <div className="stat-card glass-panel stat-average">
        <div className="stat-icon">📈</div>
        <div className="stat-info">
          <span className="stat-value">{averageScore}%</span>
          <span className="stat-label">Average Score</span>
        </div>
        <div className="card-ambient-glow"></div>
      </div>

      <div className="stat-card glass-panel stat-high">
        <div className="stat-icon">✨</div>
        <div className="stat-info">
          <span className="stat-value">{highMatches}</span>
          <span className="stat-label">Strong Fits (≥80)</span>
        </div>
        <div className="card-ambient-glow"></div>
      </div>

      <div className="stat-card glass-panel stat-low">
        <div className="stat-icon">⚠️</div>
        <div className="stat-info">
          <span className="stat-value">{needsReview}</span>
          <span className="stat-label">Needs Review (&lt;60)</span>
        </div>
        <div className="card-ambient-glow"></div>
      </div>
    </div>
  );
}
