/**
 * Class name: TripCoverImage
 * Date: 12/05/2026
 * Programmer: Alejandro Rivera
 * Description: Shows a trip's cover photo. The photo is the main Google Maps
 * (Places API) photo for the trip's location, so changing the location in
 * Trip Settings changes the cover photo on the Home page too.
 */
import { useEffect, useState } from "react";
import { getPlacePhoto } from "../api/PlacePhotoAPI";

/**
 * @param {Object} props
 * @param {string} props.location - The trip's location, like "Rome, Italy".
 * @param {string} props.fallback - Picture to show when Google has no photo.
 * @param {string} props.alt - Text for screen readers.
 * @param {string} [props.className] - Optional class for the <img>.
 */
export default function TripCoverImage({ location, fallback, alt, className }) {
  const searchText = (location || "").trim();

  // Remember which location the photo belongs to, so an old photo isn't shown
  // after the location changes
  const [found, setFound] = useState({ searchText: "", photoUrl: null });

  useEffect(() => {
    if (!searchText) return;

    // Wait a moment so typing in Trip Settings doesn't search on every key
    let cancelled = false;
    const timer = setTimeout(() => {
      getPlacePhoto(searchText)
        .then((photoUrl) => {
          if (!cancelled) setFound({ searchText, photoUrl });
        })
        .catch(() => {
          if (!cancelled) setFound({ searchText, photoUrl: null });
        });
    }, 400);

    return () => {
      cancelled = true;
      clearTimeout(timer);
    };
  }, [searchText]);

  const googlePhoto = found.searchText === searchText ? found.photoUrl : null;

  return (
    <img
      className={className}
      src={googlePhoto || fallback}
      alt={alt}
      loading="lazy"
    />
  );
}
