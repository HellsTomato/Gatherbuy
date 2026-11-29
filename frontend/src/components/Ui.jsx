import { cloneElement, useId } from 'react';
import { AlertCircle, CheckCircle2, LoaderCircle, PackageOpen } from 'lucide-react';
import { Link } from 'react-router-dom';
import { errorText } from '../services/api';

export function PageHeading({ title, children, action }) {
  return (
    <header className="page-heading">
      <div>
        <h1>{title}</h1>
        {children && <p>{children}</p>}
      </div>
      {action}
    </header>
  );
}

export function Loading({ label = 'Загрузка…' }) {
  return (
    <div className="load-state" role="status">
      <LoaderCircle className="spinner" size={22} aria-hidden="true" /> {label}
    </div>
  );
}

export function Empty({ icon: Icon = PackageOpen, title, children, action }) {
  return (
    <div className="empty-state">
      <span className="state-icon"><Icon size={25} aria-hidden="true" /></span>
      <h3>{title}</h3>
      {children && <p>{children}</p>}
      {action}
    </div>
  );
}

export function Notice({ error, children }) {
  if (!error && !children) return null;
  const Icon = error ? AlertCircle : CheckCircle2;
  return (
    <div className={`notice ${error ? 'notice-error' : 'notice-success'}`} role={error ? 'alert' : 'status'}>
      <Icon size={19} aria-hidden="true" />
      <div>{error ? (typeof error === 'string' ? error : errorText(error)) : children}</div>
    </div>
  );
}

export function RequestError({ error, retry }) {
  return (
    <div className="request-error">
      <Notice error={error} />
      {retry && <button className="button button-secondary" onClick={retry}>Повторить запрос</button>}
    </div>
  );
}

export function BackLink({ to, icon: Icon, children }) {
  return <Link className="back-link" to={to}><Icon size={17} aria-hidden="true" /> {children}</Link>;
}

export function Field({ label, hint, children }) {
  const id = useId();
  const control = { id, 'aria-describedby': hint ? `${id}-hint` : undefined };
  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      {typeof children === 'function' ? children(control) : cloneElement(children, control)}
      {hint && <small id={control['aria-describedby']}>{hint}</small>}
    </div>
  );
}
