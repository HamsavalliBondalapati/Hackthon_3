export default function Navbar({ user, activeTab, setActiveTab, onLogout }) {
  const isAdmin = user?.role?.toUpperCase() === "ADMIN";

  return (
    <header className="navbar">
      <div className="navbar-left">
        <div className="brand" onClick={() => setActiveTab("home")} style={{ cursor: "pointer" }}>
          <div className="brand-logo">E</div>
          <div>
            <span>EduAssess</span>
            <small className="brand-sub">Global Assessment Engine</small>
          </div>
        </div>

        <nav className="nav-tabs">
          <button
            className={activeTab === "home" ? "nav-tab active" : "nav-tab"}
            onClick={() => setActiveTab("home")}
          >
            {isAdmin ? "Admin Console" : "Student Portal"}
          </button>
          <button
            className={activeTab === "system" ? "nav-tab active" : "nav-tab"}
            onClick={() => setActiveTab("system")}
          >
            Microservices &amp; Load Balancing
          </button>
        </nav>
      </div>

      <div className="navbar-right">
        <div className="gateway-pill" title="Connected to Spring Cloud API Gateway">
          <span className="pulse-dot" />
          Gateway :8080
        </div>

        <div className="user-info">
          <strong>{user?.name}</strong>
          <small>
            {isAdmin ? "Administrator" : "Student"} • {user?.email}
          </small>
        </div>

        <button className="logout-button" onClick={onLogout}>
          Logout
        </button>
      </div>
    </header>
  );
}
