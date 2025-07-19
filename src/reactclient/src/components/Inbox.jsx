import React, { useState, useEffect } from 'react';
import { FullRecipientDisplay, ShortRecipientDisplay } from './RecipientDisplay.jsx';
import CustomAlert from './CustomAlert';
import BulkLabelSelector from './BulkLabelSelector';
import BulkLabelRemover from './BulkLabelRemover';


function UserProfilePic({ userId, senderName, size = 40 }) {
  const [profileUrl, setProfileUrl] = useState(null);

  useEffect(() => {
    if (!userId) return;
    const token = localStorage.getItem('token');

    fetch(`/api/users/${userId}`, {
      headers: { Authorization: `Bearer ${token}` },
    })
      .then((res) => res.json())
      .then((data) => setProfileUrl(data.profilePicUrl))
      .catch(() => setProfileUrl(null));
  }, [userId]);

  return profileUrl ? (
    <img src={profileUrl} alt="Profile" className="profile-pic-img" style={{ width: size, height: size }} />
  ) : (
    <div className="profile-pic-placeholder" style={{ width: size, height: size, fontSize: size * 0.4 }}>
      {(senderName || '?').charAt(0).toUpperCase()}
    </div>
  );
}

export default function Inbox({ messages = [], title = '', userId, onEditDraft, onReply, labels = [], currentSidebarLabel, refreshMessages }) {
  const [starredEmailes, setMarkedStarredEmails] = useState(new Set());
  const [importantEmails, setMarkedImportantEmails] = useState(new Set());
  const [openedEmail, setOpenedEmail] = useState(null);
  const [showLabelModal, setShowLabelModal] = useState(false);
  const [showBulkLabelModal, setShowBulkLabelModal] = useState(false);
  const [selectedMessages, setSelectedMessages] = useState(new Set());
  const [currentPage, setCurrentPage] = useState(0);
  const [alertMessage, setAlertMessage] = useState(null);
  const [showLabelRemover, setShowLabelRemover] = useState(false);
  const [senderInfo, setSenderInfo] = useState(null);


  const messagesPerPage = 50;

  const token = localStorage.getItem('token');

  useEffect(() => {
    setOpenedEmail(null);
    setSelectedMessages(new Set());
    setCurrentPage(0);
  }, [messages]);

  useEffect(() => {
    if (!openedEmail?.sender) return;

    const token = localStorage.getItem('token');

    fetch(`/api/users/${openedEmail.sender}`, {
      headers: { Authorization: `Bearer ${token}` },
    })
      .then((res) => res.json())
      .then((data) => setSenderInfo(data))
      .catch((err) => {
        console.error('Failed to fetch sender info', err);
        setSenderInfo(null);
      });
  }, [openedEmail]);


  useEffect(() => {
    if (showBulkLabelModal) {
      setShowBulkLabelModal(false);
      setSelectedMessages(new Set());
    }
  }, [currentSidebarLabel]);

  const paginatedMessages = messages.slice(
    currentPage * messagesPerPage,
    (currentPage + 1) * messagesPerPage
  );

  const toggleMessageSelection = (messageId) => {
    setSelectedMessages((prev) => {
      const newSet = new Set(prev);
      newSet.has(messageId) ? newSet.delete(messageId) : newSet.add(messageId);
      return newSet;
    });
  };

  const toggleLabel = async (mailId, labelId, hasLabel) => {
    const method = hasLabel ? 'DELETE' : 'POST';
    try {
      await fetch(`/api/mails/${mailId}/labels`, {
        method,
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({ labelId }),
      });


      const labelObj = labels.find((lbl) => lbl._id === labelId);
      const labelName = labelObj?.name?.toLowerCase();

      if (labelName === 'important') {
        setMarkedImportantEmails((prev) => {
          const upd = new Set(prev);
          hasLabel ? upd.delete(mailId) : upd.add(mailId);
          return upd;
        });
      } else if (labelName === 'starred') {
        setMarkedStarredEmails((prev) => {
          const upd = new Set(prev);
          hasLabel ? upd.delete(mailId) : upd.add(mailId);
          return upd;
        });
      }

      if (openedEmail?._id === mailId) {
        const newLabels = new Set(openedEmail.labels?.[userId] || []);
        hasLabel ? newLabels.delete(labelId) : newLabels.add(labelId);
        setOpenedEmail((prev) => ({
          ...prev,
          labels: { ...prev.labels, [userId]: [...newLabels] },
        }));
      }
    } catch (err) {
      console.error('Failed to toggle label:', err);
      setAlertMessage('Error updating label');
    }

    await refreshMessages?.();
  };

  const getMailLabels = async (mailId) => {
    try {
      const res = await fetch(`/api/mails/${mailId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      const data = await res.json();
      return data.labels?.[userId] || [];
    } catch (err) {
      console.error('Failed to fetch mail labels:', err);
      return [];
    }
  };


  const assignLabelToSelected = async (labelId) => {
    if (selectedMessages.size === 0) {
      setAlertMessage('No emails selected');
      return;
    }

    const labelObj = labels.find((lbl) => lbl._id === labelId);
    const labelName = labelObj?.name || 'selected label';

    for (const mailId of selectedMessages) {
      try {
        const res = await fetch(`/api/mails/${mailId}`, {
          headers: { Authorization: `Bearer ${token}` },
        });
        const data = await res.json();
        const currentLabels = data.labels?.[userId] || [];

        for (const existingLabel of currentLabels) {
          if (existingLabel !== labelId) {
            await toggleLabel(mailId, existingLabel, true);
          }
        }

        const inboxLabelId = getLabelIdByName('inbox');

        if (currentLabels.includes(inboxLabelId) && labelId !== inboxLabelId) {
          await toggleLabel(mailId, inboxLabelId, true);
        }
        if (!currentLabels.includes(labelId)) {
          await toggleLabel(mailId, labelId, false);
        }
      } catch (err) {
        console.error(`Failed to move mail ${mailId} to label ${labelId}:`, err);
      }
    }



    setSelectedMessages(new Set());
    setAlertMessage(`Selected emails moved to label "${labelName}"`);
    await refreshMessages?.();
  };

  const getLabelIdByName = (name) => {
    const label = labels.find(l => l.name?.toLowerCase() === name.toLowerCase());
    return label?._id;
  };

  const handleForward = (email) => {
    const forwardSubject = `FW: ${email.subject}`;
    onReply?.({
      subject: forwardSubject,
      body: email.body,
      from: senderInfo
        ? `${senderInfo.firstName} ${senderInfo.lastName} <${senderInfo.email}>`
        : '(Unknown Sender) <no-email@homail.com>'
    });
  };

  return (
    <div className="inbox-container">
      {alertMessage && (
        <div className="welcome-alert-overlay">
          <CustomAlert message={alertMessage} onClose={() => setAlertMessage(null)} />
        </div>
      )}

      {openedEmail ? (
        <div className="opened-email">
          <div className="email-header">
            <button onClick={() => setOpenedEmail(null)} className="back-button">← Back</button>
            <div className="email-actions">
              <span className="email-timestamp" title={new Date(openedEmail.createdAt).toLocaleString()}>
                {new Date(openedEmail.createdAt).toLocaleString('en-GB', {
                  hour: '2-digit', minute: '2-digit', day: 'numeric', month: 'numeric', year: 'numeric'
                })}
              </span>
              <i className="bi bi-bookmark-dash label-icon" title="Remove label" onClick={() => {
                setSelectedMessages(new Set([openedEmail._id]));
                setShowLabelRemover(true);
              }}
              />
              <i className="bi bi-bookmark-plus label-icon" onClick={() => { setSelectedMessages(new Set([openedEmail._id])); setShowBulkLabelModal(true) }} title="Assign label" />
              <i className="bi bi-arrow-return-right label-icon" strokeWidth={1.5} onClick={() => handleForward(openedEmail)} title="Forward" />
              <i className="bi bi-reply label-icon" onClick={() => onReply?.({
                from: senderInfo
                  ? `${senderInfo.firstName} ${senderInfo.lastName} <${senderInfo.email}>`
                  : '(Unknown Sender) <no-email@homail.com>', subject: openedEmail.subject, body: openedEmail.body
              })} title="Reply" />

            </div>
          </div>

          <div className="email-title-row">
            <UserProfilePic userId={openedEmail.sender} senderName={openedEmail.senderName} size={40} />
            <h3 className="email-subject-title">{openedEmail.subject || '(No Subject)'}</h3>
          </div>
          <p className="email-from-text">
            <strong>{openedEmail.sender === userId ? 'To:' : 'From:'}</strong>{' '}
            {openedEmail.sender === userId ? (
              <span className="from-details">
                <FullRecipientDisplay recipients={openedEmail.recipients} token={token} />
              </span>
            ) : (
              <span className="from-details">
                {senderInfo
                  ? `${senderInfo.firstName} ${senderInfo.lastName} <${senderInfo.email}>`
                  : '(Unknown Sender) <no-email@homail.com>'
                }
              </span>
            )}
          </p>

          <div className="email-body-text">{openedEmail.body || '(No Content)'}</div>

          {showBulkLabelModal && (
            <BulkLabelSelector
              labels={labels}
              userId={userId}
              selectedMessages={selectedMessages}
              messages={messages}
              onToggleLabel={async (mailId, labelId, hasLabel) => {
                await toggleLabel(mailId, labelId, hasLabel);
              }}
              refreshMessages={refreshMessages}
              onClose={() => setShowBulkLabelModal(false)}
              setAlertMessage={setAlertMessage}

            />
          )}
          {showLabelRemover && (
            <BulkLabelRemover
              labels={labels}
              userId={userId}
              selectedMessages={selectedMessages}
              getMailLabels={getMailLabels}
              onToggleLabel={async (mailId, labelId, hasLabel) => {
                await toggleLabel(mailId, labelId, hasLabel);
              }}
              refreshMessages={refreshMessages}
              onClose={() => setShowLabelRemover(false)}
              setAlertMessage={setAlertMessage}
            />
          )}

        </div>
      ) : (
        <>
          <div className="bulk-action-bar">
            <div className="pagination-controls" >
              <i className="bi bi-chevron-left"
                style={{
                  cursor: currentPage === 0 ? 'not-allowed' : 'pointer',
                  opacity: currentPage === 0 ? 0.3 : 1,
                }}
                onClick={() => currentPage > 0 && setCurrentPage(currentPage - 1)}
              />
              <span style={{ fontWeight: 400 }}>{`page ${currentPage + 1}`}</span>
              <i className="bi bi-chevron-right"
                style={{
                  cursor: (currentPage + 1) * messagesPerPage >= messages.length ? 'not-allowed' : 'pointer',
                  opacity: (currentPage + 1) * messagesPerPage >= messages.length ? 0.3 : 1,
                }}
                onClick={() => {
                  if ((currentPage + 1) * messagesPerPage < messages.length) setCurrentPage(currentPage + 1);
                }}
              />
            </div>
            <div className="bulk-icons">
              <i className="bi bi-trash label-icon"
                onClick={() => assignLabelToSelected(getLabelIdByName('trash'))}
                title="Move to Trash"
              />
              <i className="bi bi-exclamation-triangle label-icon"
                onClick={() => assignLabelToSelected(getLabelIdByName('spam'))}
                title="Mark as spam"
              />


              <i
                className="bi bi-bookmark-dash label-icon"
                onClick={() => {
                  if (selectedMessages.size === 0) {
                    setAlertMessage('No emails selected');
                    return;
                  }
                  setShowLabelRemover(true);
                }}
                title="Remove label"
              />

              <i className="bi bi-bookmark-plus label-icon"
                onClick={() => {
                  if (selectedMessages.size === 0) {
                    setAlertMessage('No emails selected');
                    return;
                  }
                  setShowBulkLabelModal(true);
                }}
                title="Assign label"
              />
            </div>

          </div>

          <ul className="message-list">
            {paginatedMessages.map((msg) => {
              const isImportant = importantEmails.has(msg._id);
              const isStarred = starredEmailes.has(msg._id);
              const isSelected = selectedMessages.has(msg._id);
              const draftLabelId = getLabelIdByName('drafts');
              const isDraft = (msg.labels?.[userId] || []).includes(draftLabelId);
              return (
                <li key={msg._id} className="message-item message-row" onClick={() => {
                  const updated = msg.labels?.[userId] || [];
                  setOpenedEmail({ ...msg, labels: { [userId]: updated } });
                }}>
                  <div className="message-content-wrapper">
                    <div className="message-icons-wrapper" onClick={(e) => e.stopPropagation()}>
                      {isSelected ? (
                        <i className="bi bi-check-square icon-select" onClick={() => toggleMessageSelection(msg._id)} />
                      ) : (
                        <i className="bi bi-square icon-select" onClick={() => toggleMessageSelection(msg._id)} />
                      )}
                      <i className={`bi ${isStarred ? 'bi-star-fill icon-star important' : 'bi-star icon-star'}`} onClick={() => toggleLabel(msg._id, getLabelIdByName('starred'), isStarred)} />
                      <i className={`bi ${isImportant ? 'bi-bookmark-fill icon-label-important marked' : 'bi-bookmark icon-label-important'}`} onClick={() => toggleLabel(msg._id, getLabelIdByName('important'), isImportant)} />
                      {isDraft && (
                        <span className="draft-indicator" onClick={() => onEditDraft?.(msg)} title="Edit Draft">
                          <i className="bi bi-pencil draft-icon" style={{ color: '#e32400' }} />
                          <span className="draft-label-text">Draft</span>
                        </span>
                      )}
                    </div>
                    <UserProfilePic userId={msg.sender} senderName={msg.senderName} size={30} />
                    <span className="message-sender sender-text">
                      {msg.sender === userId ? (
                        <>
                          <strong>To:</strong> <ShortRecipientDisplay recipients={msg.recipients} token={token} />
                        </>
                      ) : (
                        msg.senderName || '(Unknown Sender)'
                      )}
                    </span>
                    <span className="message-subject subject-text">
                      {(msg.subject?.length > 15 ? msg.subject.slice(0, 15) + '…' : msg.subject) || '(No Subject)'}
                    </span>
                    <span className="message-body-preview body-preview-text">
                      {msg.body && msg.body.length > 110 ? msg.body.slice(0, 110) + '...' : msg.body}
                    </span>
                  </div>
                </li>
              );
            })}
          </ul>
          {showBulkLabelModal && (
            <BulkLabelSelector
              labels={labels}
              userId={userId}
              selectedMessages={selectedMessages}
              onToggleLabel={async (mailId, labelId, hasLabel) => {
                await toggleLabel(mailId, labelId, hasLabel);
              }}
              onClose={() => setShowBulkLabelModal(false)}
              setAlertMessage={setAlertMessage}
              messages={messages}
              refreshMessages={refreshMessages}

            />
          )}
          {showLabelRemover && (
            <BulkLabelRemover
              labels={labels}
              userId={userId}
              selectedMessages={selectedMessages}
              getMailLabels={getMailLabels}
              onToggleLabel={async (mailId, labelId, hasLabel) => {
                await toggleLabel(mailId, labelId, hasLabel);
              }}
              refreshMessages={refreshMessages}
              onClose={() => setShowLabelRemover(false)}
              setAlertMessage={setAlertMessage}
            />
          )}


        </>
      )}
    </div>
  );
}
