import { Link } from 'react-router-dom'

export default function Navbar() {
  return (
    <nav className="ryda-nav">
      <div className="w">
        <Link className="logo" to="/">
          <img src="/ryda-icon.png" alt="Ryda Logo" />RYDA
        </Link>
        <ul>
          <li>
            <a href="/#features">Features</a>
          </li>
          <li>
            <a href="/#demo">Demo</a>
          </li>
          <li>
            <a href="/#club-live-map">Clubs</a>
          </li>
          <li>
            <Link to="/beta">Setup Guide</Link>
          </li>
          <li>
            <Link to="/help">Help</Link>
          </li>
        </ul>
        <a className="btn" href="/#beta">
          Join the Beta
        </a>
      </div>
    </nav>
  )
}
