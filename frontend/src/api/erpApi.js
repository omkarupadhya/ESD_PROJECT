import http from './http.js';

// ---------- auth ----------
export const fetchCurrentUser = () => http.get('/auth/me').then((r) => r.data);
export const logout = () => http.post('/auth/logout');
export const GOOGLE_LOGIN_URL = '/oauth2/authorization/google';

// ---------- domains ----------
export const fetchDomains = () => http.get('/domains').then((r) => r.data);
export const fetchNextRollNumber = (domainId) =>
  http.get(`/domains/${domainId}/next-roll-number`).then((r) => r.data);

// ---------- students ----------
/** Sends the admission form + photograph as multipart/form-data. */
export const admitStudent = ({ firstName, lastName, email, domainId, photo }) => {
  const form = new FormData();
  form.append('firstName', firstName);
  form.append('lastName', lastName);
  form.append('email', email);
  form.append('domainId', domainId);
  if (photo) form.append('photo', photo);
  return http.post('/students', form).then((r) => r.data);
};

export const fetchStudents = () => http.get('/students').then((r) => r.data);
export const fetchMyProfile = () => http.get('/students/me').then((r) => r.data);
