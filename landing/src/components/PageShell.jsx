import { useEffect } from 'react'
import { Link } from 'react-router-dom'
import { ArrowLeft } from 'lucide-react'
import Navbar from './Navbar'
import { Footer } from './FaqAndFooter'

export default function PageShell({ title, subtitle, updatedAt, children }) {
  useEffect(() => {
    window.scrollTo({ top: 0, behavior: 'auto' })
  }, [title])

  return (
    <div className="min-h-screen flex flex-col bg-[#0D0F14] text-[#f2f4f8]">
      <Navbar />
      <main className="flex-1 pt-28 pb-20">
        <div className="w" style={{ maxWidth: 820 }}>
          <Link
            to="/"
            className="inline-flex items-center gap-2 text-sm font-medium text-[#9aa1b0] hover:text-[#FF6B35] transition-colors mb-8"
          >
            <ArrowLeft className="h-4 w-4" />
            <span>Back to Home</span>
          </Link>

          <header className="mb-10 border-b border-[#2a2e39] pb-8">
            <h1 className="font-display text-4xl sm:text-5xl font-extrabold tracking-tight text-[#f2f4f8]">
              {title}
            </h1>
            {subtitle && (
              <p className="mt-3 text-base sm:text-lg text-[#9aa1b0] max-w-[65ch] leading-relaxed">
                {subtitle}
              </p>
            )}
            {updatedAt && (
              <p className="mt-3 font-mono text-xs text-[#9aa1b0]/80">
                Last updated: {updatedAt}
              </p>
            )}
          </header>

          <div className="space-y-8 text-[15px] leading-relaxed text-[#d4d8e1] max-w-[72ch]">
            {children}
          </div>
        </div>
      </main>
      <Footer />
    </div>
  )
}
