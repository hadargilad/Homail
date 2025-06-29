import React, { useState } from 'react';
import '../style/LabelSidebar.css';


const FIXED_LABEL_IDS = {
  inbox: 1,
  starred: 2,
  "for further treatment": 3,
  important: 4,
  sent: 5,
  drafts: 6,
  trash: 7,
  spam: 8,
};

const LABEL_ICONS = {
  inbox:     <i className="bi bi-inbox label-icon" />,
  starred:   <i className="bi bi-star  label-icon" />,
  "for further treatment":   <i className="bi bi-clock label-icon" />,
  important: <i className="bi bi-bookmark label-icon" />,
  sent:      <i className="bi bi-send  label-icon" />,
  drafts:    <i className="bi bi-pencil-square label-icon" />,
  trash:     <i className="bi bi-trash label-icon" />,
  spam:      <i className="bi bi-exclamation-triangle label-icon" />,
};


export default function LabelSidebar({ onLabelSelect, activeLabel, labels, setLabels, onComposeClick }) {
  const [addingLabel, setAddingLabel] = useState(false);
  const [newLabelName, setNewLabelName] = useState('');
  const token = localStorage.getItem('token');

  const handleAddLabel = async () => {
    const trimmed = newLabelName.trim();
    if (!trimmed) return;

    try {
      const res = await fetch('/api/labels', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`,
        },
        body: JSON.stringify({ name: trimmed }),
      });
      if (!res.ok) throw new Error('Failed to add label');
      const addedLabel = await res.json();

      setLabels(prev => [...prev, addedLabel]);
      setNewLabelName('');
      setAddingLabel(false);
    } catch (err) {
      console.error(err);
      alert('Failed to add label');
    }
  };

  const onNewLabelKeyDown = (e) => {
    if (e.key === 'Enter') {
      e.preventDefault();
      handleAddLabel();
    } else if (e.key === 'Escape') {
      setAddingLabel(false);
      setNewLabelName('');
    }
  };

  return (
    <div className="label-bar">
      <h2 className="label-bar-title">
        <img src="/HOMAIL_logo.png" className="logo-icon"/>
          HOMAIL
      </h2>
      <button
        className="btn btn-block btn-primary new-message-btn"
        onClick={onComposeClick}
      >
         <i className="bi bi-envelope-plus icon-inline label-icon" />
        Compose mail
      </button>
      <ul className="label-list nav nav-pills nav-stacked">
        {labels.map(label => {
          const icon = LABEL_ICONS[label.name.toLowerCase()] || <i className="bi bi-bookmark label-icon" />;
          return (
            <li key={label.id}>
              <a
                href="#"
                className={`label-link ${activeLabel === label.name ? 'active' : ''}`}
                onClick={(e) => {
                  e.preventDefault();
                  onLabelSelect(label.name);
                }}
              >
                <span className="label-icon">{icon}</span>
                {label.name} {label.count ? `(${label.count})` : ''}
              </a>
            </li>
          );
        })}
        <li>
          {!addingLabel ? (
            <a
              href="#"
              className="add-label-link label-link"
              onClick={(e) => {
                e.preventDefault();
                setAddingLabel(true);
              }}
            >
              <span className="label-icon">
                <i className="bi bi-bookmark-plus label-icon" />
              </span>
              Add Label
            </a>
          ) : (
            <input
              type="text"
              autoFocus
              className="new-label-input"
              placeholder="New label name"
              value={newLabelName}
              onChange={e => setNewLabelName(e.target.value)}
              onKeyDown={onNewLabelKeyDown}
              onBlur={() => {
                setAddingLabel(false);
                setNewLabelName('');
              }}
            />
          )}
        </li>
      </ul>
      <button
        className="logout-btn"
        onClick={async () => {
          await fetch('/api/tokens/logout', {
            method: 'POST',
            credentials: 'include'
          });
          localStorage.removeItem('token');
          window.location.href = "/";
        }}
      >
      <div className="logout-sign"><svg viewBox="0 0 512 512"><path d="M377.9 105.9L500.7 228.7c7.2 7.2 11.3 17.1 11.3 27.3s-4.1 20.1-11.3 27.3L377.9 406.1c-6.4 6.4-15 9.9-24 9.9c-18.7 0-33.9-15.2-33.9-33.9l0-62.1-128 0c-17.7 0-32-14.3-32-32l0-64c0-17.7 14.3-32 32-32l128 0 0-62.1c0-18.7 15.2-33.9 33.9-33.9c9 0 17.6 3.6 24 9.9zM160 96L96 96c-17.7 0-32 14.3-32 32l0 256c0 17.7 14.3 32 32 32l64 0c17.7 0 32 14.3 32 32s-14.3 32-32 32l-64 0c-53 0-96-43-96-96L0 128C0 75 43 32 96 32l64 0c17.7 0 32 14.3 32 32s-14.3 32-32 32z"></path></svg></div>
        
        <div className="logout-text">Logout</div>
      </button>


    </div>
  );
}
