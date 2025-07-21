import { useState, useEffect } from 'react';
import '../style/ComposeModal.css';

export default function DraftModal({ draftData, onClose, onSent }) {
  const [subject, setSubject] = useState(draftData?.subject || '');
  const [body, setBody] = useState(draftData?.body || '');
  const [recipients, setRecipients] = useState(''); 
  const [status, setStatus] = useState('');
  const [sent, setSent] = useState(false);
  const token = localStorage.getItem('token');


  useEffect(() => {
    const fetchRecipientEmails = async () => {
      try {
        const emails = [];

        for (const id of draftData?.recipients || []) {
          const res = await fetch(`/api/users/${id}`, {
            headers: { Authorization: `Bearer ${token}` },
          });
          if (res.ok) {
            const data = await res.json();
            emails.push(data.email);
          }
        }

        setRecipients(emails.join(' ')); 
      } catch (err) {
        console.error('Failed to fetch recipient emails:', err);
        setStatus('Failed to load recipients');
      }
    };

    fetchRecipientEmails();
  }, [draftData, token]);

  const handleUpdate = async () => {
    try {
      console.log('📤 Saving draft:', draftData);
      const res = await fetch(`/api/drafts/${draftData._id}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({ subject, body, recipients }),
      });

      if (!res.ok) {
        // try to read a structured error response
        let err;
        try {
          err = await res.json();
        } catch {
          // if parsing fails, fall back to generic
        }

        if (err?.code === 'RECIPIENT_NOT_FOUND') {
          setStatus('One or more recipients do not exist');
        } else {
          setStatus('Failed to save draft');
        }
        return;
      }

      setStatus('Changes saved');
    } catch (err) {
      console.error(err);
      setStatus('Failed to save draft');
    }
  };

  
   const handleSendDraft = async () => {
    try {
      // ensure the latest edits have been persisted
      console.log('📤 Sending draft:', draftData);
      const upd = await fetch(`/api/drafts/${draftData._id}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({ subject, body, recipients }),
      });
      if (!upd.ok) throw new Error('Failed to save edits before sending');

      const res = await fetch(`/api/drafts/${draftData._id}/send`, {
        method: 'PUT',
        headers: { Authorization: `Bearer ${token}` },
      });
      if (!res.ok) throw new Error('Failed to send draft');

      setStatus('Message sent');
      setTimeout(() => {
        onSent?.();
        onClose();
      }, 1000);
    } catch (err) {
      console.error(err);
      setStatus(err.message.includes('send') ? 'Failed to send draft' : 'Failed to save draft');
    }
  };

  return (
    <div className="label-modal">
      <div className="label-modal-content">
        <div className="modal-header">
          <span className="header-title">Edit Draft</span>
          <span className="close-icon" onClick={onClose}>✕</span>
        </div>

        <input
          type="text"
          placeholder="To"
          value={recipients}
          onChange={(e) => setRecipients(e.target.value)}
        />
        <input
          type="text"
          placeholder="Subject"
          value={subject}
          onChange={(e) => setSubject(e.target.value)}
        />
        <textarea
          placeholder="Body"
          rows="6"
          value={body}
          onChange={(e) => setBody(e.target.value)}
        />

        <div className="actions-box">
          <button
            type="button"
            className={`send-btn ${sent ? 'active' : ''}`}
            onClick={async (e) => {
              e.preventDefault();
              await handleSendDraft();
            }}
          >
            <span className="btnText">{sent ? 'Sent' : 'Send'}</span>
          </button>

          <button className="secondary-btn" onClick={handleUpdate}>
            <span className="btnText">Save Changes</span>
          </button>
        </div>

        {status && <p className="from-details">{status}</p>}
      </div>
    </div>
  );
}
