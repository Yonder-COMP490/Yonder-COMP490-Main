import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import AuthAPI from "../api/AuthAPI";

import "./SignUp.css";

function LogIn() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [result, setResult] = useState("");
  const [loading, setLoading] = useState(false);

  const navigate = useNavigate();

  async function handleSubmit(event) {
    event.preventDefault();

    if (loading) return;

    setLoading(true);
    setResult("");

    const userInfo = {
      email,
      password,
    };

    try {
      const response = await AuthAPI.login(userInfo);

      if (!response.accessToken || response.userId == null) {
        throw new Error("Invalid login response");
      }

      sessionStorage.setItem("accessToken", response.accessToken);
      sessionStorage.setItem("userId", String(response.userId));

      navigate("/", { replace: true });
      // setResult(response.message);

    } catch (error) {
      setResult(`Request failed: ${error.message}`);
      console.error(error);
    } finally {
      setLoading(false);
    }

   //  console.log("Received from Java for login:", response.message);
  }

  return (
    <div className="signup-page">
      <div className="signup-container">
        <section className="signup-content">
          <div className="signup-header">
            <Link to="/" className="signup-home-link">
              ✧ Yonder.
            </Link>
          </div>

          <div className="signup-step">
            <h1>Welcome back!</h1>

            <p className="signup-description">
              Sign in and continue your next adventure.
            </p>

            <form onSubmit={handleSubmit}>
              <div className="signup-form-group">
                <label htmlFor="email">Email</label>
                <input
                  id="email"
                  name="email"
                  type="email"
                  value={email}
                  onChange={(event) => setEmail(event.target.value)}
                  autoComplete="email"
                  required
                />
              </div>

              <div className="signup-form-group">
                <label htmlFor="password">Password</label>
                <input
                  id="password"
                  name="password"
                  type="password"
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
                  autoComplete="current-password"
                  required
                />
              </div>

              <button
                type="submit"
                className="signup-primary-button"
                disabled={loading}
              >
                {loading ? "Signing In..." : "Sign In"}
              </button>
            </form>

            {result && (
              <p className="signup-result" role="status">
                {result}
              </p>
            )}

            <p className="signup-switch">
              Don't have an account? <Link to="/signup">Sign Up</Link>
            </p>
          </div>
        </section>

        <aside className="signup-visual">
          <img
            src="/SignUp.webp"
            alt="Travel planning with a map, airplane, and camera"
          />
        </aside>
      </div>
    </div>
  );
}

export default LogIn;
