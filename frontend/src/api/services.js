import api from './axios'

export const authApi = {
  login: (email, password) => api.post('/auth/login', { email, password }),
  me: () => api.get('/auth/me'),
  changePassword: (data) => api.post('/auth/change-password', data),
}

export const studentApi = {
  getMe: () => api.get('/students/me'),
  getAll: () => api.get('/students'),
  create: (data) => api.post('/students', data),
  remove: (id) => api.delete(`/students/${id}`),
  bulkCreate: (file, collegeId) => {
    const formData = new FormData()
    formData.append('file', file)
    if (collegeId) formData.append('collegeId', collegeId)
    return api.post('/students/bulk', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
  },
  getEnrollments: () => api.get('/enrollments'),
  getSchedules: () => api.get('/class-schedules'),
}

export const attendanceApi = {
  getSummary: (studentId) => api.get(`/attendance/summary?studentId=${studentId}`),
  getEligibility: (studentId, teacherId, subjectId) =>
    api.get(`/attendance/eligibility?studentId=${studentId}&teacherId=${teacherId}&subjectId=${subjectId}`),
  uploadCsv: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/attendance/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
  },
}

export const complaintApi = {
  getMyComplaints: () => api.get('/complaints/my'),
  getMyComplaint: (id) => api.get(`/complaints/my/${id}`),
  getPublicComplaints: (params) => api.get('/complaints/public', { params }),
  getPublicComplaint: (id) => api.get(`/complaints/public/${id}`),
  submit: (data) => api.post('/complaints', data),
  getAll: (params) => api.get('/complaints', { params }),
  getOne: (id) => api.get(`/complaints/${id}`),
  updateStatus: (id, data) => api.patch(`/complaints/${id}/status`, data),
  uploadAttachment: (complaintId, file, isReviewer) => {
    const formData = new FormData()
    formData.append('file', file)
    const url = isReviewer ? `/complaints/${complaintId}/attachments` : `/complaints/my/${complaintId}/attachments`
    return api.post(url, formData, { headers: { 'Content-Type': 'multipart/form-data' } })
  },
}

export const reviewApi = {
  getAssignments: (params) => api.get('/review/assignments/my', { params }),
  createAssignment: (data) => api.post('/review/assignments', data),
  createInspectionReport: (data) => api.post('/review/inspection-reports', data),
  getInspectionReports: (complaintId) => api.get(`/review/complaints/${complaintId}/inspection-reports`),
}

export const evidenceApi = {
  getAll: () => api.get('/evidence/requests'),
  getOne: (id) => api.get(`/evidence/requests/${id}`),
  create: (data) => api.post('/evidence/requests', data),
  update: (id, data) => api.patch(`/evidence/requests/${id}`, data),
  createAccessLog: (data) => api.post('/evidence/access-logs', data),
  getAccessLogs: (evidenceRequestId) => api.get(`/evidence/access-logs?evidenceRequestId=${evidenceRequestId}`),
}

export const actionApi = {
  getByComplaint: (complaintId) => api.get(`/actions?complaintId=${complaintId}`),
  create: (data) => api.post('/actions', data),
}

export const institutionApi = {
  getStates: () => api.get('/states'),
  getDistricts: (stateId) => api.get('/districts', { params: stateId ? { stateId } : {} }),
  getUniversities: () => api.get('/universities'),
  getColleges: () => api.get('/colleges'),
  getDepartments: () => api.get('/departments'),
  createState: (data) => api.post('/states', data),
  createDistrict: (data) => api.post('/districts', data),
  createUniversity: (data) => api.post('/universities', data),
  createCollege: (data) => api.post('/colleges', data),
  createDepartment: (data) => api.post('/departments', data),
}

export const teacherApi = {
  getMe: () => api.get('/teachers/me'),
  getAll: () => api.get('/teachers'),
  create: (data) => api.post('/teachers', data),
}

export const subjectApi = {
  getAll: () => api.get('/subjects'),
  create: (data) => api.post('/subjects', data),
}

export const enrollmentApi = {
  getAll: () => api.get('/enrollments'),
  create: (data) => api.post('/enrollments', data),
}

export const catalogApi = {
  getColleges: (params) => api.get('/catalog/colleges', { params }),
  getCollegeTeachers: (collegeId) => api.get(`/catalog/colleges/${collegeId}/teachers`),
  getTeacherAssignments: (teacherId) => api.get(`/catalog/teachers/${teacherId}/assignments`),
}

export const cameraApi = {
  getClassrooms: () => api.get('/classrooms'),
  getCameras: () => api.get('/cameras'),
  createClassroom: (data) => api.post('/classrooms', data),
  createCamera: (data) => api.post('/cameras', data),
  updateCamera: (id, data) => api.put(`/cameras/${id}`, data),
}

export const scheduleApi = {
  getAll: () => api.get('/class-schedules'),
  create: (data) => api.post('/class-schedules', data),
  update: (id, data) => api.put(`/class-schedules/${id}`, data),
}

export const marksheetApi = {
  getAll: (params) => api.get('/marksheets', { params }),
  getOne: (id) => api.get(`/marksheets/${id}`),
  save: (data) => api.post('/marksheets', data),
}

export const reportApi = {
  getOverview: () => api.get('/reports/overview'),
  getTeacherReport: () => api.get('/reports/teachers'),
  getCollegeReport: () => api.get('/reports/colleges'),
}
