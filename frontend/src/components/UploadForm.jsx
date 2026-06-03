import React, { useState, useRef } from 'react';
import './UploadForm.css';

export default function UploadForm({ onUpload, isLoading }) {
  const [file, setFile] = useState(null);
  const [jobDescription, setJobDescription] = useState('');
  const [isDragActive, setIsDragActive] = useState(false);
  const [error, setError] = useState('');
  const fileInputRef = useRef(null);

  const handleDrag = (e) => {
    e.preventDefault();
    e.stopPropagation();
    if (e.type === "dragenter" || e.type === "dragover") {
      setIsDragActive(true);
    } else if (e.type === "dragleave") {
      setIsDragActive(false);
    }
  };

  const validateFile = (selectedFile) => {
    if (!selectedFile) return false;
    
    // Check file size (5MB limit)
    if (selectedFile.size > 5 * 1024 * 1024) {
      setError('File size exceeds the 5MB limit.');
      return false;
    }

    // Check MIME type or extension
    const fileType = selectedFile.type;
    const fileName = selectedFile.name;
    if (fileType !== 'application/pdf' && !fileName.toLowerCase().endsWith('.pdf')) {
      setError('Only PDF files are supported.');
      return false;
    }

    setError('');
    return true;
  };

  const handleDrop = (e) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragActive(false);
    
    if (e.dataTransfer.files && e.dataTransfer.files[0]) {
      const selectedFile = e.dataTransfer.files[0];
      if (validateFile(selectedFile)) {
        setFile(selectedFile);
      }
    }
  };

  const handleChange = (e) => {
    e.preventDefault();
    if (e.target.files && e.target.files[0]) {
      const selectedFile = e.target.files[0];
      if (validateFile(selectedFile)) {
        setFile(selectedFile);
      }
    }
  };

  const handleButtonClick = () => {
    fileInputRef.current.click();
  };

  const handleRemoveFile = () => {
    setFile(null);
    setError('');
    if (fileInputRef.current) {
      fileInputRef.current.value = '';
    }
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!file) {
      setError('Please select a resume file first.');
      return;
    }
    onUpload(file, jobDescription);
  };

  return (
    <div className="upload-container glass-panel">
      <h2 className="upload-title">Scan Resume for ATS Match</h2>
      <p className="upload-subtitle">Upload a PDF resume and check how well it aligns with target roles.</p>
      
      <form onSubmit={handleSubmit} className="upload-form">
        <div 
          className={`drag-drop-zone ${isDragActive ? 'drag-active' : ''} ${file ? 'has-file' : ''}`}
          onDragEnter={handleDrag}
          onDragLeave={handleDrag}
          onDragOver={handleDrag}
          onDrop={handleDrop}
        >
          <input 
            ref={fileInputRef}
            type="file" 
            className="file-input-hidden" 
            accept=".pdf"
            onChange={handleChange}
          />
          
          {!file ? (
            <div className="drag-prompt" onClick={handleButtonClick}>
              <div className="upload-icon">📄</div>
              <p className="drag-text">Drag & drop your PDF resume here, or <span className="browse-link">browse files</span></p>
              <span className="file-limits">Supports PDF up to 5MB</span>
            </div>
          ) : (
            <div className="file-details">
              <div className="file-icon">✅</div>
              <div className="file-meta">
                <span className="file-name">{file.name}</span>
                <span className="file-size">{(file.size / (1024 * 1024)).toFixed(2)} MB</span>
              </div>
              <button type="button" className="btn-remove-file" onClick={handleRemoveFile}>✕</button>
            </div>
          )}
        </div>

        {error && <div className="error-message">{error}</div>}

        <div className="jd-section">
          <label htmlFor="jd-textarea" className="jd-label">Job Description (Recommended)</label>
          <textarea
            id="jd-textarea"
            className="jd-textarea"
            placeholder="Paste the job description keywords, skills, and duties here to perform matching analysis..."
            value={jobDescription}
            onChange={(e) => setJobDescription(e.target.value)}
            disabled={isLoading}
          />
        </div>

        <button 
          type="submit" 
          className="btn-submit-upload"
          disabled={isLoading || !file}
        >
          {isLoading ? (
            <span className="spinner-container">
              <span className="btn-spinner"></span> Analyzing Resume...
            </span>
          ) : (
            'Execute ATS Scan'
          )}
        </button>
      </form>
    </div>
  );
}
