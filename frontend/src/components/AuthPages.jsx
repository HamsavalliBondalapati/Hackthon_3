import { useState } from "react";
import { authApi } from "../api";

export function LoginPage({ onAuthSuccess, goRegister }) {
  const [email, setEmail] = useState("student@eduassess.com");
  const [password, setPassword] = useState("Student@123");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      const res = await authApi.login({ email, password });
      onAuthSuccess(res.data);
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Unable to reach Auth Service via API Gateway (localhost:8080)."
      );
    } finally {
      setLoading(false);
    }
  };

  const quickFill = (role) => {
    setError("");
    if (role === "ADMIN") {
      setEmail("admin@eduassess.com");
      setPassword("Admin@123");
    } else {
      setEmail("student@eduassess.com");
      setPassword("Student@123");
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="brand">
          <div className="brand-logo">E</div>
          <div>
            <span>EduAssess</span>
            <small className="brand-sub">Distributed Online Examination</small>
          </div>
        </div>

        <div className="auth-heading">
          <h1>Sign In</h1>
          <p>Authenticated via Auth Service &amp; JWT API Gateway</p>
        </div>

        <div className="quick-demo-row">
          <button
            type="button"
            className="chip-button"
            onClick={() => quickFill("STUDENT")}
          >
            Fill Student Demo
          </button>
          <button
            type="button"
            className="chip-button"
            onClick={() => quickFill("ADMIN")}
          >
            Fill Admin Demo
          </button>
        </div>

        {error && <div className="alert-error">{error}</div>}

        <form onSubmit={handleSubmit}>
          <label>Email Address</label>
          <input
            type="email"
            placeholder="Enter your email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />

          <label>Password</label>
          <input
            type="password"
            placeholder="Enter password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />

          <button type="submit" className="primary-button full" disabled={loading}>
            {loading ? "Authenticating..." : "Sign In with JWT"}
          </button>
        </form>

        <div className="auth-footer">
          <span>Don&apos;t have an account?</span>
          <button type="button" className="text-button" onClick={goRegister}>
            Create Account
          </button>
        </div>

        <div className="demo-box">
          <strong>Seeded Accounts (PostgreSQL)</strong>
          <p>
            Student: <code>student@eduassess.com</code> / <code>Student@123</code>
            <br />
            Admin: <code>admin@eduassess.com</code> / <code>Admin@123</code>
          </p>
        </div>
      </div>
    </div>
  );
}

export function RegisterPage({ onAuthSuccess, goLogin }) {
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [role, setRole] = useState("STUDENT");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");

    if (password.length < 6) {
      setError("Password must be at least 6 characters.");
      return;
    }
    if (password !== confirmPassword) {
      setError("Passwords do not match.");
      return;
    }

    setLoading(true);
    try {
      const res = await authApi.register({ name, email, password, role });
      onAuthSuccess(res.data);
    } catch (err) {
      setError(err.response?.data?.message || "Registration failed.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="brand">
          <div className="brand-logo">E</div>
          <div>
            <span>EduAssess</span>
            <small className="brand-sub">Distributed Online Examination</small>
          </div>
        </div>

        <div className="auth-heading">
          <h1>Create Account</h1>
          <p>Register with Auth Service to receive a signed JWT</p>
        </div>

        {error && <div className="alert-error">{error}</div>}

        <form onSubmit={handleSubmit}>
          <label>Full Name</label>
          <input
            type="text"
            placeholder="Enter full name"
            value={name}
            onChange={(e) => setName(e.target.value)}
            required
          />

          <label>Email Address</label>
          <input
            type="email"
            placeholder="Enter email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />

          <label>Account Role</label>
          <select value={role} onChange={(e) => setRole(e.target.value)}>
            <option value="STUDENT">Student</option>
            <option value="ADMIN">Administrator</option>
          </select>

          <label>Password</label>
          <input
            type="password"
            placeholder="Minimum 6 characters"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />

          <label>Confirm Password</label>
          <input
            type="password"
            placeholder="Confirm password"
            value={confirmPassword}
            onChange={(e) => setConfirmPassword(e.target.value)}
            required
          />

          <button type="submit" className="primary-button full" disabled={loading}>
            {loading ? "Registering..." : "Create Account"}
          </button>
        </form>

        <div className="auth-footer">
          <span>Already have an account?</span>
          <button type="button" className="text-button" onClick={goLogin}>
            Sign In
          </button>
        </div>
      </div>
    </div>
  );
}
