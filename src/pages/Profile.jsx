
import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";

import "./Home.css";
import "./Profile.css";

const API_BASE = "http://localhost:8080/api";

export default function Profile() {
  const navigate = useNavigate();
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [profileOpen, setProfileOpen] = useState(false);
  const [isLoggedIn, setIsLoggedIn] = useState(() =>
    Boolean(sessionStorage.getItem("accessToken")),
  );
  useEffect(() => {// Create an AbortController to allow us to cancel the fetch request if the component unmounts(user clicks away from the profile page) before the request completes. 
    const controller = new AbortController();

    async function loadProfile() {// Get the access token from session storage. If there is no token, set an error message and stop loading.
      const token = sessionStorage.getItem("accessToken");

      if (!token) { // If there is no token, set an error message and stop loading.
        setError("Please sign in to view your profile.");
        setLoading(false);
        return;
      }

      try { // Fetch the profile data using profile/me endpoint, which only requieres the users (valid) JWT.
        const response = await fetch(`${API_BASE}/profile/me`, {
          headers: {
            Authorization: `Bearer ${token}`,
          },
          signal: controller.signal,
        });

        if (!response.ok) { // If the response is not ok, check the status code and throw an appropriate error message.
          if (response.status === 401 || response.status === 403) {
            throw new Error("Your session is invalid or expired. Please sign in again.");
          }
          if (response.status === 404) { //Shouldnt happen, since each user should have its own profile once created, but just in case.
            throw new Error("No profile was found for this account.");
          }
          throw new Error(`Could not load profile (HTTP ${response.status}).`);
        }

        setProfile(await response.json()); // Set the profile state to the response data, ProfileRespose, which should contain the user profile information in json format.
      } catch (requestError) {
        if (requestError instanceof Error && requestError.name === "AbortError") {
          return;
        }
        setError(
          requestError instanceof Error
            ? requestError.message
            : "Could not load your profile.",
        );
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      }
    }

    loadProfile();// Call the loadProfile function to fetch the profile data when the component mounts.
    return () => controller.abort();
  }, []);

    //This part is copied from the home.jsx, so the navigation is the same. It would be better to set it up as a component that both use so any changes would be made to both, but I dont want to mess too much with Home for now.
  function handleLogout() {
    sessionStorage.removeItem("accessToken");
    sessionStorage.removeItem("userId");
    setIsLoggedIn(false);
    setProfileOpen(false);
    navigate("/");
  }

  
  //const displayName = username || "Traveler";
  const displayName = "Traveler";
   
  //Mostly copy from yonder-home, as I wanted to have the same navigation bar on top.
      
  const header = ( 
    <header className="home-header">
      <div className="home-header-inner">
        <Link to="/" className="home-logo">
          <span className="home-logo-symbol">✧</span>
          Yonder<span className="home-logo-period">.</span>
        </Link>

        <nav className="home-navigation" aria-label="Main navigation">
          <Link to="/">Home</Link>
          <Link to="/#my-trips">My trips</Link>
          <Link to="/#inspiration">Explore</Link>
        </nav>

        <div className="home-account">
          {isLoggedIn ? (
            <>
              <span className="home-username">{displayName}</span>
              <button
                type="button"
                className="home-profile-button"
                aria-label="Account menu"
                aria-expanded={profileOpen}
                onClick={() => setProfileOpen((open) => !open)}
              >
                ☰
              </button>
              {profileOpen && (
                <div className="home-profile-menu">
                  <button
                    type="button"
                    onClick={() => {
                      setProfileOpen(false);
                      navigate("/profile");
                    }}
                  >
                    My Profile
                  </button>
                  <button type="button" onClick={handleLogout}>
                    Log Out
                  </button>
                </div>
              )}
            </>
          ) : (
            <div className="home-auth-buttons">
              <Link to="/signup">Sign Up</Link>
              <span className="home-auth-divider">|</span>
              <Link to="/login">Sign In</Link>
            </div>
          )}
        </div>
      </div>
    </header>
    ); //end of navigation copy.  
   
  if (loading) {// If the profile data is still loading, display a loading message.
    return (
      <>
        <div className="yonder-profile"> 
            {header}
            <main className="profile">
            <p>Loading profile...</p>
            </main>
        </div>
      </>
    );
  }

  if (error) { // If there was an error loading the profile data, display the error message.
    return (
      <>
        <div className="yonder-profile"> 
            {header}
            <main className="profile">
            <p role="alert">{error}</p>
            </main>
        </div>
      </>
    );
  }

  if (!profile) {
    return (
      <>
      <div className="yonder-profile"> 
        {header}
        <main className="profile">
          <p>No profile data is available.</p>
        </main>
      </div>
      </>
    );
  }

  return (
    <>
      <div className="yonder-profile"> 
        {header}
        <main className="profile">
        <div className="profile-heading">
            <div className="profile-avatar">
              <img
                src={profile.avatarUrl || "/DefaultAvatar.jpg"} //image under public
                alt={profile.avatarUrl ? "Profile avatar" : "Default profile avatar"}
              />
            </div>
          <h1>
              {[profile.firstName, profile.lastName].filter(Boolean).join(" ") ||
              "Your Profile"}
          </h1>
          
        </div>
            <h1>Basic Information</h1>
            <div>
                <p><strong>Name</strong></p>
                <p>{[profile.firstName, profile.lastName].filter(Boolean).join(" ")||
                "No name added yet." }</p>
            </div>
            <div>
                <p><strong>Email</strong></p>            
                <p>Email: {profile.email}</p>
            </div>
            <div>
                <p><strong>About me</strong></p>
                <p>{profile.bio || "No bio added yet."}</p>
            </div>
            <button className="blueButton profile-edit-button" type="button">
              Edit Profile
            </button>
        
        </main>
      </div>
    </>
  );

}
