import axios from 'axios';

/**
 * One axios instance for the whole app.
 * - Relative base URL "/api" -> Vite proxy -> Spring Boot (same origin, so cookies are sent).
 * - axios automatically copies the XSRF-TOKEN cookie into the X-XSRF-TOKEN header
 *   on same-origin requests, which satisfies Spring Security's CSRF check.
 */
const http = axios.create({
  baseURL: '/api',
  withCredentials: true,
  xsrfCookieName: 'XSRF-TOKEN',
  xsrfHeaderName: 'X-XSRF-TOKEN',
});

/** Turns any axios error into { status, message, fieldErrors } for the UI. */
export function toApiError(error) {
  if (error?.response) {
    const data = error.response.data || {};
    return {
      status: error.response.status,
      message: data.message || `Request failed (HTTP ${error.response.status})`,
      fieldErrors: data.fieldErrors || {},
    };
  }
  return {
    status: 0,
    message: 'Cannot reach the server. Is the backend running?',
    fieldErrors: {},
  };
}

export default http;
