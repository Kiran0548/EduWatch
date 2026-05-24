import { useState, useEffect } from 'react'
import { reportApi } from '../../api/services'
import { BarChart2, TrendingUp, Building2 } from 'lucide-react'
import {
  BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid, Cell
} from 'recharts'

export default function ReviewReports() {
  const [teacherReport, setTeacherReport] = useState([])
  const [collegeReport, setCollegeReport] = useState([])
  const [overview, setOverview] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([
      reportApi.getTeacherReport().catch(() => ({ data: { data: [] } })),
      reportApi.getCollegeReport().catch(() => ({ data: { data: [] } })),
      reportApi.getOverview().catch(() => ({ data: { data: null } })),
    ]).then(([t, c, o]) => {
      setTeacherReport(t.data.data || [])
      setCollegeReport(c.data.data || [])
      setOverview(o.data.data)
    }).finally(() => setLoading(false))
  }, [])

  if (loading) return <div className="page-loader"><div className="spinner" style={{width:36,height:36}}/></div>

  const teacherChartData = teacherReport.slice(0,10).map(t => ({
    name: t.teacherName?.split(' ').slice(0,1).join(' ') || 'Unknown',
    complaints: t.totalComplaints,
    verified: t.verifiedComplaints,
  }))

  const collegeChartData = collegeReport.slice(0,8).map(c => ({
    name: c.collegeName?.slice(0,15) || 'Unknown',
    complaints: c.totalComplaints,
  }))

  return (
    <div>
      <div className="page-header">
        <h1>Reports & Analytics</h1>
        <p>Complaint trends and teacher accountability overview</p>
      </div>
      <div className="page-body">

        {/* Teacher complaints chart */}
        <div className="card" style={{marginBottom:24}}>
          <div style={{display:'flex', alignItems:'center', gap:10, marginBottom:20}}>
            <TrendingUp size={17} style={{color:'var(--accent)'}}/>
            <h2 style={{fontSize:16}}>Top Teachers by Complaint Count</h2>
          </div>
          {teacherChartData.length > 0 ? (
            <ResponsiveContainer width="100%" height={280}>
              <BarChart data={teacherChartData} margin={{left:-20}}>
                <CartesianGrid strokeDasharray="3 3" stroke="var(--border)"/>
                <XAxis dataKey="name" tick={{fill:'var(--text-muted)', fontSize:12}}/>
                <YAxis tick={{fill:'var(--text-muted)', fontSize:12}}/>
                <Tooltip contentStyle={{background:'var(--bg-card)', border:'1px solid var(--border)', borderRadius:8, fontSize:13}}/>
                <Bar dataKey="complaints" fill="var(--accent)" radius={[4,4,0,0]} name="Total"/>
                <Bar dataKey="verified" fill="var(--success)" radius={[4,4,0,0]} name="Verified"/>
              </BarChart>
            </ResponsiveContainer>
          ) : (
            <div className="empty-state"><BarChart2 size={36}/><p>No report data yet</p></div>
          )}
        </div>

        <div className="grid-2" style={{gap:24}}>
          {/* College chart */}
          <div className="card">
            <div style={{display:'flex', alignItems:'center', gap:10, marginBottom:20}}>
              <Building2 size={17} style={{color:'var(--accent)'}}/>
              <h2 style={{fontSize:16}}>Complaints by College</h2>
            </div>
            {collegeChartData.length > 0 ? (
              <ResponsiveContainer width="100%" height={220}>
                <BarChart data={collegeChartData} layout="vertical" margin={{left:0}}>
                  <CartesianGrid strokeDasharray="3 3" stroke="var(--border)"/>
                  <XAxis type="number" tick={{fill:'var(--text-muted)', fontSize:11}}/>
                  <YAxis type="category" dataKey="name" tick={{fill:'var(--text-muted)', fontSize:11}} width={100}/>
                  <Tooltip contentStyle={{background:'var(--bg-card)', border:'1px solid var(--border)', borderRadius:8, fontSize:13}}/>
                  <Bar dataKey="complaints" radius={[0,4,4,0]}>
                    {collegeChartData.map((_, i) => (
                      <Cell key={i} fill={['#4f8ef7','#7c3aed','#06b6d4','#f59e0b','#22c55e','#ef4444','#a78bfa','#94a3b8'][i % 8]}/>
                    ))}
                  </Bar>
                </BarChart>
              </ResponsiveContainer>
            ) : <div className="empty-state"><p>No data</p></div>}
          </div>

          {/* Teacher table */}
          <div className="card">
            <h2 style={{fontSize:16, marginBottom:16}}>Teacher Accountability Table</h2>
            <div className="table-wrap" style={{border:'none'}}>
              <table>
                <thead>
                  <tr>
                    <th>Teacher</th>
                    <th>Total</th>
                    <th>Verified</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {teacherReport.length === 0 ? (
                    <tr><td colSpan={4} style={{textAlign:'center', padding:24, color:'var(--text-muted)'}}>No data</td></tr>
                  ) : teacherReport.map(t => (
                    <tr key={t.teacherId}>
                      <td style={{fontWeight:600}}>{t.teacherName}</td>
                      <td><span className="badge badge-blue">{t.totalComplaints}</span></td>
                      <td><span className="badge badge-green">{t.verifiedComplaints}</span></td>
                      <td><span className="badge badge-red">{t.actionsTaken}</span></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
