import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { admitStudent, fetchDomains, fetchNextRollNumber } from '../api/erpApi.js';
import { toApiError } from '../api/http.js';
import Alert from '../components/Alert.jsx';

const EMPTY_FORM = { firstName: '', lastName: '', email: '', domainId: '' };
const NAME_PATTERN = /^[\p{L} .'-]+$/u;
const EMAIL_PATTERN = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;
const MAX_PHOTO_BYTES = 2 * 1024 * 1024;
const ALLOWED_TYPES = ['image/jpeg', 'image/png'];

/** Same rules as the backend (backend re-checks everything). */
function validate(form, photo) {
  const errors = {};
  const first = form.firstName.trim();
  const last = form.lastName.trim();
  const email = form.email.trim();

  if (!first) errors.firstName = 'First name is required';
  else if (first.length > 50) errors.firstName = 'First name must be at most 50 characters';
  else if (!NAME_PATTERN.test(first)) errors.firstName = "First name may contain only letters, spaces, . ' and -";

  if (last.length > 50) errors.lastName = 'Last name must be at most 50 characters';
  else if (last && !NAME_PATTERN.test(last)) errors.lastName = "Last name may contain only letters, spaces, . ' and -";

  if (!email) errors.email = 'Email is required';
  else if (email.length > 100 || !EMAIL_PATTERN.test(email)) errors.email = 'Email is not valid';

  if (!form.domainId) errors.domainId = 'Domain is required';

  if (!photo) errors.photo = 'Photograph is required';
  else if (!ALLOWED_TYPES.includes(photo.type)) errors.photo = 'Photograph must be a JPEG or PNG image';
  else if (photo.size > MAX_PHOTO_BYTES) errors.photo = 'Photograph must be at most 2 MB';

  return errors;
}

export default function AdmissionPage() {
  const [domains, setDomains] = useState([]);
  const [domainsError, setDomainsError] = useState('');
  const [form, setForm] = useState(EMPTY_FORM);
  const [photo, setPhoto] = useState(null);
  const [photoPreview, setPhotoPreview] = useState('');
  const [rollPreview, setRollPreview] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [admitted, setAdmitted] = useState(null);
  const fileInput = useRef(null);

  const loadDomains = () =>
    fetchDomains()
      .then((d) => { setDomains(d); setDomainsError(''); })
      .catch((e) => setDomainsError(toApiError(e).message));

  useEffect(() => { loadDomains(); }, []);

  // Free the preview URL of the old photo.
  useEffect(() => () => { if (photoPreview) URL.revokeObjectURL(photoPreview); }, [photoPreview]);

  // Show which roll number the selected domain will produce.
  useEffect(() => {
    setRollPreview('');
    if (!form.domainId) return;
    let cancelled = false;
    fetchNextRollNumber(form.domainId)
      .then((r) => { if (!cancelled) setRollPreview(r.nextRollNumber); })
      .catch(() => { if (!cancelled) setRollPreview(''); });
    return () => { cancelled = true; };
  }, [form.domainId]);

  const onChange = (e) => {
    const { name, value } = e.target;
    setForm((f) => ({ ...f, [name]: value }));
    setFieldErrors((fe) => ({ ...fe, [name]: undefined }));
  };

  const onPhotoChange = (e) => {
    const file = e.target.files?.[0] || null;
    setPhoto(file);
    setPhotoPreview(file && ALLOWED_TYPES.includes(file.type) ? URL.createObjectURL(file) : '');
    setFieldErrors((fe) => ({ ...fe, photo: undefined }));
  };

  const resetForm = () => {
    setForm(EMPTY_FORM);
    setPhoto(null);
    setPhotoPreview('');
    setFieldErrors({});
    if (fileInput.current) fileInput.current.value = '';
  };

  const onSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setAdmitted(null);

    const errors = validate(form, photo);
    setFieldErrors(errors);
    if (Object.keys(errors).length > 0) {
      setError('Please correct the highlighted fields.');
      return;
    }

    setSubmitting(true);
    try {
      const student = await admitStudent({
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim(),
        email: form.email.trim(),
        domainId: form.domainId,
        photo,
      });
      setAdmitted(student);
      resetForm();
      loadDomains(); // seats changed
    } catch (err) {
      const apiError = toApiError(err);
      setError(apiError.message);
      setFieldErrors(apiError.fieldErrors);
      loadDomains();
    } finally {
      setSubmitting(false);
    }
  };

  const selectedDomain = domains.find((d) => String(d.domainId) === String(form.domainId));

  return (
    <div className="page">
      <div className="page-head">
        <h1>Student Admission</h1>
        <p className="muted">Enter the student's details. A unique roll number is assigned from the selected domain.</p>
      </div>

      {admitted && (
        <div className="card success-card">
          <img src={admitted.photographUrl} alt="Student" className="photo-lg" />
          <div>
            <p className="success-title">✅ Student admitted successfully</p>
            <p className="roll">{admitted.rollNumber}</p>
            <p>{admitted.firstName} {admitted.lastName || ''} · {admitted.email}</p>
            <p className="muted">{admitted.domainProgram} ({admitted.batch}) · Expected graduation {admitted.graduationYear}</p>
            <Link to="/admin/students">View all admitted students →</Link>
          </div>
        </div>
      )}

      <form className="card form" onSubmit={onSubmit} noValidate>
        <Alert type="error">{error}</Alert>
        <Alert type="error">{domainsError && `Could not load domains: ${domainsError}`}</Alert>

        <div className="grid-2">
          <Field label="First name *" error={fieldErrors.firstName}>
            <input name="firstName" value={form.firstName} onChange={onChange} maxLength={50} autoComplete="off" />
          </Field>
          <Field label="Last name" error={fieldErrors.lastName}>
            <input name="lastName" value={form.lastName} onChange={onChange} maxLength={50} autoComplete="off" />
          </Field>
        </div>

        <Field label="Email (Google account the student will log in with) *" error={fieldErrors.email}>
          <input name="email" type="email" value={form.email} onChange={onChange} maxLength={100} autoComplete="off"
                 placeholder="student@gmail.com" />
        </Field>

        <Field label="Domain *" error={fieldErrors.domainId}>
          <select name="domainId" value={form.domainId} onChange={onChange}>
            <option value="">— Select a domain —</option>
            {domains.map((d) => (
              <option key={d.domainId} value={d.domainId} disabled={d.seatsAvailable === 0}>
                {d.program} ({d.batch}) — {d.seatsAvailable === 0 ? 'FULL' : `${d.seatsAvailable} of ${d.capacity} seats left`}
              </option>
            ))}
          </select>
        </Field>

        {selectedDomain && (
          <div className="info-box">
            <div><span className="muted">Qualification required:</span> {selectedDomain.qualification || '—'}</div>
            <div>
              <span className="muted">Roll number to be assigned:</span>{' '}
              <strong className="roll-inline">{rollPreview || '…'}</strong>
              <span className="muted small"> (final number is confirmed on submit)</span>
            </div>
          </div>
        )}

        <Field label="Photograph * (JPEG or PNG, max 2 MB)" error={fieldErrors.photo}>
          <div className="photo-row">
            <input ref={fileInput} type="file" accept="image/jpeg,image/png" onChange={onPhotoChange} />
            {photoPreview && <img src={photoPreview} alt="Preview" className="photo-sm" />}
          </div>
        </Field>

        <div className="actions">
          <button type="button" className="btn btn-light" onClick={resetForm} disabled={submitting}>Clear</button>
          <button type="submit" className="btn btn-primary" disabled={submitting}>
            {submitting ? 'Admitting…' : 'Admit Student'}
          </button>
        </div>
      </form>
    </div>
  );
}

function Field({ label, error, children }) {
  return (
    <label className={`field ${error ? 'has-error' : ''}`}>
      <span className="field-label">{label}</span>
      {children}
      {error && <span className="field-error">{error}</span>}
    </label>
  );
}
