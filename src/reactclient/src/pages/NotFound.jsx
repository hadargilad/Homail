import React from 'react';
import { useNavigate } from 'react-router-dom';
import '../style/NotFoundPage.css';

export default function NotFoundPage() {
  const navigate = useNavigate();

  return (
    <div className="not-found-container">
      <img src="/HOMAIL_logo.png" alt="Homail Logo" className="logo-image" />
      <h1 className="error-code">404</h1>
      <p className="error-message">Oops, this is not the web page you are looking for.</p>
      <button className="home-button" onClick={() => navigate('/')}>Go Home</button>
    </div>
  );
}
