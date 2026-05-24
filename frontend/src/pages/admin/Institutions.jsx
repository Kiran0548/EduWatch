import { useEffect, useMemo, useState } from 'react'
import { Building2, Plus, Globe, GraduationCap, MapPin, Landmark, School2 } from 'lucide-react'
import toast from 'react-hot-toast'
import { institutionApi } from '../../api/services'

function Modal({ title, onClose, children }) {
  return (
    <div className="modal-backdrop" onClick={(event) => event.target === event.currentTarget && onClose()}>
      <div className="modal">
        <div className="modal-header">
          <h2>{title}</h2>
          <button className="modal-close" onClick={onClose}>x</button>
        </div>
        <div>{children}</div>
      </div>
    </div>
  )
}

function SummaryCard({ icon, iconClass, label, value, onClick }) {
  return (
    <div className="stat-card" onClick={onClick} style={{ cursor: 'pointer' }}>
      <div className={`stat-icon ${iconClass}`}>{icon}</div>
      <div className="stat-body">
        <div className="stat-value">{value}</div>
        <div className="stat-label">{label}</div>
      </div>
      <Plus size={16} className="text-muted" style={{ marginLeft: 'auto' }} />
    </div>
  )
}

export default function AdminInstitutions() {
  const [states, setStates] = useState([])
  const [districts, setDistricts] = useState([])
  const [universities, setUniversities] = useState([])
  const [colleges, setColleges] = useState([])
  const [departments, setDepartments] = useState([])
  const [loading, setLoading] = useState(true)
  const [modal, setModal] = useState(null)
  const [saving, setSaving] = useState(false)

  const [stateForm, setStateForm] = useState({ name: '', code: '' })
  const [districtForm, setDistrictForm] = useState({ name: '', code: '', stateId: '' })
  const [universityForm, setUniversityForm] = useState({ name: '', code: '', address: '', stateId: '' })
  const [collegeForm, setCollegeForm] = useState({ name: '', code: '', address: '', universityId: '', districtId: '' })
  const [departmentForm, setDepartmentForm] = useState({ name: '', code: '', collegeId: '' })

  function loadAll() {
    setLoading(true)
    Promise.all([
      institutionApi.getStates(),
      institutionApi.getDistricts(),
      institutionApi.getUniversities(),
      institutionApi.getColleges(),
      institutionApi.getDepartments(),
    ])
      .then(([statesResponse, districtsResponse, universitiesResponse, collegesResponse, departmentsResponse]) => {
        setStates(statesResponse.data.data || [])
        setDistricts(districtsResponse.data.data || [])
        setUniversities(universitiesResponse.data.data || [])
        setColleges(collegesResponse.data.data || [])
        setDepartments(departmentsResponse.data.data || [])
      })
      .catch(() => toast.error('Failed to load institution data'))
      .finally(() => setLoading(false))
  }

  useEffect(loadAll, [])

  const stateSummary = useMemo(() => (
    states.map((state) => ({
      ...state,
      districtCount: districts.filter((district) => district.stateId === state.id).length,
      universityCount: universities.filter((university) => university.stateId === state.id).length,
      collegeCount: colleges.filter((college) => college.stateId === state.id).length,
    }))
  ), [states, districts, universities, colleges])

  async function saveState() {
    if (!stateForm.name || !stateForm.code) return toast.error('State name and code are required')
    setSaving(true)
    try {
      await institutionApi.createState(stateForm)
      toast.success('State created successfully')
      setModal(null)
      setStateForm({ name: '', code: '' })
      loadAll()
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to create state')
    } finally {
      setSaving(false)
    }
  }

  async function saveDistrict() {
    if (!districtForm.name || !districtForm.stateId) return toast.error('District name and state are required')
    setSaving(true)
    try {
      await institutionApi.createDistrict(districtForm)
      toast.success('District created successfully')
      setModal(null)
      setDistrictForm({ name: '', code: '', stateId: '' })
      loadAll()
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to create district')
    } finally {
      setSaving(false)
    }
  }

  async function saveUniversity() {
    if (!universityForm.name || !universityForm.code || !universityForm.stateId) {
      return toast.error('University name, code, and state are required')
    }
    setSaving(true)
    try {
      await institutionApi.createUniversity(universityForm)
      toast.success('University created successfully')
      setModal(null)
      setUniversityForm({ name: '', code: '', address: '', stateId: '' })
      loadAll()
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to create university')
    } finally {
      setSaving(false)
    }
  }

  async function saveCollege() {
    if (!collegeForm.name || !collegeForm.code || !collegeForm.universityId || !collegeForm.districtId) {
      return toast.error('College name, code, university, and district are required')
    }
    setSaving(true)
    try {
      await institutionApi.createCollege(collegeForm)
      toast.success('College created successfully')
      setModal(null)
      setCollegeForm({ name: '', code: '', address: '', universityId: '', districtId: '' })
      loadAll()
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to create college')
    } finally {
      setSaving(false)
    }
  }

  async function saveDepartment() {
    if (!departmentForm.name || !departmentForm.collegeId) return toast.error('Department name and college are required')
    setSaving(true)
    try {
      await institutionApi.createDepartment(departmentForm)
      toast.success('Department created successfully')
      setModal(null)
      setDepartmentForm({ name: '', code: '', collegeId: '' })
      loadAll()
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to create department')
    } finally {
      setSaving(false)
    }
  }

  if (loading) {
    return <div className="page-loader"><div className="spinner" style={{ width: 36, height: 36 }} /></div>
  }

  return (
    <div>
      <div className="page-header">
        <h1>Super Admin Setup</h1>
        <p>Manually add states, districts, universities, colleges, and departments before assigning teachers and users.</p>
      </div>

      <div className="page-body">
        <div className="alert alert-info">
          <div>
            Use this section in order: create a state, then district, then university, then college, and finally departments.
          </div>
        </div>

        <div className="stats-grid" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))' }}>
          <SummaryCard icon={<Globe size={18} />} iconClass="blue" label="States" value={states.length} onClick={() => setModal('state')} />
          <SummaryCard icon={<MapPin size={18} />} iconClass="cyan" label="Districts" value={districts.length} onClick={() => setModal('district')} />
          <SummaryCard icon={<GraduationCap size={18} />} iconClass="purple" label="Universities" value={universities.length} onClick={() => setModal('university')} />
          <SummaryCard icon={<Building2 size={18} />} iconClass="amber" label="Colleges" value={colleges.length} onClick={() => setModal('college')} />
          <SummaryCard icon={<Landmark size={18} />} iconClass="green" label="Departments" value={departments.length} onClick={() => setModal('department')} />
        </div>

        <div className="grid-2" style={{ gap: 24, alignItems: 'start' }}>
          <div className="card">
            <div className="section-header">
              <h2>States and Universities</h2>
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              {stateSummary.map((state) => (
                <div key={state.id} style={{ padding: 16, borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', gap: 12, alignItems: 'start' }}>
                    <div>
                      <div style={{ fontWeight: 700 }}>{state.name}{state.code ? ` (${state.code})` : ''}</div>
                      <div className="text-sm text-secondary" style={{ marginTop: 4 }}>
                        {state.districtCount} districts, {state.universityCount} universities, {state.collegeCount} colleges
                      </div>
                    </div>
                    <span className="badge badge-blue">{state.collegeCount} colleges</span>
                  </div>
                </div>
              ))}
            </div>
          </div>

          <div className="card">
            <div className="section-header">
              <h2>Colleges and Departments</h2>
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              {colleges.map((college) => (
                <div key={college.id} style={{ padding: 16, borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
                  <div style={{ fontWeight: 700 }}>{college.name}</div>
                  <div className="text-sm text-secondary" style={{ marginTop: 4 }}>{college.universityName}</div>
                  <div className="text-xs text-muted" style={{ marginTop: 4 }}>{college.districtName} - {college.stateName}</div>
                  <div className="text-xs text-muted" style={{ marginTop: 6 }}>
                    {departments.filter((department) => department.collegeId === college.id).length} departments
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>

        <div className="card mt-24">
          <div className="section-header">
            <h2>Universities</h2>
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))', gap: 12 }}>
            {universities.map((university) => (
              <div key={university.id} style={{ padding: 16, borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
                <div style={{ fontWeight: 700 }}>{university.name}</div>
                <div className="text-xs text-muted" style={{ marginTop: 4 }}>{university.stateName}</div>
                <div className="text-xs text-muted" style={{ marginTop: 4 }}>{university.code}</div>
                {university.address && <div className="text-xs text-secondary" style={{ marginTop: 8 }}>{university.address}</div>}
              </div>
            ))}
          </div>
        </div>
      </div>

      {modal === 'state' && (
        <Modal title="Add State" onClose={() => setModal(null)}>
          <div className="form-group">
            <label className="form-label">State Name *</label>
            <input className="form-input" value={stateForm.name} onChange={(event) => setStateForm({ ...stateForm, name: event.target.value })} placeholder="Karnataka" />
          </div>
          <div className="form-group">
            <label className="form-label">State Code *</label>
            <input className="form-input" value={stateForm.code} onChange={(event) => setStateForm({ ...stateForm, code: event.target.value })} placeholder="KA" />
          </div>
          <div className="modal-footer">
            <button className="btn btn-ghost" onClick={() => setModal(null)}>Cancel</button>
            <button className="btn btn-primary" onClick={saveState} disabled={saving}>{saving ? 'Saving...' : 'Save State'}</button>
          </div>
        </Modal>
      )}

      {modal === 'district' && (
        <Modal title="Add District" onClose={() => setModal(null)}>
          <div className="form-group">
            <label className="form-label">State *</label>
            <select className="form-select" value={districtForm.stateId} onChange={(event) => setDistrictForm({ ...districtForm, stateId: event.target.value })}>
              <option value="">Select State</option>
              {states.map((state) => <option key={state.id} value={state.id}>{state.name}</option>)}
            </select>
          </div>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">District Name *</label>
              <input className="form-input" value={districtForm.name} onChange={(event) => setDistrictForm({ ...districtForm, name: event.target.value })} placeholder="Bengaluru Urban" />
            </div>
            <div className="form-group">
              <label className="form-label">District Code</label>
              <input className="form-input" value={districtForm.code} onChange={(event) => setDistrictForm({ ...districtForm, code: event.target.value })} placeholder="BLR-U" />
            </div>
          </div>
          <div className="modal-footer">
            <button className="btn btn-ghost" onClick={() => setModal(null)}>Cancel</button>
            <button className="btn btn-primary" onClick={saveDistrict} disabled={saving}>{saving ? 'Saving...' : 'Save District'}</button>
          </div>
        </Modal>
      )}

      {modal === 'university' && (
        <Modal title="Add University" onClose={() => setModal(null)}>
          <div className="form-group">
            <label className="form-label">State *</label>
            <select className="form-select" value={universityForm.stateId} onChange={(event) => setUniversityForm({ ...universityForm, stateId: event.target.value })}>
              <option value="">Select State</option>
              {states.map((state) => <option key={state.id} value={state.id}>{state.name}</option>)}
            </select>
          </div>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">University Name *</label>
              <input className="form-input" value={universityForm.name} onChange={(event) => setUniversityForm({ ...universityForm, name: event.target.value })} placeholder="Visvesvaraya Technological University" />
            </div>
            <div className="form-group">
              <label className="form-label">University Code *</label>
              <input className="form-input" value={universityForm.code} onChange={(event) => setUniversityForm({ ...universityForm, code: event.target.value })} placeholder="VTU" />
            </div>
          </div>
          <div className="form-group">
            <label className="form-label">Address</label>
            <textarea className="form-textarea" rows={3} value={universityForm.address} onChange={(event) => setUniversityForm({ ...universityForm, address: event.target.value })} placeholder="Belagavi, Karnataka" />
          </div>
          <div className="modal-footer">
            <button className="btn btn-ghost" onClick={() => setModal(null)}>Cancel</button>
            <button className="btn btn-primary" onClick={saveUniversity} disabled={saving}>{saving ? 'Saving...' : 'Save University'}</button>
          </div>
        </Modal>
      )}

      {modal === 'college' && (
        <Modal title="Add College" onClose={() => setModal(null)}>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">University *</label>
              <select className="form-select" value={collegeForm.universityId} onChange={(event) => setCollegeForm({ ...collegeForm, universityId: event.target.value })}>
                <option value="">Select University</option>
                {universities.map((university) => <option key={university.id} value={university.id}>{university.name}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">District *</label>
              <select className="form-select" value={collegeForm.districtId} onChange={(event) => setCollegeForm({ ...collegeForm, districtId: event.target.value })}>
                <option value="">Select District</option>
                {districts.map((district) => <option key={district.id} value={district.id}>{district.name} ({district.stateName})</option>)}
              </select>
            </div>
          </div>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">College Name *</label>
              <input className="form-input" value={collegeForm.name} onChange={(event) => setCollegeForm({ ...collegeForm, name: event.target.value })} placeholder="Government Engineering College Bengaluru" />
            </div>
            <div className="form-group">
              <label className="form-label">College Code *</label>
              <input className="form-input" value={collegeForm.code} onChange={(event) => setCollegeForm({ ...collegeForm, code: event.target.value })} placeholder="GECB001" />
            </div>
          </div>
          <div className="form-group">
            <label className="form-label">Address</label>
            <textarea className="form-textarea" rows={3} value={collegeForm.address} onChange={(event) => setCollegeForm({ ...collegeForm, address: event.target.value })} placeholder="Full college address" />
          </div>
          <div className="modal-footer">
            <button className="btn btn-ghost" onClick={() => setModal(null)}>Cancel</button>
            <button className="btn btn-primary" onClick={saveCollege} disabled={saving}>{saving ? 'Saving...' : 'Save College'}</button>
          </div>
        </Modal>
      )}

      {modal === 'department' && (
        <Modal title="Add Department" onClose={() => setModal(null)}>
          <div className="form-group">
            <label className="form-label">College *</label>
            <select className="form-select" value={departmentForm.collegeId} onChange={(event) => setDepartmentForm({ ...departmentForm, collegeId: event.target.value })}>
              <option value="">Select College</option>
              {colleges.map((college) => <option key={college.id} value={college.id}>{college.name}</option>)}
            </select>
          </div>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Department Name *</label>
              <input className="form-input" value={departmentForm.name} onChange={(event) => setDepartmentForm({ ...departmentForm, name: event.target.value })} placeholder="Computer Science and Engineering" />
            </div>
            <div className="form-group">
              <label className="form-label">Department Code</label>
              <input className="form-input" value={departmentForm.code} onChange={(event) => setDepartmentForm({ ...departmentForm, code: event.target.value })} placeholder="CSE" />
            </div>
          </div>
          <div className="modal-footer">
            <button className="btn btn-ghost" onClick={() => setModal(null)}>Cancel</button>
            <button className="btn btn-primary" onClick={saveDepartment} disabled={saving}>{saving ? 'Saving...' : 'Save Department'}</button>
          </div>
        </Modal>
      )}
    </div>
  )
}
