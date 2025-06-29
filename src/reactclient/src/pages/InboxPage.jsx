import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import Inbox from '../components/Inbox';
import LabelSidebar from '../components/LabelSidebar';
import '../style/Inbox.css';
import ComposeModal from '../components/ComposeModal';
import { jwtDecode } from 'jwt-decode';
import TopBar from '../components/TopBar';
import DraftModal from '../components/DraftModal';
import '../style/InboxPage.css';

export default function InboxPage() {
  const [messages, setMessages] = useState([]);
  const [label, setLabel] = useState('inbox');
  const [labels, setLabels] = useState([]);
  const [searchQuery, setSearchQuery] = useState('');
  const [searchResults, setSearchResults] = useState(null);
  const [showCompose, setShowCompose] = useState(false);
  const [userEmail, setUserEmail] = useState('');
  const [userInfo, setUserInfo] = useState({ firstName: '', lastName: '', profilePicUrl: '' });
  const [editDraft, setEditDraft] = useState(null);
  const [replyData, setReplyData] = useState(null);
  const [showWelcomeAlert, setShowWelcomeAlert] = useState(false);
  const navigate = useNavigate();
  const [darkMode, setDarkMode] = useState(false);
  const token = localStorage.getItem('token');

  useEffect(() => {
    if (!token) {
      navigate('/login');
      return;
    }
    try {
      const decoded = jwtDecode(token);
      if (!decoded?.id) throw new Error();
    } catch {
      localStorage.removeItem('token');
      navigate('/login');
    }
  }, [navigate]);

  useEffect(() => {
    const isFirstLogin = localStorage.getItem('isFirstLogin');
    const newUserEmail = localStorage.getItem('newUserEmail');
    
    if (isFirstLogin === 'true' && newUserEmail) {
      setShowWelcomeAlert(true);
      setUserEmail(newUserEmail);
      localStorage.removeItem('isFirstLogin');
      localStorage.removeItem('newUserEmail');
    }
  }, []);

  useEffect(() => {
    if (!token) return;
    const fetchLabels = async () => {
      try {
        const res = await fetch('/api/labels', {
          headers: { Authorization: `Bearer ${token}` },
        });
        if (!res.ok) {
          const errText = await res.text();
          throw new Error(errText || 'Failed to fetch labels');
        }
        const data = await res.json();
        setLabels(data);
      } catch (err) {
        console.error('Failed to load labels:', err);
      }
    };
    fetchLabels();
  }, [token]);

  const fetchMessages = async () => {
  if (!token || searchResults !== null) return;
  try {
    const res = await fetch(`/api/mails/label/${label}`, {
      headers: { Authorization: `Bearer ${token}` },
    });
    if (!res.ok) throw new Error(await res.text());
    const data = await res.json();
    setMessages(Array.isArray(data) ? data : []);
  } catch (err) {
    console.error('Failed to load messages:', err);
  }
};

useEffect(() => {
  fetchMessages();
}, [label, token, searchResults]);


  useEffect(() => {
    if (!token) return;
    try {
      const decoded = jwtDecode(token);
      const userId = decoded?.id;
      if (userId) {
        fetch(`/api/users/${userId}`, {
          headers: { Authorization: `Bearer ${token}` },
        })
          .then(async res => {
            if (!res.ok) throw new Error(await res.text());
            return res.json();
          })
          .then(data => {
            setUserInfo({
              id: data.id,
              firstName: data.firstName || '',
              lastName: data.lastName || '',
              profilePicUrl: data.profilePicUrl || '',
            });
          });
      }
    } catch (e) {
      console.error('Invalid token');
    }
  }, [token]);

  const handleSearchSubmit = async (query) => {
    const q = (query ?? searchQuery).trim();
    if (!q) {
      setSearchResults(null); // clear if empty
      return;
    }
    try {
      const res = await fetch(`/api/mails/search/${q}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      if (!res.ok) throw new Error(await res.text());
      const data = await res.json();
      setSearchResults(Array.isArray(data) ? data : []);
    } catch (err) {
      console.error('Search failed:', err);
    }
  };

  const handleLabelSelect = (lbl) => {
    setLabel(lbl);
    setSearchQuery('');
    setSearchResults(null);
  };

  const handleCloseWelcomeAlert = () => {
    setShowWelcomeAlert(false);
  };

  return (
    <div className={`page-root ${darkMode ? 'dark' : 'light'}`}>
      {showWelcomeAlert && (
        <div className="welcome-alert-overlay">
          <div className="welcome-alert">
            <div className="header-title"> 🎉Welcome to Homail!</div>
            <p>Your new email address is: <strong>{userEmail}</strong></p>
            <button onClick={handleCloseWelcomeAlert} className="welcome-alert-button">
              Got it!
            </button>
          </div>
        </div>
      )}

      <div className="inbox-page">
        <LabelSidebar
          activeLabel={label}
          onLabelSelect={handleLabelSelect}
          labels={labels}
          setLabels={setLabels}
          onComposeClick={() => setShowCompose(true)}
        />
        <div className={`flex-column-grow`}>
          <TopBar
            searchQuery={searchQuery}
            setSearchQuery={setSearchQuery}
            handleSearchSubmit={handleSearchSubmit}
            userName={`${userInfo.firstName} ${userInfo.lastName}`}
            profilePicUrl={userInfo.profilePicUrl}
            setDarkMode={setDarkMode}
          />
          <Inbox
  messages={searchResults !== null ? searchResults : messages}
  labels={labels}
  userId={userInfo.id}
  onEditDraft={(msg) => {
    setEditDraft(msg);
    setShowCompose(false);
  }}
  onReply={(data) => {
    setReplyData(data);
    setShowCompose(true);
    setEditDraft(null);
  }}
  refreshMessages={fetchMessages}
/>

        </div>
      </div>
      {showCompose && !editDraft && (
        <ComposeModal
          onClose={() => {
            setShowCompose(false);
            setReplyData(null);
          }}
          onSent={() => {
            setSearchResults(null);
            setShowCompose(false);
            setReplyData(null);
          }}
          replyData={replyData}
        />
      )}
      {editDraft && (
        <DraftModal
          draftData={editDraft}
          onClose={() => setEditDraft(null)}
          onSent={() => {
            setSearchResults(null);
            setEditDraft(null);
            fetchMessages();
          }}
        />
      )}
    </div>
  );
}