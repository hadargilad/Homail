import { useState } from 'react';
import '../style/ComposeModal.css';

export default function ComposeModal({ onClose, onSent, replyData }) {
  const token = localStorage.getItem('token');

  const isForward = replyData?.subject?.startsWith('FW:');
  const isReply = replyData && !isForward;

  const [recipients, setRecipients] = useState(
    isForward
      ? ''
      : isReply
        ? replyData.from 
        : ''
  );

  const [subject, setSubject] = useState(
    isForward ? replyData.subject : isReply ? `Re: ${replyData.subject}` : ''
  );

  const [body, setBody] = useState(
    isForward
      ? `\n\n---------- Forwarded message ----------\nFrom: ${replyData.from}\nSubject: ${replyData.subject}\n\n${replyData.body}`
      : isReply
      ? `\n\n--- Original Message ---\n${replyData.body}`
      : ''
  );

  const [status, setStatus] = useState('');
  const [sent, setSent] = useState(false);

  const handleSend = async (saveAsDraft = false) => {
    if (!subject.trim()) {
      setStatus('Subject is required');
      return;
    }

    try {
      const res = await fetch('/api/mails', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({ recipient: recipients, subject, body, saveAsDraft }),
      });

      if (!res.ok) {
        let err;
        try { err = await res.json(); } catch {}
        if (err?.code === 'RECIPIENT_NOT_FOUND') {
          setStatus('One or more recipients do not exist');
        } else {
          setStatus('Failed to send message');
        }
        return;
      }

      setStatus(saveAsDraft ? 'Saved as draft' : 'Message sent');
      setSent(true);
      setTimeout(() => {
        onSent?.();
        onClose();
      }, 1500);
    } catch (err) {
      setStatus('Failed to send message');
    }
  };

  return (
    <div className="label-modal">
      <div className="label-modal-content">
        <div className="modal-header">
          <span className="header-title">New Message</span>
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
              await handleSend(false);
            }}
          >
            <span className="btnText">{sent ? 'Sent' : 'Send'}</span>
          </button>

          <button className="secondary-btn" onClick={() => handleSend(true)}>
            <span className="btnText">Save as Draft</span>
          </button>
        </div>

        {status && <p className="from-details">{status}</p>}
      </div>
    </div>
  );
}
