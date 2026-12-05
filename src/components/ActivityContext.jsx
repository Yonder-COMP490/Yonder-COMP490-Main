
/**
 * Class name: ActivityContext
 * Date: 09/20/2026
 * Programmer: Ryan Sommerhauser
 * Description: Manages shared activity data and operations throughout the
 * application. Provides activity state, loading and error information,
 * and functions for creating, updating, deleting, refreshing, and
 * retrieving map marker data for activities.
 */

import {
  createContext,
  useContext,
  useEffect,
  useState,
} from "react";

import ActivityAPI from "../api/ActivityAPI";

const ActivityContext = createContext();

/**
 * Checks whether a valid trip ID has been provided.
 *
 * @param {number|string} tripId the selected trip ID
 * @returns {boolean} whether the ID is valid
 */
function hasValidTripId(tripId) {
  if (
    tripId === null ||
    tripId === undefined ||
    String(tripId).trim() === ""
  ) {
    return false;
  }

  const id = Number(tripId);

  return Number.isInteger(id) && id > 0;
}

export function ActivityProvider({ children, tripId }) {
  const [activities, setActivities] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  /**
   * Reloads activities belonging to the selected trip.
   */
  async function refreshActivities() {
    if (!hasValidTripId(tripId)) {
      throw new Error("A valid trip must be selected.");
    }

    try {
      const data = await ActivityAPI.getAll(tripId);

      setActivities(data);
      setError("");

      return data;
    } catch (err) {
      setError(err.message || "Failed to load activities.");
      throw err;
    }
  }

  /**
   * Loads the correct activities whenever the selected trip changes.
   */
  useEffect(() => {
    let cancelled = false;

    async function loadActivities() {
      setActivities([]);
      setError("");

      if (!hasValidTripId(tripId)) {
        setLoading(false);
        setError("No valid trip selected.");
        return;
      }

      setLoading(true);

      try {
        const data = await ActivityAPI.getAll(tripId);

        if (!cancelled) {
          setActivities(data);
        }
      } catch (err) {
        if (!cancelled) {
          setError(
            err.message || "Failed to load activities."
          );
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    }

    loadActivities();

    return () => {
      cancelled = true;
    };
  }, [tripId]);

  /**
   * Creates an activity for the selected trip.
   */
  async function addActivity(activity) {
    const created = await ActivityAPI.add(
      activity,
      tripId
    );

    setActivities((current) => [
      ...current,
      created,
    ]);

    return created;
  }

  /**
   * Updates an activity belonging to the selected trip.
   */
  async function updateActivity(updatedActivity) {
    const updated = await ActivityAPI.update(
      updatedActivity.id,
      updatedActivity,
      tripId
    );

    setActivities((current) =>
      current.map((activity) =>
        activity.id === updated.id ? updated : activity
      )
    );

    return updated;
  }

  /**
   * Changes the activity's scheduling mode for the selected trip.
   *
   * Updates shared activity state with the scheduling information
   * returned by the backend.
   */
  async function switchScheduleType(id, useFixedDate) {
    const updated = await ActivityAPI.switchScheduleType(
      id,
      useFixedDate,
      tripId
    );

    setActivities((current) =>
      current.map((activity) =>
        activity.id === updated.id ? updated : activity
      )
    );

    return updated;
  }

  /**
   * Moves or resizes an activity while preserving its scheduling mode.
   */
  async function moveActivity(id, date, startTime, endTime) {
    const updated = await ActivityAPI.moveDateTime(
      id,
      date,
      startTime,
      endTime,
      tripId
    );

    setActivities((current) =>
      current.map((activity) =>
        activity.id === updated.id ? updated : activity
      )
    );

    return updated;
  }

  /**
   * Deletes an activity from the selected trip.
   */
  async function removeActivity(id) {
    await ActivityAPI.remove(id, tripId);

    setActivities((current) =>
      current.filter((activity) => activity.id !== id)
    );
  }

  /**
   * Converts activities with coordinates into map markers.
   */
  function getMapMarkers() {
    return activities
      .filter((activity) => {
        const latitude =
          activity.location?.latitude ??
          activity.latitude;

        const longitude =
          activity.location?.longitude ??
          activity.longitude;

        return latitude != null && longitude != null;
      })
      .map((activity) => ({
        id: activity.id,
        type: "activity",
        name:
          activity.description?.name ??
          activity.name ??
          "Activity",
        latitude: Number(
          activity.location?.latitude ??
          activity.latitude
        ),
        longitude: Number(
          activity.location?.longitude ??
          activity.longitude
        ),
      }));
  }

  return (
    <ActivityContext.Provider
      value={{
        tripId,
        activities,
        loading,
        error,
        addActivity,
        updateActivity,
        moveActivity,
        removeActivity,
        switchScheduleType,
        refreshActivities,
        getMapMarkers,
      }}
    >
      {children}
    </ActivityContext.Provider>
  );
}

/**
 * Provides access to the shared activity context.
 *
 * @returns {Object} The activity context containing activity data,
 * loading and error states, and activity management functions.
 */
export function useActivities() {
  return useContext(ActivityContext);
}
