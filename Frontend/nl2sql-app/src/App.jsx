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
                <Converter />
                <Features />
              </>
            }
          />
          <Route path="/business" element={<><FloatingBackground variant="business" /><BusinessModelPage /></>} />
          <Route path="/local" element={<><FloatingBackground variant="local" /><LocalDb /></>} />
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
      <AppContent />
    </Router>
  )
}
