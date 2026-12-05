
import { useEffect, useRef, useState } from "react";
import { Link, useNavigate } from "react-router-dom";

import "./Home.css";
import "./Profile.css";

const API_BASE = "http://localhost:8080/api";

export default function Profile() {
  const navigate = useNavigate();
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [isEditing, setIsEditing] = useState(false);
  const [isSaving, setIsSaving] = useState(false);
  const [editError, setEditError] = useState("");
  const [editForm, setEditForm] = useState({
    firstName: "",
    lastName: "",
    bio: "",
  });
  const [avatarFile, setAvatarFile] = useState(null);
  const [avatarPreview, setAvatarPreview] = useState("");
  const avatarPreviewRef = useRef(null);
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

  useEffect(() => () => {
    if (avatarPreviewRef.current) {
      URL.revokeObjectURL(avatarPreviewRef.current);
    }
  }, []);

  function startEditing(event) {
    event.preventDefault();
    setEditForm({
      firstName: profile.firstName || "",
      lastName: profile.lastName || "",
      bio: profile.bio || "",
    });
    setEditError("");
    setIsEditing(true);
  }

  function clearAvatarSelection() {
    if (avatarPreviewRef.current) {
      URL.revokeObjectURL(avatarPreviewRef.current);
      avatarPreviewRef.current = null;
    }
    setAvatarFile(null);
    setAvatarPreview("");
  }

  function selectAvatarFile(file) {
    if (!file) return;
    setEditError("");

    if (!["image/jpeg", "image/png", "image/webp"].includes(file.type)) {
      setEditError("Choose a JPG, PNG, or WebP image.");
      return;
    }
    if (file.size > 5 * 1024 * 1024) {
      setEditError("Choose an image smaller than 5 MB.");
      return;
    }

    if (avatarPreviewRef.current) {
      URL.revokeObjectURL(avatarPreviewRef.current);
    }
    const previewUrl = URL.createObjectURL(file);
    avatarPreviewRef.current = previewUrl;
    setAvatarFile(file);
    setAvatarPreview(previewUrl);
  }

  function handleAvatarDrop(event) {
    event.preventDefault();
    selectAvatarFile(event.dataTransfer.files[0]);
  }

  async function uploadAvatar(file, token) {
    const signatureResponse = await fetch(
      `${API_BASE}/profile/me/avatar-upload-signature`,
      {
        method: "POST",
        headers: { Authorization: `Bearer ${token}` },
      },
    );

    if (!signatureResponse.ok) {
      throw new Error(
        `Could not prepare image upload (HTTP ${signatureResponse.status}).`,
      );
    }

    const signature = await signatureResponse.json();
    const formData = new FormData();
    formData.append("file", file);
    formData.append("api_key", signature.apiKey);
    formData.append("timestamp", String(signature.timestamp));
    formData.append("signature", signature.signature);
    formData.append("folder", signature.folder);
    formData.append("public_id", signature.publicId);
    formData.append("allowed_formats", signature.allowedFormats);
    formData.append("overwrite", String(signature.overwrite));

    const uploadResponse = await fetch(
      `https://api.cloudinary.com/v1_1/${signature.cloudName}/image/upload`,
      { method: "POST", body: formData },
    );
    const uploadResult = await uploadResponse.json();

    if (!uploadResponse.ok) {
      throw new Error(
        uploadResult.error?.message || "Cloudinary image upload failed.",
      );
    }
    if (!uploadResult.secure_url) {
      throw new Error("Cloudinary did not return a secure image URL.");
    }

    return uploadResult.secure_url;
  }

  async function handleProfileSave(event) {
    event.preventDefault();
    const token = sessionStorage.getItem("accessToken");
    if (!token) {
      setEditError("Please sign in to update your profile.");
      return;
    }

    setIsSaving(true);
    setEditError("");
    try {
      const avatarUrl = avatarFile
        ? await uploadAvatar(avatarFile, token)
        : profile.avatarUrl;
      const response = await fetch(`${API_BASE}/profile/me/update`, {
        method: "POST",
        headers: {
          Authorization: `Bearer ${token}`,
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ ...editForm, avatarUrl }),
      });

      if (!response.ok) {
        if (response.status === 401 || response.status === 403) {
          throw new Error("Your session is invalid or expired. Please sign in again.");
        }
        throw new Error(`Could not save your profile (HTTP ${response.status}).`);
      }

      const updatedProfile = await response.json();
      setProfile((currentProfile) => ({
        ...currentProfile,
        firstName: updatedProfile.firstName,
        lastName: updatedProfile.lastName,
        bio: updatedProfile.bio,
        avatarUrl: updatedProfile.avatarUrl,
      }));
      setIsEditing(false);
      clearAvatarSelection();
    } catch (requestError) {
      setEditError(
        requestError instanceof Error
          ? requestError.message
          : "Could not save your profile.",
      );
    } finally {
      setIsSaving(false);
    }
  }

  function cancelEditing() {
    setIsEditing(false);
    setEditError("");
    clearAvatarSelection();
  }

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
            <div className="profile-avatar-column">
              <div className="profile-avatar">
                <img
                  src={avatarPreview || profile.avatarUrl || "/DefaultAvatar.jpg"}
                  alt={
                    avatarPreview
                      ? "Selected profile avatar"
                      : profile.avatarUrl
                        ? "Profile avatar"
                        : "Default profile avatar"
                  }
                />
              </div>
              {isEditing && (
                <label
                  className="profile-image-upload"
                  onDragOver={(event) => event.preventDefault()}
                  onDrop={handleAvatarDrop}
                >
                  <span>
                    {avatarFile
                      ? `${avatarFile.name} selected`
                      : "Drop an image here or choose a file"}
                  </span>
                  <input
                    type="file"
                    accept="image/jpeg,image/png,image/webp"
                    onChange={(event) => {
                      selectAvatarFile(event.target.files[0]);
                      event.target.value = "";
                    }}
                  />
                </label>
              )}
            </div>
            <h1>
              {[isEditing ? editForm.firstName : profile.firstName,
                isEditing ? editForm.lastName : profile.lastName]
                .filter(Boolean)
                .join(" ") || "Your Profile"}
            </h1>
          </div>

          <form className="profile-edit-form" onSubmit={handleProfileSave}>
            <h1>Basic Information</h1>
            <div className="profile-field">
              <p><strong>Name</strong></p>
              {isEditing ? (
                <div className="profile-name-fields">
                  <label>
                    First name
                    <input
                      name="firstName"
                      type="text"
                      maxLength={100}
                      autoComplete="given-name"
                      value={editForm.firstName}
                      onChange={(event) =>
                        setEditForm((current) => ({
                          ...current,
                          firstName: event.target.value,
                        }))
                      }
                    />
                  </label>
                  <label>
                    Last name
                    <input
                      name="lastName"
                      type="text"
                      maxLength={100}
                      autoComplete="family-name"
                      value={editForm.lastName}
                      onChange={(event) =>
                        setEditForm((current) => ({
                          ...current,
                          lastName: event.target.value,
                        }))
                      }
                    />
                  </label>
                </div>
              ) : (
                <p>{[profile.firstName, profile.lastName].filter(Boolean).join(" ") ||
                  "No name added yet."}</p>
              )}
            </div>
            <div className="profile-field">
              <p><strong>Email</strong></p>
              <p>Email: {profile.email}</p>
            </div>
            <div className="profile-field">
              <p><strong>About me</strong></p>
              {isEditing ? (
                <textarea
                  name="bio"
                  rows={4}
                  value={editForm.bio}
                  onChange={(event) =>
                    setEditForm((current) => ({
                      ...current,
                      bio: event.target.value,
                    }))
                  }
                />
              ) : (
                <p>{profile.bio || "No bio added yet."}</p>
              )}
            </div>
            {editError && <p className="profile-edit-error" role="alert">{editError}</p>}
            <div className="profile-edit-actions">
              {isEditing && (
                <button
                  className="profile-cancel-button"
                  type="button"
                  disabled={isSaving}
                  onClick={cancelEditing}
                >
                  Cancel
                </button>
              )}
              <button
                className="blueButton profile-edit-button"
                type={isEditing ? "submit" : "button"}
                disabled={isSaving}
                onClick={isEditing ? undefined : startEditing}
              >
                {isSaving ? "Saving..." : isEditing ? "Save Changes" : "Edit Profile"}
              </button>
            </div>
          </form>
        </main>
      </div>
    </>
  );

}
