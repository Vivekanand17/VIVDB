import { useNavigate } from 'react-router-dom'
import { motion } from 'framer-motion'
import { Menu, Download, Sparkles, Wand2, BookOpen, Plus, Database } from 'lucide-react'
import heroVideo from "../assets/global network background animation.mp4"

const socialLinks = [
  {
    label: 'GitHub',
    href: 'https://github.com/Vivekanand17',
    svg: (
      <svg className="h-4 w-4" fill="currentColor" viewBox="0 0 24 24">
        <path d="M12 0C5.374 0 0 5.373 0 12c0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23A11.509 11.509 0 0112 5.803c1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576C20.566 21.797 24 17.3 24 12c0-6.627-5.373-12-12-12z" />
      </svg>
    ),
  },
  {
    label: 'Twitter',
    href: 'https://x.com/Vivek_Garande',
    svg: (
      <svg className="h-4 w-4" fill="currentColor" viewBox="0 0 24 24">
        <path d="M18.244 2.25h3.308l-7.227 8.26 8.502 11.24H16.17l-5.214-6.817L4.99 21.75H1.68l7.73-8.835L1.254 2.25H8.08l4.713 6.231zm-1.161 17.52h1.833L7.084 4.126H5.117z" />
      </svg>
    ),
  },
  {
    label: 'LinkedIn',
    href: 'https://www.linkedin.com/in/vivekanand-garande-646255370/',
    svg: (
      <svg className="h-4 w-4" fill="currentColor" viewBox="0 0 24 24">
        <path d="M20.447 20.452h-3.554v-5.569c0-1.328-.027-3.037-1.852-3.037-1.853 0-2.136 1.445-2.136 2.939v5.667H9.351V9h3.414v1.561h.046c.477-.9 1.637-1.85 3.37-1.85 3.601 0 4.267 2.37 4.267 5.455v6.286zM5.337 7.433a2.062 2.062 0 01-2.063-2.065 2.064 2.064 0 112.063 2.065zm1.782 13.019H3.555V9h3.564v11.452zM22.225 0H1.771C.792 0 0 .774 0 1.729v20.542C0 23.227.792 24 1.771 24h20.451C23.2 24 24 23.227 24 22.271V1.729C24 .774 23.2 0 22.222 0h.003z" />
      </svg>
    ),
  },

  {
    label: 'Email',
    href: 'mailto:vivekgarande007@gmail.com',
    svg: (
      <svg className="h-4 w-4" fill="none" stroke="currentColor" strokeWidth={2} viewBox="0 0 24 24">
        <path strokeLinecap="round" strokeLinejoin="round" d="M3 8l7.89 5.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z" />
      </svg>
    ),
  },
]

const featurePills = [
  'Natural Language → SQL',
  'AI Schema Generator',
  'ER Diagram Visualizer',
]

export default function Hero() {
  const navigate = useNavigate()

  return (
    <section className="relative min-h-screen w-full overflow-hidden bg-black">
      {/* ─── Video Background ─── */}
      <video
        autoPlay
        loop
        muted
        playsInline
        preload="auto"
        className="absolute inset-0 z-0 h-full w-full object-cover"
      >
        <source src={heroVideo} type="video/mp4" />
      </video>

      {/* ─── Dark Overlay for readability ─── */}
      <div className="absolute inset-0 z-[1] bg-black/45" />

      {/* ─── All Content (z-10) ─── */}
      <div className="relative z-10 mx-auto flex min-h-screen max-w-7xl flex-col px-6 py-6">
        {/* ══════════ TOP ROW ══════════ */}
        <motion.div
          initial={{ opacity: 0, y: -10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5 }}
          className="flex items-center justify-between"
        >
          {/* Logo + Brand */}
          <a href="/" className="flex items-center gap-3">
            
            <span className="font-poppins text-2xl font-semibold tracking-tighter text-green ">
              VIVDB
            </span>
          </a>

          {/* Menu Button */}
          
        </motion.div>

        {/* ══════════ MAIN TWO-PANEL LAYOUT ══════════ */}
        <div className="mt-8 flex flex-1 flex-col lg:flex-row lg:gap-16">
          {/* ─── LEFT PANEL ─── */}
          <div className="flex flex-1 flex-col justify-center">
            {/* Hero Logo */}
            <motion.div
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.6 }}
            >
              
            </motion.div>

            {/* Heading */}
            <motion.h1
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.1, duration: 0.6 }}
              className="font-poppins text-6xl font-medium leading-tight tracking-[-0.05em] text-white lg:text-7xl"
            >
              Transforming the
              <br />
              future of
              <br />
              <em className="font-source-serif text-white/80">Database Intelligence</em>
            </motion.h1>

            {/* Subtitle */}
            <motion.p
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.2, duration: 0.6 }}
              className="mt-4 max-w-xl text-base leading-relaxed text-white/60"
            >
              Design intelligent databases, generate SQL instantly, visualize schemas,
              and automate database workflows with AI-powered precision.
            </motion.p>

            {/* CTA Button + Tagline */}
            <motion.div
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.3, duration: 0.6 }}
              className="mt-8 flex items-center gap-4"
            >
              <button
                onClick={() => navigate('/home')}
                className="liquid-glass-strong flex items-center gap-3 rounded-full px-6 py-3 text-white transition-transform hover:scale-105 active:scale-95"
              >
                <span className="flex h-7 w-7 items-center justify-center rounded-full bg-white/15">
                  <Download className="h-4 w-4" />
                </span>
                Launch VIVDB
              </button>
              <span className="font-poppins text-sm tracking-wide text-white/60">
                VIV – Visualize • Interpret • Verify
              </span>
            </motion.div>

            {/* Feature Pills */}
            <motion.div
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.4, duration: 0.6 }}
              className="mt-8 flex flex-wrap gap-3"
            >
              {featurePills.map((pill) => (
                <span
                  key={pill}
                  className="liquid-glass rounded-full px-4 py-1.5 text-xs text-white/80 transition-transform hover:scale-105"
                >
                  {pill}
                </span>
              ))}
            </motion.div>

            {/* Bottom Quote */}
            <motion.div
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.5, duration: 0.6 }}
              className="mt-12"
            >
              <p className="font-poppins text-xs font-medium tracking-widest uppercase text-white/50">
                AI DATABASE PLATFORM
              </p>
              <p className="mt-2 max-w-md text-lg text-white/80">
                <span className="font-poppins">&ldquo;From ideas to intelligent databases&mdash;</span>
                <span className="font-source-serif italic">powered by AI.</span>
                <span className="font-poppins">&rdquo;</span>
              </p>
              <div className="mt-3 flex items-center gap-3">
                <div className="h-px flex-1 bg-white/10" />
                <span className="font-poppins text-sm font-medium text-white/50">VIVDB AI</span>
                <div className="h-px flex-1 bg-white/10" />
              </div>
            </motion.div>
          </div>

          {/* ─── RIGHT PANEL (Desktop Only) ─── */}
          <div className="hidden flex-1 flex-col justify-between lg:flex">
            {/* Top Bar */}
            <div className="flex items-center justify-end gap-4">
              <div className="flex items-center gap-2">
                {socialLinks.map((link) => (
                  <a
                    key={link.label}
                    href={link.href}
                    className="flex h-8 w-8 items-center justify-center rounded-full bg-white/10 text-white transition-colors hover:text-white/80"
                    aria-label={link.label}
                  >
                    {link.svg}
                  </a>
                ))}
              </div>
              <button className="liquid-glass flex items-center gap-2 rounded-full px-4 py-2 text-sm text-white/80 transition-transform hover:scale-105">
                <Sparkles className="h-4 w-4" />
                AI Workspace
              </button>
            </div>

            {/* Community Card */}
            <div className="liquid-glass rounded-2xl p-6 transition-transform hover:scale-[1.02]">
              <h3 className="font-poppins text-lg font-medium text-white">Build Smarter Databases</h3>
              <p className="mt-2 text-sm leading-relaxed text-white/60">
                Generate production-ready schemas, optimize SQL queries, and visualize database
                architecture with AI.
              </p>
            </div>
          </div>
        </div>

        {/* ══════════ BOTTOM FEATURE SECTION ══════════ */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.6, duration: 0.6 }}
          className="liquid-glass -mx-6 mt-8 grid grid-cols-1 gap-px overflow-hidden rounded-2xl bg-white/5 px-6 py-6 md:grid-cols-3"
        >
          {/* Card 1 — AI Query Engine */}
          <div className="rounded-xl p-4 transition-transform hover:scale-105">
            <div className="flex items-center gap-3">
              <span className="flex h-8 w-8 items-center justify-center rounded-full bg-white/10">
                <Wand2 className="h-4 w-4 text-white" />
              </span>
              <h4 className="font-poppins text-base font-medium text-white">AI Query Engine</h4>
            </div>
            <p className="mt-2 text-sm leading-relaxed text-white/60">
              Convert natural language into optimized SQL queries instantly.
            </p>
          </div>

          {/* Card 2 — Schema Studio */}
          <div className="rounded-xl p-4 transition-transform hover:scale-105">
            <div className="flex items-center gap-3">
              <span className="flex h-8 w-8 items-center justify-center rounded-full bg-white/10">
                <BookOpen className="h-4 w-4 text-white" />
              </span>
              <h4 className="font-poppins text-base font-medium text-white">Schema Studio</h4>
            </div>
            <p className="mt-2 text-sm leading-relaxed text-white/60">
              Automatically generate database schemas and ER diagrams.
            </p>
          </div>

          {/* Bottom Card — Database Intelligence */}
          <div className="rounded-xl p-4 transition-transform hover:scale-105">
            <div className="flex items-center gap-3">
              <span className="flex h-8 w-8 items-center justify-center overflow-hidden rounded-full bg-white/10">
                <Database className="h-4 w-4 text-white" />
              </span>
              <h4 className="font-poppins text-base font-medium text-white">Database Intelligence</h4>
            </div>
            <p className="mt-2 text-sm leading-relaxed text-white/60">
              Design, optimize, and manage modern databases using intelligent AI automation.
            </p>
            <div className="mt-3 flex justify-end">
              <button className="flex h-7 w-7 items-center justify-center rounded-full bg-white/15 text-white transition-transform hover:scale-105">
                <Plus className="h-4 w-4" />
              </button>
            </div>
          </div>
        </motion.div>
      </div>
    </section>
  )
}

