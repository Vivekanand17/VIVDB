import { useEffect, useState } from 'react'
import { BrowserRouter as Router, Routes, Route, useLocation } from 'react-router-dom'
import Navbar from './components/Navbar'
import Hero from './components/Hero'
import Converter from './components/Converter'
import Features from './components/Features'
import Footer from './components/Footer'
import GradientBG from './components/GradientBG'
import BusinessModelPage from './components/BusinessModelPage'
import LocalDb from './components/LocalDb'
import About from './components/About'
import FloatingBackground from './components/FloatingBackground'
import AuthPage from './auth/AuthPage'
import ProtectedRoute from './auth/ProtectedRoute'
import { AuthProvider } from './auth/AuthContext'
import QueryHistoryPage from './components/AdvancedQueryHistoryPage'
import ChatHistoryPage from './components/ChatHistoryPage'
import ProjectsPage from './components/ProjectsPage'
import AnalyticsDashboard from './components/AnalyticsDashboardV2'
import AnalystPage from './components/AdvancedAnalystPage'


function AppContent() {
  const [theme, setTheme] = useState(() => localStorage.getItem('theme') || 'light')
  const location = useLocation()
  const isLanding = location.pathname === '/'

  useEffect(() => {
    if (theme === 'dark') document.documentElement.classList.add('dark')
    else document.documentElement.classList.remove('dark')
    localStorage.setItem('theme', theme)
  }, [theme])

  return (
    <div className="font-inter">
      {!isLanding && <GradientBG />}
      {!isLanding && <Navbar theme={theme} setTheme={setTheme} />}

      <main>
        <Routes>
          <Route path="/" element={<Hero />} />
          <Route
            path="/home"
            element={
              <>
                <FloatingBackground variant="home" />
                <ProtectedRoute><Converter /></ProtectedRoute>
                <Features />
              </>
            }
          />
          <Route path="/auth" element={<AuthPage />} />
          <Route path="/business" element={<ProtectedRoute><FloatingBackground variant="business" /><BusinessModelPage /></ProtectedRoute>} />
          <Route path="/local" element={<ProtectedRoute><FloatingBackground variant="local" /><LocalDb /></ProtectedRoute>} />
          <Route path="/history" element={<ProtectedRoute><QueryHistoryPage /></ProtectedRoute>} />
          <Route path="/chats" element={<ProtectedRoute><ChatHistoryPage /></ProtectedRoute>} />
          <Route path="/projects" element={<ProtectedRoute><ProjectsPage /></ProtectedRoute>} />
          <Route path="/analytics" element={<ProtectedRoute><AnalyticsDashboard /></ProtectedRoute>} />
          <Route path="/analyst" element={<ProtectedRoute><AnalystPage /></ProtectedRoute>} />
          <Route path="/about" element={<About/>} />
        </Routes>
      </main>

      {!isLanding && <Footer />}
    </div>
  )
}

export default function App() {
  return (
    <Router>
      <AuthProvider><AppContent /></AuthProvider>
    </Router>
  )
}
