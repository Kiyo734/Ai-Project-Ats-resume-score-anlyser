import React from 'react';
import './HistoryTable.css';

export default function HistoryTable({ items, onView, onDelete, onAnalyze, isLoading }) {
  
  const formatDate = (dateString) => {
    if (!dateString) return 'N/A';
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  const getScoreBadgeClass = (score) => {
    if (score == null) return 'badge-pending';
    if (score >= 80) return 'badge-excellent';
    if (score >= 60) return 'badge-good';
    return 'badge-poor';
  };

  if (!items || items.length === 0) {
    return (
      <div className="empty-table-state glass-panel">
        <span className="empty-icon">📁</span>
        <h3 className="empty-title">No analyses recorded yet</h3>
        <p className="empty-desc">Upload a PDF resume and execute a scan to populate history records.</p>
      </div>
    );
  }

  return (
    <div className="table-responsive-wrapper glass-panel">
      <table className="history-table">
        <thead>
          <tr>
            <th>Resume Name</th>
            <th>Uploaded Date</th>
            <th>ATS Score</th>
            <th>Status</th>
            <th className="text-right">Actions</th>
          </tr>
        </thead>
        <tbody>
          {items.map((item) => (
            <tr key={item.id}>
              <td className="col-filename">
                <span className="file-indicator">📄</span>
                <span className="filename-text" title={item.fileName}>{item.fileName}</span>
              </td>
              <td className="col-date">
                {formatDate(item.uploadedAt)}
              </td>
              <td className="col-score">
                <span className={`score-badge ${getScoreBadgeClass(item.atsScore)}`}>
                  {item.atsScore != null ? `${item.atsScore}/100` : 'N/A'}
                </span>
              </td>
              <td className="col-status">
                <span className={`status-text ${item.atsScore != null ? 'status-complete' : 'status-pending'}`}>
                  {item.atsScore != null ? 'Audited' : 'Pending Audit'}
                </span>
              </td>
              <td className="col-actions text-right">
                <div className="action-buttons-group">
                  {item.atsScore != null ? (
                    <button 
                      onClick={() => onView(item)} 
                      className="btn-action btn-view"
                      disabled={isLoading}
                      title="View Analysis Report"
                    >
                      View
                    </button>
                  ) : (
                    <button 
                      onClick={() => onAnalyze(item)} 
                      className="btn-action btn-run"
                      disabled={isLoading}
                      title="Run Audit Scan"
                    >
                      Audit
                    </button>
                  )}
                  <button 
                    onClick={() => onDelete(item.id)} 
                    className="btn-action btn-delete"
                    disabled={isLoading}
                    title="Delete Entry"
                  >
                    Delete
                  </button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
