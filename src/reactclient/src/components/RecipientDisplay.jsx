import React, { useEffect, useState } from 'react';

export function FullRecipientDisplay({ recipients = [], token }) {
  const [recipientsData, setRecipientsData] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!recipients.length) {
      setRecipientsData([]);
      setLoading(false);
      return;
    }

    async function fetchRecipients() {
      try {
        const results = await Promise.all(
          recipients.map((id) =>
            fetch(`/api/users/${id}`, {
              headers: { Authorization: `Bearer ${token}` },
            }).then((res) => {
              if (!res.ok) throw new Error('Failed to fetch user');
              return res.json();
            })
          )
        );
        setRecipientsData(results);
      } catch {
        setRecipientsData([]);
      } finally {
        setLoading(false);
      }
    }

    fetchRecipients();
  }, [recipients, token]);

  if (loading) return <span>(Loading...)</span>;
  if (recipientsData.length === 0) return <span>(No Recipients)</span>;

  return (
    <span className="from-details">
      {recipientsData.map((r, i) => (
        <React.Fragment key={r.id}>
          {r.firstName} {r.lastName} &lt;{r.email}&gt;{i < recipientsData.length - 1 ? ', ' : ''}
        </React.Fragment>
      ))}
    </span>
  );
}

export function ShortRecipientDisplay({ recipients = [], token }) {
  const [firstName, setFirstName] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!recipients || recipients.length === 0) {
      setFirstName('(No Recipients)');
      setLoading(false);
      return;
    }

    fetch(`/api/users/${recipients[0]}`, {
      headers: { Authorization: `Bearer ${token}` },
    })
      .then((res) => {
        if (!res.ok) throw new Error('Failed to fetch');
        return res.json();
      })
      .then((data) => setFirstName(data.firstName || 'Unknown'))
      .catch(() => setFirstName('Unknown'))
      .finally(() => setLoading(false));
  }, [recipients, token]);

  if (loading) return <span>(Loading...)</span>;

  return (
    <span className="message-sender sender-text">
      {recipients.length > 1 ? `${firstName} & others` : firstName}
    </span>
  );
}
