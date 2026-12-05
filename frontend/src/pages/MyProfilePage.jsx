import { useEffect, useState } from 'react';
import { fetchMyProfile } from '../api/erpApi.js';
import { toApiError } from '../api/http.js';
import Alert from '../components/Alert.jsx';

/** Normal User (student) view: their own admission details. */
export default function MyProfilePage() {
  const [student, setStudent] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchMyProfile()
      .then(setStudent)
      .catch((e) => setError(toApiError(e).message));
  }, []);

  if (error) return <div className="page"><Alert type="error">{error}</Alert></div>;
  if (!student) return <div className="loading">Loading…</div>;

  return (
    <div className="page">
      <div className="page-head">
        <h1>My Profile</h1>
        <p className="muted">Your admission details</p>
      </div>
      <div className="card profile">
        <img src={student.photographUrl} alt="My photograph" className="photo-lg" />
        <div className="profile-body">
          <p className="roll">{student.rollNumber}</p>
          <h2>{student.firstName} {student.lastName || ''}</h2>
          <dl>
            <dt>E-mail</dt><dd>{student.email}</dd>
            <dt>Domain</dt><dd>{student.domainProgram}</dd>
            <dt>Batch</dt><dd>{student.batch}</dd>
            <dt>Expected graduation</dt><dd>{student.graduationYear ?? '—'}</dd>
            <dt>Specialisation</dt><dd>{student.specialisation ?? 'Not yet assigned'}</dd>
            <dt>CGPA</dt><dd>{student.cgpa ?? '—'}</dd>
            <dt>Total credits</dt><dd>{student.totalCredits}</dd>
          </dl>
        </div>
      </div>
    </div>
  );
}
