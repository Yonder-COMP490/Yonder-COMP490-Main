import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import AuthAPI from "../api/AuthAPI";
import "./SignUp.css";

function SignUp() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [result, setResult] = useState("");
  const [loading, setLoading] = useState(false);
  const [step, setStep] = useState(1);
  const navigate = useNavigate();

  const [preferences, setPreferences] = useState({
    museums: 0,
    restaurants: 0,
    beaches: 0,
    parks: 0,
    malls: 0,
  });

  const allPreferencesRated = Object.values(preferences).every(
    (rating) => rating >= 1 && rating <= 5,
  );

  function handleRatingChange(category, rating) {
    setPreferences((previous) => ({ ...previous, [category]: Number(rating) }));
  }

  function handleAccountContinue(event) {
    event.preventDefault();
    setResult("");
    setStep(2);
  }

  async function handleSubmit(event) {
    event.preventDefault();

    if (loading || step !== 3 || !allPreferencesRated) {
      return;
    }

    setLoading(true);
    setResult("");

    const userInfo = {
      email,
      password,
      catBeaches: preferences.beaches,
      catParks: preferences.parks,
      catMalls: preferences.malls,
      catMuseum: preferences.museums,
      catRestaurants: preferences.restaurants,
    };

    try {
      const response = await AuthAPI.register(userInfo);

      if (!response.accessToken || response.userId == null) {
        throw new Error("Invalid registration response");
      }

      // local storage to save tokens for log in / sign up
      sessionStorage.setItem("accessToken", response.accessToken);
      sessionStorage.setItem("userId", String(response.userId));

      // setResult(response.message);
      navigate("/", { replace: true });
      console.log("Received from Java:", response.message);
    } catch (error) {
      setResult(`Request failed: ${error.message}`);
      console.error(error);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="signup-page">
      <div className="signup-container">
        {/* Left side - Sign Up Form */}
        <section className="signup-content">
          {/* header */}
          <div className="signup-header">
            <Link to="/" className="signup-home-link">
              ✧ Yonder.
            </Link>
          </div>

          {/* step 1 - account information */}
          {step === 1 && (
            <div className="signup-step">
              <h1>Sign Up</h1>
              <p className="signup-description">
                Create your account and start planning your next adventure.
              </p>

              {/* Social login - coming next semester */}
              <div className="signup-social">
                <p>Sign up with</p>
                <div className="signup-social-buttons">
                  {[
                    { name: "Google", label: "G" },
                    { name: "Apple", label: "Apple" },
                    { name: "Facebook", label: "f" },
                    { name: "LinkedIn", label: "in" },
                  ].map((provider) => (
                    <button
                      key={provider.name}
                      type="button"
                      className="signup-social-button"
                      aria-label={`Sign up with ${provider.name} (coming soon)`}
                      title={`${provider.name} login coming soon`}
                      disabled
                    >
                      {provider.label}
                    </button>
                  ))}
                </div>
              </div>
              <p className="signup-coming-soon">Coming next semester</p>
              <form onSubmit={handleAccountContinue}>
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
                    autoComplete="new-password"
                    minLength={8}
                    required
                  />
                </div>
                <button type="submit" className="signup-primary-button">
                  Continue
                </button>
              </form>
            </div>
          )}

          {/* step 2 - travel preferences */}
          {step === 2 && (
            <div className="signup-step">
              <h1>Your travel style</h1>
              <p className="signup-description">
                Rate your travel interests from 1 to 5 to help Yoni personalize
                your recommendations.
              </p>
              <div className="signup-preferences">
                {Object.entries(preferences).map(([category, rating]) => (
                  <div key={category} className="signup-preference-row">
                    <label htmlFor={`rating-${category}`}>
                      {category.charAt(0).toUpperCase() + category.slice(1)}
                    </label>
                    <select
                      id={`rating-${category}`}
                      value={rating}
                      onChange={(event) =>
                        handleRatingChange(category, event.target.value)
                      }
                    >
                      <option value={0}>Select rating</option>
                      {[1, 2, 3, 4, 5].map((value) => (
                        <option key={value} value={value}>
                          {value}
                        </option>
                      ))}
                    </select>
                  </div>
                ))}
              </div>

              {/* Navigation */}
              <div className="signup-actions">
                <button
                  type="button"
                  className="signup-secondary-button"
                  //  disabled={!allPreferencesRated}
                  onClick={() => setStep(1)}
                >
                  Back
                </button>
                <button
                  type="button"
                  className="signup-primary-button"
                  disabled={!allPreferencesRated}
                  onClick={() => setStep(3)}
                >
                  Continue
                </button>
              </div>
              <div className="signup-actions"></div>
            </div>
          )}

          {/* step 3 - review & create account */}
          {step === 3 && (
            <div className="signup-step">
              <h1>Ready to Explore?</h1>
              <p className="signup-description">
                Review your information before creating your account.
              </p>

              {/* travel preferences summary */}
              <div className="signup-review">
                <h3>Account Information</h3>
                <p>
                  <strong>Email: </strong>
                  {email}
                </p>
                {Object.entries(preferences).map(([category, rating]) => (
                  <div key={category} className="signup-review-row">
                    <span>
                      {category.charAt(0).toUpperCase() + category.slice(1)}
                    </span>
                    <span>{rating}/5</span>
                  </div>
                ))}
              </div>

              {/* navigation */}
              <div className="signup-actions">
                <button
                  type="button"
                  className="signup-secondary-button"
                  onClick={() => setStep(2)}
                  disabled={loading}
                >
                  Back
                </button>
                <button
                  type="button"
                  className="signup-primary-button"
                  onClick={handleSubmit}
                  disabled={loading}
                >
                  {loading ? "Creating Account..." : "Create Account"}
                </button>
              </div>

              {/* registration response */}
              {result && (
                <p className="signup-result" role="status">
                  {result}
                </p>
              )}
            </div>
          )}
        </section>

        {/* Right side - Travel image */}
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

export default SignUp;
