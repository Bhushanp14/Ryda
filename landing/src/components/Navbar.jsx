export default function Navbar() {
  return (
    <nav className="ryda-nav">
      <div className="w">
        <a className="logo" href="#">
            <img src="/ryda-icon.png" alt="Ryda Logo" />RYDA
        </a>
        <ul>
          <li>
            <a href="#features">Features</a>
          </li>
          <li>
            <a href="#demo">Demo</a>
          </li>
          <li>
            <a href="#club-live-map">Clubs</a>
          </li>
          <li>
            <a href="#studio">Share Studio</a>
          </li>
          <li>
            <a href="#faq">FAQ</a>
          </li>
        </ul>
        <a className="btn" href="#beta">
          Join the Beta
        </a>
      </div>
    </nav>
  )
}
