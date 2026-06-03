import api from './api';

const analysisService = {
  async analyzeResume(resumeId, jobDescription = '') {
    const response = await api.post('/analysis/analyze', {
      resumeId,
      jobDescription
    });
    return response.data;
  },

  async getAnalysisHistory(page = 0, size = 10) {
    const response = await api.get(`/analysis/history?page=${page}&size=${size}`);
    return response.data;
  },

  async getAnalysisById(analysisId) {
    const response = await api.get(`/analysis/${analysisId}`);
    return response.data;
  },

  async deleteAnalysis(analysisId) {
    const response = await api.delete(`/analysis/${analysisId}`);
    return response.data;
  }
};

export default analysisService;
