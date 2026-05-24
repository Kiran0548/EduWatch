import { useEffect, useMemo, useState } from 'react'
import { Camera, Plus, Wifi, WifiOff, Pencil, Search } from 'lucide-react'
import toast from 'react-hot-toast'
import { cameraApi, institutionApi } from '../../api/services'

function Modal({ title, onClose, children }) {
  return (
    <div className="modal-backdrop" onClick={(event) => event.target === event.currentTarget && onClose()}>
      <div className="modal">
        <div className="modal-header">
          <h2>{title}</h2>
          <button className="modal-close" onClick={onClose}>x</button>
        </div>
        {children}
      </div>
    </div>
  )
}

export default function AdminCameras() {
  const [classrooms, setClassrooms] = useState([])
  const [cameras, setCameras] = useState([])
  const [colleges, setColleges] = useState([])
  const [loading, setLoading] = useState(true)
  const [modal, setModal] = useState(null)
  const [editingCamera, setEditingCamera] = useState(null)
  const [roomForm, setRoomForm] = useState({ collegeId: '', buildingName: '', floor: '', roomNumber: '', displayName: '' })
  const [camForm, setCamForm] = useState({ classroomId: '', cameraCode: '', vendorName: '', streamReference: '', retentionDays: 90, status: 'ACTIVE' })
  const [saving, setSaving] = useState(false)
  const [collegeFilter, setCollegeFilter] = useState('')
  const [cameraSearch, setCameraSearch] = useState('')

  function resetCameraForm() {
    setEditingCamera(null)
    setCamForm({ classroomId: '', cameraCode: '', vendorName: '', streamReference: '', retentionDays: 90, status: 'ACTIVE' })
  }

  function load() {
    setLoading(true)
    Promise.all([
      cameraApi.getClassrooms(),
      cameraApi.getCameras(),
      institutionApi.getColleges(),
    ])
      .then(([classroomRes, cameraRes, collegeRes]) => {
        setClassrooms(classroomRes.data.data || [])
        setCameras(cameraRes.data.data || [])
        setColleges(collegeRes.data.data || [])
      })
      .catch(() => toast.error('Failed to load camera data'))
      .finally(() => setLoading(false))
  }

  useEffect(load, [])

  async function saveRoom() {
    const { collegeId, buildingName, roomNumber, displayName } = roomForm
    if (!collegeId || !buildingName || !roomNumber || !displayName) return toast.error('Fill required fields')
    setSaving(true)
    try {
      await cameraApi.createClassroom(roomForm)
      toast.success('Classroom created')
      setModal(null)
      setRoomForm({ collegeId: '', buildingName: '', floor: '', roomNumber: '', displayName: '' })
      load()
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to create classroom')
    } finally {
      setSaving(false)
    }
  }

  async function saveCamera() {
    const { classroomId, cameraCode, streamReference } = camForm
    if (!classroomId || !cameraCode || !streamReference) return toast.error('Fill required fields')
    setSaving(true)
    try {
      if (editingCamera) {
        await cameraApi.updateCamera(editingCamera.id, camForm)
        toast.success('Camera updated')
      } else {
        await cameraApi.createCamera(camForm)
        toast.success('Camera registered')
      }
      setModal(null)
      resetCameraForm()
      load()
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to save camera')
    } finally {
      setSaving(false)
    }
  }

  const filteredClassrooms = useMemo(
    () => (collegeFilter ? classrooms.filter((classroom) => classroom.collegeId === collegeFilter) : classrooms),
    [classrooms, collegeFilter],
  )

  const filteredCameras = useMemo(() => (
    cameras.filter((camera) => {
      const search = cameraSearch.trim().toLowerCase()
      const matchesCollege = !collegeFilter || camera.collegeId === collegeFilter
      const matchesSearch = !search
        || camera.cameraCode?.toLowerCase().includes(search)
        || camera.vendorName?.toLowerCase().includes(search)
        || camera.classroomDisplayName?.toLowerCase().includes(search)
        || camera.status?.toLowerCase().includes(search)
      return matchesCollege && matchesSearch
    })
  ), [cameras, cameraSearch, collegeFilter])

  const activeCount = cameras.filter((camera) => camera.status === 'ACTIVE').length

  function openCameraEditor(camera) {
    setEditingCamera(camera)
    setCamForm({
      classroomId: camera.classroomId,
      cameraCode: camera.cameraCode,
      vendorName: camera.vendorName || '',
      streamReference: camera.streamReference,
      retentionDays: camera.retentionDays,
      status: camera.status,
    })
    setModal('camera')
  }

  if (loading) return <div className="page-loader"><div className="spinner" style={{ width: 36, height: 36 }} /></div>

  return (
    <div>
      <div className="page-header">
        <h1>Classrooms and Cameras</h1>
        <p>Register classrooms, monitor camera inventory, and update stream assignments for verification teams.</p>
      </div>
      <div className="page-body">
        <div className="stats-grid" style={{ gridTemplateColumns: 'repeat(3, 1fr)', marginBottom: 24 }}>
          <div className="stat-card">
            <div className="stat-icon blue"><Camera size={20} /></div>
            <div className="stat-body"><div className="stat-value">{classrooms.length}</div><div className="stat-label">Classrooms</div></div>
          </div>
          <div className="stat-card">
            <div className="stat-icon green"><Wifi size={20} /></div>
            <div className="stat-body"><div className="stat-value">{activeCount}</div><div className="stat-label">Active Cameras</div></div>
          </div>
          <div className="stat-card">
            <div className="stat-icon red"><WifiOff size={20} /></div>
            <div className="stat-body"><div className="stat-value">{cameras.length - activeCount}</div><div className="stat-label">Non-Active Cameras</div></div>
          </div>
        </div>

        <div className="grid-2" style={{ gap: 24, alignItems: 'start' }}>
          <div className="card">
            <div className="section-header" style={{ marginBottom: 16 }}>
              <h2>Classrooms ({filteredClassrooms.length})</h2>
              <button className="btn btn-primary btn-sm" onClick={() => setModal('room')}>
                <Plus size={13} /> Add Classroom
              </button>
            </div>

            <div className="form-group" style={{ marginBottom: 16 }}>
              <label className="form-label">College Filter</label>
              <select className="form-select" value={collegeFilter} onChange={(event) => setCollegeFilter(event.target.value)}>
                <option value="">All colleges</option>
                {colleges.map((college) => <option key={college.id} value={college.id}>{college.name}</option>)}
              </select>
            </div>

            {filteredClassrooms.length === 0 ? (
              <div className="empty-state" style={{ padding: '20px 0' }}><Camera size={32} /><p>No classrooms yet</p></div>
            ) : filteredClassrooms.map((classroom) => (
              <div key={classroom.id} style={{ padding: '12px 14px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border)', background: 'var(--bg-input)', marginBottom: 8 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                  <div>
                    <div style={{ fontWeight: 600, fontSize: 14 }}>{classroom.displayName}</div>
                    <div className="text-xs text-muted">{classroom.buildingName} | Floor {classroom.floor || '-'} | Room {classroom.roomNumber}</div>
                    <div className="text-xs text-muted">{classroom.collegeName}</div>
                  </div>
                  <span className="badge badge-blue">{cameras.filter((camera) => camera.classroomId === classroom.id).length} cams</span>
                </div>
              </div>
            ))}
          </div>

          <div className="card">
            <div className="section-header" style={{ marginBottom: 16 }}>
              <h2>Cameras ({filteredCameras.length})</h2>
              <button className="btn btn-primary btn-sm" onClick={() => { resetCameraForm(); setModal('camera') }}>
                <Plus size={13} /> Register Camera
              </button>
            </div>

            <div className="form-group" style={{ marginBottom: 16 }}>
              <label className="form-label">Search Camera</label>
              <div style={{ position: 'relative' }}>
                <Search size={14} style={{ position: 'absolute', left: 12, top: 13, color: 'var(--text-muted)' }} />
                <input className="form-input" style={{ paddingLeft: 34 }} value={cameraSearch} onChange={(event) => setCameraSearch(event.target.value)} placeholder="Search by code, room, vendor, or status..." />
              </div>
            </div>

            {filteredCameras.length === 0 ? (
              <div className="empty-state" style={{ padding: '20px 0' }}><Camera size={32} /><p>No cameras found</p></div>
            ) : filteredCameras.map((camera) => (
              <div key={camera.id} style={{ padding: '12px 14px', borderRadius: 'var(--radius-sm)', border: `1px solid ${camera.status === 'ACTIVE' ? 'rgba(34,197,94,0.3)' : 'var(--border)'}`, background: camera.status === 'ACTIVE' ? 'rgba(34,197,94,0.05)' : 'var(--bg-input)', marginBottom: 8 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 12 }}>
                  <div>
                    <div style={{ fontWeight: 600, fontSize: 14 }}>{camera.cameraCode}</div>
                    <div className="text-xs text-muted">{camera.vendorName || 'Vendor not set'} | Retention: {camera.retentionDays} days</div>
                    <div className="text-xs text-muted">{camera.classroomDisplayName}</div>
                    <div style={{ marginTop: 6, padding: '5px 8px', background: 'var(--bg-secondary)', borderRadius: 6, fontFamily: 'monospace', fontSize: 11, color: 'var(--accent)', wordBreak: 'break-all', maxWidth: 280 }}>
                      {camera.streamReference}
                    </div>
                  </div>
                  <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'flex-end', gap: 8 }}>
                    <span className={`badge ${camera.status === 'ACTIVE' ? 'badge-green' : 'badge-red'}`}>{camera.status}</span>
                    <button className="btn btn-ghost btn-sm" onClick={() => openCameraEditor(camera)}>
                      <Pencil size={12} /> Edit
                    </button>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>

      {modal === 'room' && (
        <Modal title="Add Classroom" onClose={() => setModal(null)}>
          <div className="form-group">
            <label className="form-label">College *</label>
            <select className="form-select" value={roomForm.collegeId} onChange={(event) => setRoomForm((form) => ({ ...form, collegeId: event.target.value }))}>
              <option value="">Select college...</option>
              {colleges.map((college) => <option key={college.id} value={college.id}>{college.name}</option>)}
            </select>
          </div>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Building Name *</label>
              <input className="form-input" value={roomForm.buildingName} onChange={(event) => setRoomForm((form) => ({ ...form, buildingName: event.target.value }))} placeholder="Main Block" />
            </div>
            <div className="form-group">
              <label className="form-label">Floor</label>
              <input className="form-input" value={roomForm.floor} onChange={(event) => setRoomForm((form) => ({ ...form, floor: event.target.value }))} placeholder="2" />
            </div>
          </div>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Room Number *</label>
              <input className="form-input" value={roomForm.roomNumber} onChange={(event) => setRoomForm((form) => ({ ...form, roomNumber: event.target.value }))} placeholder="CSE-201" />
            </div>
            <div className="form-group">
              <label className="form-label">Display Name *</label>
              <input className="form-input" value={roomForm.displayName} onChange={(event) => setRoomForm((form) => ({ ...form, displayName: event.target.value }))} placeholder="CSE Block Room 201" />
            </div>
          </div>
          <div className="modal-footer">
            <button className="btn btn-ghost" onClick={() => setModal(null)}>Cancel</button>
            <button className="btn btn-primary" onClick={saveRoom} disabled={saving}>{saving ? 'Saving...' : 'Create Classroom'}</button>
          </div>
        </Modal>
      )}

      {modal === 'camera' && (
        <Modal title={editingCamera ? 'Edit Camera' : 'Register Camera'} onClose={() => { setModal(null); resetCameraForm() }}>
          <div className="form-group">
            <label className="form-label">Classroom *</label>
            <select className="form-select" value={camForm.classroomId} onChange={(event) => setCamForm((form) => ({ ...form, classroomId: event.target.value }))}>
              <option value="">Select classroom...</option>
              {(collegeFilter ? classrooms.filter((classroom) => classroom.collegeId === collegeFilter) : classrooms).map((classroom) => (
                <option key={classroom.id} value={classroom.id}>{classroom.displayName}</option>
              ))}
            </select>
          </div>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Camera Code *</label>
              <input className="form-input" value={camForm.cameraCode} onChange={(event) => setCamForm((form) => ({ ...form, cameraCode: event.target.value }))} placeholder="CAM-CSE-201-01" />
            </div>
            <div className="form-group">
              <label className="form-label">Vendor</label>
              <input className="form-input" value={camForm.vendorName} onChange={(event) => setCamForm((form) => ({ ...form, vendorName: event.target.value }))} placeholder="Hikvision" />
            </div>
          </div>
          <div className="form-group">
            <label className="form-label">Stream Reference (RTSP URL) *</label>
            <input className="form-input" value={camForm.streamReference} onChange={(event) => setCamForm((form) => ({ ...form, streamReference: event.target.value }))} placeholder="rtsp://192.168.1.100/stream/main" />
          </div>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Retention (days)</label>
              <input type="number" className="form-input" value={camForm.retentionDays} onChange={(event) => setCamForm((form) => ({ ...form, retentionDays: parseInt(event.target.value, 10) || 90 }))} />
            </div>
            <div className="form-group">
              <label className="form-label">Status</label>
              <select className="form-select" value={camForm.status} onChange={(event) => setCamForm((form) => ({ ...form, status: event.target.value }))}>
                <option value="ACTIVE">ACTIVE</option>
                <option value="INACTIVE">INACTIVE</option>
                <option value="MAINTENANCE">MAINTENANCE</option>
              </select>
            </div>
          </div>
          <div className="modal-footer">
            <button className="btn btn-ghost" onClick={() => { setModal(null); resetCameraForm() }}>Cancel</button>
            <button className="btn btn-primary" onClick={saveCamera} disabled={saving}>{saving ? 'Saving...' : editingCamera ? 'Update Camera' : 'Register Camera'}</button>
          </div>
        </Modal>
      )}
    </div>
  )
}
