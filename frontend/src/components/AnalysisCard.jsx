import React from 'react';
import './AnalysisCard.css';

export default function AnalysisCard({ analysis, onBackToUpload }) {
  if (!analysis) return null;

  const { atsScore, matchedKeywords = [], missingKeywords = [], suggestions = '' } = analysis;

  // Determine color matching score range
  const getScoreClass = (score) => {
    if (score >= 80) return 'score-excellent';
    if (score >= 60) return 'score-good';
    return 'score-poor';
  };

  // Radial SVG offsets for circular indicator
  const radius = 54;
  const circumference = 2 * Math.PI * radius;
  const strokeDashoffset = circumference - (atsScore / 100) * circumference;

  const recommendationsList = suggestions
    ? suggestions.split('\n').filter(line => line.trim().length > 0)
    : [];

  return (
    <div className="analysis-card-container glass-panel">
      <div className="analysis-header">
        <button className="btn-back" onClick={onBackToUpload}>← Upload New</button>
        <h2 className="analysis-main-title">ATS Audit Report</h2>
      </div>

      <div className="analysis-summary-grid">
        <div className="score-widget">
          <div className="svg-container">
            <svg className="radial-progress-svg" viewBox="0 0 120 120">
              <circle className="circle-bg" cx="60" cy="60" r={radius} />
              <circle 
                className={`circle-progress ${getScoreClass(atsScore)}`} 
                cx="60" 
                cy="60" 
                r={radius} 
                strokeDasharray={circumference}
                strokeDashoffset={strokeDashoffset}
              />
            </svg>
            <div className="score-text-overlay">
              <span className="score-val">{atsScore}</span>
              <span className="score-max">/100</span>
            </div>
          </div>
          <span className="score-label">Overall ATS Score</span>
        </div>

        <div className="analysis-intro-text">
          <h3 className="match-status">
            {atsScore >= 80 ? 'Highly Aligned' : atsScore >= 60 ? 'Moderate Alignment' : 'Needs Optimization'}
          </h3>
          <p className="analysis-desc">
            This profile matches {atsScore}% of the parsed keywords, experience, and formatting parameters computed from the target standard. Review missing skills and format guidelines below to raise your scores.
          </p>
        </div>
      </div>

      <div className="details-grid">
        <div className="keywords-column">
          <div className="keywords-section">
            <h4 className="section-subtitle matched-title">Matched Skills ({matchedKeywords.length})</h4>
            {matchedKeywords.length > 0 ? (
              <div className="tags-container">
                {matchedKeywords.map((tag, i) => (
                  <span key={i} className="tag matched-tag">{tag}</span>
                ))}
              </div>
            ) : (
              <span className="empty-keywords">No matched skills detected.</span>
            )}
          </div>

          <div className="keywords-section">
            <h4 className="section-subtitle missing-title">Missing Skills ({missingKeywords.length})</h4>
            {missingKeywords.length > 0 ? (
              <div className="tags-container">
                {missingKeywords.map((tag, i) => (
                  <span key={i} className="tag missing-tag">{tag}</span>
                ))}
              </div>
            ) : (
              <span className="empty-keywords text-success-light">No missing skills detected! Excellent match.</span>
            )}
          </div>
        </div>

        <div className="recommendations-column">
          <h4 className="section-subtitle recommendations-title">Targeted Suggestions</h4>
          {recommendationsList.length > 0 ? (
            <ul className="suggestions-list">
              {recommendationsList.map((item, i) => (
                <li key={i} className="suggestion-item">
                  <span className="bullet-point">📌</span>
                  <p className="suggestion-text">{item}</p>
                </li>
              ))}
            </ul>
          ) : (
            <p className="empty-keywords">No actions required. Your layout and parameters are optimized.</p>
          )}
        </div>
      </div>
    </div>
  );
}
