import api from './api';

const resumeService = {
  async uploadResume(file, jobDescription = '') {
    const formData = new FormData();
    formData.append('file', file);
    if (jobDescription) {
      formData.append('jobDescription', jobDescription);
    }

    const response = await api.post('/resumes/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data;
  },

  async getResume(resumeId) {
    const response = await api.get(`/resumes/${resumeId}`);
    return response.data;
  },

  async getResumes(page = 0, size = 10) {
    const response = await api.get(`/resumes?page=${page}&size=${size}`);
    return response.data;
  },

  async deleteResume(resumeId) {
    const response = await api.delete(`/resumes/${resumeId}`);
    return response.data;
  },

  async getAnalysis(resumeId) {
    const response = await api.get(`/resumes/${resumeId}/analysis`);
    return response.data;
  }
};

export default resumeService;
