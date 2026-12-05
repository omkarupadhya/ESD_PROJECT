import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { fetchStudents } from '../api/erpApi.js';
import { toApiError } from '../api/http.js';
import Alert from '../components/Alert.jsx';

export default function StudentListPage() {
  const [students, setStudents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [query, setQuery] = useState('');

  useEffect(() => {
    fetchStudents()
      .then(setStudents)
      .catch((e) => setError(toApiError(e).message))
      .finally(() => setLoading(false));
  }, []);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return students;
    return students.filter((s) =>
      [s.rollNumber, s.firstName, s.lastName, s.email, s.domainProgram]
        .filter(Boolean)
        .some((v) => v.toLowerCase().includes(q))
    );
  }, [students, query]);

  return (
    <div className="page">
      <div className="page-head row">
        <div>
          <h1>Admitted Students</h1>
          <p className="muted">{students.length} student(s)</p>
        </div>
        <Link to="/admin/admission" className="btn btn-primary">+ Admit Student</Link>
      </div>

      <Alert type="error">{error}</Alert>

      <div className="card">
        <input className="search" placeholder="Search by roll number, name, e-mail or domain…"
               value={query} onChange={(e) => setQuery(e.target.value)} />
        {loading ? (
          <p className="muted">Loading…</p>
        ) : filtered.length === 0 ? (
          <p className="muted empty">No students found.</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Photo</th><th>Roll number</th><th>Name</th><th>E-mail</th>
                  <th>Domain</th><th>Batch</th><th>Graduation</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((s) => (
                  <tr key={s.studentId}>
                    <td><img src={s.photographUrl} alt="" className="photo-xs" loading="lazy" /></td>
                    <td><span className="roll-inline">{s.rollNumber}</span></td>
                    <td>{s.firstName} {s.lastName || ''}</td>
                    <td>{s.email}</td>
                    <td>{s.domainProgram}</td>
                    <td>{s.batch}</td>
                    <td>{s.graduationYear ?? '—'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
