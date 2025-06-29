import { BrowserRouter, Routes, Route } from 'react-router-dom';
import InboxPage from '../pages/InboxPage';
import NotFound from '../pages/NotFound';
import AuthPage from '../pages/AuthPage'; 

export default function AppRouter() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<AuthPage />} />         
        <Route path="/auth" element={<AuthPage />} />
        <Route path="/inbox" element={<InboxPage />} />
        <Route path="*" element={<NotFound />} />
      </Routes>
    </BrowserRouter>
  );
}
