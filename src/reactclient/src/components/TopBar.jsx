import React, { useState, useEffect } from 'react';
import '../style/TopBar.css';
import '../style/theme.css';
import UserSettingsModal from './UserSettingsModal';
import { jwtDecode } from 'jwt-decode';

export default function TopBar({
  searchQuery,
  setSearchQuery,
  handleSearchSubmit
}) {

  const [darkMode, setDarkMode] = useState(false);

  useEffect(() => {
    document.body.classList.toggle('dark', darkMode);
  }, [darkMode]);

  const toggleTheme = () => setDarkMode(prev => !prev);

  const [showSettings, setShowSettings] = useState(false);
  const [userName, setUserName] = useState('');
  const [profilePicUrl, setProfilePicUrl] = useState('');

  const token = localStorage.getItem('token');
  let userId = '';

  try {
    const decoded = jwtDecode(token);
    userId = decoded.id;
  } catch (err) {
    console.error('Invalid token:', err);
  }

  useEffect(() => {
    async function fetchUser() {
      try {
        const res = await fetch(`/api/users/${userId}`, {
          headers: { Authorization: `Bearer ${token}` }
        });
        if (!res.ok) throw new Error('Fetch failed');
        const data = await res.json();
        setUserName(`${data.firstName} ${data.lastName}`);
        setProfilePicUrl(data.profilePicUrl);
      } catch (err) {
        console.error('Failed to fetch user data:', err);
      }
    }

    if (token && userId) fetchUser();
  }, [token, userId]);

  const handleUpdateUser = ({ firstName, lastName, profilePicUrl }) => {
    if (firstName && lastName) setUserName(`${firstName} ${lastName}`);
    if (profilePicUrl) setProfilePicUrl(profilePicUrl);
  };

  const openSettings = () => setShowSettings(true);
  const closeSettings = () => setShowSettings(false);

  return (
    <>
      <div className="top-bar">

       <form className="search-form" onSubmit={(e) => {
        e.preventDefault();
        handleSearchSubmit(e);
      }}>
      <input
        type="text"
        placeholder="Search mail"
        value={searchQuery}
        onChange={(e) => {
          const value = e.target.value;
          setSearchQuery(value);
          handleSearchSubmit(value);
        }}
      />
      </form>

        <div className="top-bar-actions">
          <button className="icon-btn" title="Settings" onClick={openSettings}>
          <i className="bi bi-gear icon-btn-icon" />
          </button>

          <label className="switch">
            <input
              type="checkbox"
              className="input"
              checked={darkMode}
              onChange={toggleTheme}
            />
            <span className="slider"></span>

            <span className="sun">
              {/* Sun SVG */}
              <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24">
                <g fill="#ffd43b">
                  <circle r="5" cy="12" cx="12" />
                  <path d="m21 13h-1a1 1 0 0 1 0-2h1a1 1 0 0 1 0 2zm-17 0h-1a1 1 0 0 1 0-2h1a1 1 0 0 1 0 2zm13.66-5.66a1 1 0 0 1-.66-.29 1 1 0 0 1 0-1.41l.71-.71a1 1 0 1 1 1.41 1.41l-.71.71a1 1 0 0 1-.75.29zm-12.02 12.02a1 1 0 0 1-.71-.29 1 1 0 0 1 0-1.41l.71-.66a1 1 0 0 1 1.41 1.41l-.71.71a1 1 0 0 1-.7.24zm6.36-14.36a1 1 0 0 1-1-1v-1a1 1 0 0 1 2 0v1a1 1 0 0 1-1 1zm0 17a1 1 0 0 1-1-1v-1a1 1 0 0 1 2 0v1a1 1 0 0 1-1 1zm-5.66-14.66a1 1 0 0 1-.7-.29l-.71-.71a1 1 0 0 1 1.41-1.41l.71.71a1 1 0 0 1 0 1.41 1 1 0 0 1-.71.29zm12.02 12.02a1 1 0 0 1-.7-.29l-.66-.71a1 1 0 0 1 1.36-1.36l.71.71a1 1 0 0 1 0 1.41 1 1 0 0 1-.71.24"/>
                </g>
              </svg>
            </span>

            <span className="moon">
              {/* Moon SVG */}
              <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 384 512">
                <path d="m223.5 32c-123.5 0-223.5 100.3-223.5 224s100 224 223.5 224c60.6 0 115.5-24.2 155.8-63.4 5-4.9 6.3-12.5 3.1-18.7s-10.1-9.7-17-8.5c-9.8 1.7-19.8 2.6-30.1 2.6-96.9 0-175.5-78.8-175.5-176 0-65.8 36-123.1 89.3-153.3 6.1-3.5 9.2-10.5 7.7-17.3s-7.3-11.9-14.3-12.5c-6.3-.5-12.6-.8-19-.8z"/>
              </svg>
            </span>
          </label>

          <div className="user-info">
            {profilePicUrl ? (
              <img className="profile-pic" src={profilePicUrl} alt="Profile" />
            ) : (
              <div className="profile-circle">
                {userName.charAt(0).toUpperCase()}
              </div>
            )}
            <span className="user-name">{userName}</span>
          </div>
        </div>
      </div>

      <UserSettingsModal
        isOpen={showSettings}
        onClose={closeSettings}
        onUpdateUser={handleUpdateUser}
        currentName={userName}
        currentPicUrl={profilePicUrl}
      />
    </>
  );
}
