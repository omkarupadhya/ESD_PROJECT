import { Link } from 'react-router-dom';

export default function NotFoundPage() {
  return (
    <div className="card narrow">
      <h2>Page not found</h2>
      <p className="muted">The page you are looking for does not exist.</p>
      <Link to="/">Go to home</Link>
    </div>
  );
}
