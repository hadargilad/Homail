import React, { useState, useEffect } from 'react';
import '../style/BulkLabelSelector.css'; 

export default function BulkLabelRemover({
  labels = [],
  userId,
  selectedMessages = new Set(),
  getMailLabels,
  onToggleLabel,
  onClose,
    refreshMessages,
      setAlertMessage,
}) {
  const [existingLabels, setExistingLabels] = useState([]);
  
  const labelNameById = (id) => labels.find(lbl => lbl._id === id)?.name?.toLowerCase();


  useEffect(() => {
    const fetchExistingLabels = async () => {
      const labelCount = {};

      for (const mailId of selectedMessages) {
        const mailLabels = await getMailLabels(mailId);
        mailLabels.forEach(labelId => {
  const name = labelNameById(labelId);
  if (!['inbox', 'sent', 'draft'].includes(name)) {
    labelCount[labelId] = (labelCount[labelId] || 0) + 1;
  }
});
      }

      const filteredLabels = labels.filter(label => labelCount[label._id]);
      setExistingLabels(filteredLabels);
    };

    fetchExistingLabels();
  }, [selectedMessages, labels, getMailLabels]);


  
  const handleRemove = async (labelId, labelName) => {
  let count = 0;
  for (const mailId of selectedMessages) {
    await onToggleLabel(mailId, labelId, true);
    count++;
  }

  setAlertMessage?.(`${count} message${count !== 1 ? 's' : ''} removed from "${labelName}"`);

  await refreshMessages?.();
  onClose();
};


  return (
    <div className="bulk-label-window animated fadeInUp">
      <button className="bulk-close-btn" onClick={onClose}>×</button>
      <h2>Remove existing label</h2>
      <ul className="bulk-label-list">
        {existingLabels.map(label => (
          <li
            key={label._id}
            onClick={() => handleRemove(label._id, label.name)}
            className="bulk-label-option"
          >
            <span className={`label-icon ${label.name.toLowerCase()}-icon`}>
              <i className="bi bi-bookmark-dash label-icon" />
            </span>{' '}
            {label.name}
          </li>
        ))}
      </ul>
    </div>
  );
}
