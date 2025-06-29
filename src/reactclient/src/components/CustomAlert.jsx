import React from 'react';

export default function CustomAlert({ message, onClose }) {
  return (
    <div className="welcome-alert">
      <p>{message}</p>
      <button className="welcome-alert-button" onClick={onClose}>
        OK
      </button>
    </div>
  );
}
