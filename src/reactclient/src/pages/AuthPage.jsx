// AuthPage.jsx
import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import CustomAlert from '../components/CustomAlert'; 
import '../style/AuthPage.css';

export default function AuthPage() {
  const [isSignUp, setIsSignUp] = useState(false);
  const navigate = useNavigate();
  const [alertMessage, setAlertMessage] = useState(null);

  const [signupForm, setSignupForm] = useState({
    username: '', password: '', confirmPassword: '', firstName: '', lastName: '',
    dateOfBirth: '', gender: '', phoneNumber: '', profilePic: null
  });

  const [loginEmail, setLoginEmail] = useState('');
  const [loginPassword, setLoginPassword] = useState('');

  useEffect(() => {
    localStorage.removeItem('token');
}, []);

  const handleSignupChange = (e) => {
    const { name, value } = e.target;
    setSignupForm({ ...signupForm, [name]: value });
  };

  const handleProfilePicChange = (e) => {
    setSignupForm({ ...signupForm, profilePic: e.target.files[0] });
  };

  const handleSignupSubmit = async (e) => {
    e.preventDefault();

    if (signupForm.password !== signupForm.confirmPassword) {
      setAlertMessage("Passwords do not match");
      return;
    }

    if (signupForm.username.includes('@')) {
      setAlertMessage("Username should not contain '@'");
      return;
    }

    const email = `${signupForm.username}@homail.com`;
    const formData = new FormData();
    for (const key in signupForm) {
      if (key !== 'confirmPassword' && key !== 'username' && signupForm[key]) {
        formData.append(key, signupForm[key]);
      }
    }
    formData.append('email', email);

    try {
      const res = await fetch('/api/users', {
        method: 'POST',
        body: formData,
      });

      if (res.ok) {
        const data = await res.json();
        localStorage.setItem('token', data.token);
        localStorage.setItem('isFirstLogin', 'true');
        localStorage.setItem('newUserEmail', email);
        navigate('/inbox');
      } else {
        const err = await res.json();
        setAlertMessage(err.error || 'Signup failed');
      }
    } catch (error) {
      setAlertMessage('Signup failed. Please try again.');
    }
  };

  const handleLoginSubmit = async (e) => {
    e.preventDefault();

    try {
      const res = await fetch('/api/tokens', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ email: loginEmail, password: loginPassword }),
      });

      if (res.ok) {
        const data = await res.json();
        localStorage.setItem('token', data.token);
        navigate('/inbox');
      } else {
        const err = await res.json();
        setAlertMessage(err.error || 'Login failed');
      }
    } catch (err) {
      setAlertMessage('Login failed. Please try again.');
    }
  };

  return (
    <div className={`container ${isSignUp ? 'right-panel-active' : ''}`} id="container">
          {alertMessage && (
             <div className="welcome-alert-overlay">
             <CustomAlert message={alertMessage} onClose={() => setAlertMessage(null)} />
             </div>
            )}
      <div className="form-container sign-up-container">
        <form onSubmit={handleSignupSubmit} encType="multipart/form-data">
          <h1>Create Account</h1>
          <input name="firstName" placeholder="First Name" onChange={handleSignupChange} required />
          <input name="lastName" placeholder="Last Name" onChange={handleSignupChange} />
          <input name="username" placeholder="Username" onChange={handleSignupChange} required />
          <input name="password" type="password" placeholder="Password" onChange={handleSignupChange} required />
          <input name="confirmPassword" type="password" placeholder="Confirm Password" onChange={handleSignupChange} required />
         <div className="form-group">
<div className="inline-input-row">
  <label htmlFor="dateOfBirth">Date of Birth: </label>
  <input
    id="dateOfBirth"
    name="dateOfBirth"
    type="date"
    onChange={handleSignupChange}
    required
    max={new Date().toISOString().split('T')[0]}
  />
</div>
</div>

          <select name="gender" onChange={handleSignupChange} value={signupForm.gender} required>
            <option value="">Select Gender</option>
            <option value="Female">Female</option>
            <option value="Male">Male</option>
            <option value="Other">Other</option>
          </select>
          <input name="phoneNumber" placeholder="Phone Number" onChange={handleSignupChange} />
         <div className="profile-pic-row">
  <label htmlFor="profilePic">Profile Picture:</label>
  <input id="profilePic" type="file" name="profilePic" accept="image/*" onChange={handleProfilePicChange} />
</div>
          <button type="submit">Sign Up</button>
        </form>
      </div>

      <div className="form-container sign-in-container">
        <form onSubmit={handleLoginSubmit}>
          <h1>Login</h1>
          <input type="email" placeholder="Email" value={loginEmail} onChange={(e) => setLoginEmail(e.target.value)} required />
          <input type="password" placeholder="Password" value={loginPassword} onChange={(e) => setLoginPassword(e.target.value)} required />
          <button type="submit">Login</button>
        </form>
      </div>

      <div className="overlay-container">
        <div className="overlay">
          <div className="overlay-panel overlay-left">
            <h1>If you already are signed in</h1>
            <p>please return to log in</p>
            <button className="ghost" onClick={() => setIsSignUp(false)}>Login</button>
          </div>
          <div className="overlay-panel overlay-right">
            <img 
            src="/HOMAIL_logo.png" 
            alt="Homail Logo" 
            style={{ display: 'block', margin: '0 auto', maxWidth: '150px' }} 
            />
            <h1>Welcome to Homail!</h1>
            <p>If you are new here, please sign up </p>
            <button className="ghost" onClick={() => setIsSignUp(true)}>Sign Up</button>
          </div>
        </div>
      </div>
    </div>
  );
}