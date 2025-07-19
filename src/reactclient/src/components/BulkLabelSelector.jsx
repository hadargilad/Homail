import React, { useEffect } from 'react';
import '../style/BulkLabelSelector.css';

const labelIcons = {
  inbox:     <i className="bi bi-inbox label-icon" />,
  starred:   <i className="bi bi-star  label-icon" />,
  important: <i className="bi bi-envelope-exclamation label-icon" />,
  snoozed:   <i className="bi bi-clock label-icon" />,
  spam:      <i className="bi bi-exclamation-triangle label-icon" />,
  trash:     <i className="bi bi-trash label-icon" />,
  sent:      <i className="bi bi-send  label-icon" />,
  drafts:    <i className="bi bi-pencil-square label-icon" />,
  new:       <i className="bi bi-envelope-plus label-icon" />,
  custom:    <i className="bi bi-folder label-icon" />,
};

export default function BulkLabelSelector({
  labels = [],
  userId,
  selectedMessages = new Set(),
  messages = [],
  onToggleLabel,
  onClose,
  refreshMessages,
  setAlertMessage, 
}) {
  useEffect(() => {
    // reset internal closing state if needed in the future
  }, [selectedMessages]);

  const draftsLabel = labels.find(label => label.name.toLowerCase() === 'drafts');
  const draftLabelId = draftsLabel?._id;

  const handleToggle = async (labelId, labelName) => {
    // Prevent labeling drafts
    const isDraftSelected = [...selectedMessages].some((mailId) => {
      const mail = messages.find(m => m._id === mailId);
      return mail?.labels?.[userId]?.includes(draftLabelId);// draft label
    });

    if (isDraftSelected) {
      setAlertMessage?.('Cannot assign labels to drafts.');
      return;
    }

    const hasLabel = [...selectedMessages].every((mailId) => {
      const mail = messages.find(m => m.id === mailId);
      return mail?.labels?.[userId]?.includes(labelId);
      
    });

    let count = 0;
    for (const mailId of selectedMessages) {
      await onToggleLabel(mailId, labelId, hasLabel);
      count++;
    }

    const msg = `${count} message${count !== 1 ? 's' : ''} ${hasLabel ? 'removed from' : 'added to'} "${labelName}"`;
    setAlertMessage?.(msg);

    await refreshMessages?.();
    onClose();
  };

  return (
    <div className="bulk-label-window animated fadeInUp">
      <button className="bulk-close-btn" onClick={onClose}>×</button>
      <h2>add Label</h2>

      <ul className="bulk-label-list">
        {labels
          .filter((label) => !['sent', 'drafts'].includes(label.name.toLowerCase())) // exclude sent, draft
          .map((label) => (
            <li
              key={label._id}
              onClick={() => handleToggle(label._id, label.name)}
              className="bulk-label-option"
            >
              <span className={`label-icon ${label.name.toLowerCase()}-icon`}>
                {labelIcons[label.name.toLowerCase()] || (
                  <i className="bi bi-bookmark label-icon" />
                )}
              </span>{' '}
              {label.name}
            </li>
          ))}
      </ul>
    </div>
  );
}
