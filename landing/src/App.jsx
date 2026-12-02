import { useCallback, useEffect, useRef, useState } from 'react'
import IgnitionSplash from './components/IgnitionSplash'
import Navbar from './components/Navbar'
import Hero from './components/Hero'
import FeatureShowcase from './components/FeatureShowcase'
import BetaSignupSection from './components/BetaSignupSection'
import FaqAndFooter from './components/FaqAndFooter'

const SESSION_KEY = 'ryda_ignition_played'

function shouldShowInitialSplash() {
  if (typeof window === 'undefined') return false
  try {
    const params = new URLSearchParams(window.location.search)
    if (params.get('nosplash') === '1') return false
    return !sessionStorage.getItem(SESSION_KEY)
  } catch {
    return true
  }
}

export default function App() {
  const routeBarRef = useRef(null)
  const [splashOpen, setSplashOpen] = useState(shouldShowInitialSplash)

  const handleSplashComplete = useCallback(() => {
    try {
      sessionStorage.setItem(SESSION_KEY, '1')
    } catch {
      // ignore storage failure
    }
    setSplashOpen(false)
  }, [])

  const handleReplayIgnition = useCallback(() => {
    window.scrollTo({ top: 0, behavior: 'auto' })
    setSplashOpen(true)
  }, [])

  // Left fixed scroll progress bar (.route)
  useEffect(() => {
    if (splashOpen) return
    const updateProgress = () => {
      const el = routeBarRef.current
      if (!el) return
      const scrollable = document.body.scrollHeight - window.innerHeight
      const pct = scrollable > 0 ? (window.scrollY / scrollable) * 100 : 0
      el.style.setProperty('--p', `${pct}%`)
    }
    updateProgress()
    window.addEventListener('scroll', updateProgress, { passive: true })
    return () => window.removeEventListener('scroll', updateProgress)
  }, [splashOpen])

  // IntersectionObserver for .rv reveal & [data-n] stat count-ups
  useEffect(() => {
    if (splashOpen) return
    const els = Array.from(document.querySelectorAll('.rv'))
    const io = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add('in')
            entry.target.querySelectorAll('[data-n]').forEach((counter) => {
              const target = +counter.dataset.n
              const suffix = counter.dataset.s || ''
              const startTime = performance.now()
              const step = (now) => {
                const progress = Math.min((now - startTime) / 550, 1)
                counter.textContent =
                  Math.round(target * progress) + (progress === 1 ? suffix : '')
                if (progress < 1) {
                  requestAnimationFrame(step)
                }
              }
              requestAnimationFrame(step)
            })
            io.unobserve(entry.target)
          }
        })
      },
      { threshold: 0.1 }
    )
    els.forEach((el) => io.observe(el))
    return () => io.disconnect()
  }, [splashOpen])

  if (splashOpen) {
    return <IgnitionSplash open onComplete={handleSplashComplete} />
  }

  return (
    <>
      <div className="route">
        <i id="rt" ref={routeBarRef} />
      </div>
      <Navbar />
      <Hero />
      <FeatureShowcase />
      <BetaSignupSection />
      <FaqAndFooter onReplayIgnition={handleReplayIgnition} />
    </>
  )
}
