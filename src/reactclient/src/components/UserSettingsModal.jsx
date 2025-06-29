import React, { useState, useEffect } from 'react';
import '../style/UserSettingsModal.css';
import { jwtDecode } from 'jwt-decode';

export default function UserSettingsModal({ isOpen, onClose, onUpdateUser, currentName, currentPicUrl }) {
  const [formData, setFormData] = useState({
    firstName: '',
    lastName: '',
    password: '',
    confirmPassword: '',
    phoneNumber: '',
    profilePicUrl: ''
  });

  const [currentData, setCurrentData] = useState({});
  const [errorMsg, setErrorMsg] = useState('');

  const token = localStorage.getItem('token');
  let userId = '';

  try {
    const decoded = jwtDecode(token);
    userId = decoded.id;
  } catch (err) {
    console.error('Invalid token:', err);
  }

  useEffect(() => {
    if (isOpen && token) {
      setErrorMsg('');
      setFormData({
        firstName: '',
        lastName: '',
        password: '',
        confirmPassword: '',
        phoneNumber: '',
        profilePicUrl: ''
      });

      const fetchUser = async () => {
        try {
          const res = await fetch(`/api/users/${userId}`, {
            headers: {
              Authorization: `Bearer ${token}`
            }
          });
          const data = await res.json();
          setCurrentData(data);
        } catch (err) {
          console.error('Failed to fetch user data:', err);
        }
      };
      fetchUser();
    }
  }, [isOpen, token, userId]);

  if (!isOpen) return null;

  const handleChange = (e) => {
    const { name, value, files } = e.target;
    if (name === 'profilePic' && files.length > 0) {
      const reader = new FileReader();
      reader.onloadend = () => {
        setFormData(prev => ({ ...prev, profilePicUrl: reader.result }));
      };
      reader.readAsDataURL(files[0]);
    } else {
      setFormData(prev => ({ ...prev, [name]: value }));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (formData.password && formData.password !== formData.confirmPassword) {
      setErrorMsg('Passwords do not match.');
      return;
    }

    const updates = {};
    ['firstName', 'lastName', 'password', 'phoneNumber'].forEach(field => {
      if (formData[field]) {
        updates[field] = formData[field];
      }
    });

    if (Object.keys(updates).length === 0 && !formData.profilePicUrl) {
      setErrorMsg('Please fill in at least one field to update.');
      return;
    }

    try {
      const response = await fetch(`/api/users/${userId}`, {
        method: 'PATCH',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify(updates)
      });

      if (!response.ok) {
        const error = await response.json();
        throw new Error(error.error || 'Update failed');
      }

      if (formData.profilePicUrl) {
        const picResponse = await fetch(`/api/users/${userId}/profile-pic`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
          },
          body: JSON.stringify({ profilePicBase64: formData.profilePicUrl })
        });

        if (!picResponse.ok) {
          const error = await picResponse.json();
          throw new Error(error.error || 'Profile picture update failed');
        }
      }

      onUpdateUser({
        firstName: formData.firstName || currentData.firstName,
        lastName: formData.lastName || currentData.lastName,
        profilePicUrl: formData.profilePicUrl || currentData.profilePicUrl
      });

      onClose();
    } catch (error) {
      console.error(error);
      setErrorMsg('Failed to update user: ' + error.message);
    }
  };

  return (
    <div className="modal-overlay">
      <div className="modal-content">
        <h2 style={{ textAlign: 'center' }}>Update Details</h2>

        {errorMsg && (
          <div className="error-message">{errorMsg}</div>
        )}

        <form className="settings-form" onSubmit={handleSubmit}>
          <label>
            first name:
            <input
              type="text"
              name="firstName"
              placeholder={currentData.firstName || currentName || ''}
              onChange={handleChange}
              value={formData.firstName}
            />
          </label>
          <label>
            last name:
            <input
              type="text"
              name="lastName"
              placeholder={currentData.lastName || ''}
              onChange={handleChange}
              value={formData.lastName}
            />
          </label>
          <label>
            password:
            <input
              type="password"
              name="password"
              placeholder="Enter new password"
              onChange={handleChange}
              value={formData.password}
            />
          </label>
          <label>
            confirm password:
            <input
              type="password"
              name="confirmPassword"
              placeholder="Confirm new password"
              onChange={handleChange}
              value={formData.confirmPassword}
            />
          </label>
          <label>
            phone number:
            <input
              type="tel"
              name="phoneNumber"
              placeholder={currentData.phoneNumber || ''}
              onChange={handleChange}
              value={formData.phoneNumber}
            />
          </label>
          <label>
            profile picture:
            <input
              type="file"
              name="profilePic"
              accept="image/*"
              onChange={handleChange}
            />
          </label>

          <div className="form-buttons" style={{ display: 'flex', gap: '1rem', marginTop: '1rem' }}>
            <button type="submit">save</button>
            <button type="button" onClick={onClose}>cancel</button>
          </div>
        </form>
      </div>
    </div>
  );
}
