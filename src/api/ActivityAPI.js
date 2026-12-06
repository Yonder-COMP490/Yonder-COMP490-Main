
/**
 * Class name: ActivityAPI
 * Date: 10/12/2026
 * Programmer: Ryan Sommerhauser
 * Description: Handles API requests for retrieving, creating, updating,
 * and deleting trip activities. Also supports switching an activity
 * between trip-day and fixed-date scheduling.
 */

const API_BASE = "http://localhost:8080/api/trips";

/**
 * Builds the base URL for a selected trip.
 *
 * @param {number} tripId the selected trip ID
 * @returns {string} the selected trip's API URL
 * @throws {Error} if the trip ID is invalid
 */
function tripUrl(tripId) {
  const id = Number(tripId);

  if (!Number.isInteger(id) || id < 1) {
    throw new Error("A valid trip ID is required.");
  }

  return `${API_BASE}/${id}`;
}

/**
 * Converts frontend activity data into the structure
 * expected by the Java backend.
 */
function serializeActivity(activity) {
  const description =
    activity.description &&
    typeof activity.description === "object"
      ? activity.description
      : {};

  const location = activity.location ?? {};

  return {
    id: activity.id ?? 0,

    description: {
      name: description.name ?? activity.name ?? "",
      description:
        description.description ??
        (typeof activity.description === "string"
          ? activity.description
          : ""),
      notes: description.notes ?? activity.notes ?? "",
      picture: description.picture ?? activity.picture ?? null,
    },

    location: {
      readableAddress:
        location.readableAddress ??
        activity.readableAddress ??
        null,
      latitude:
        location.latitude ??
        activity.latitude ??
        null,
      longitude:
        location.longitude ??
        activity.longitude ??
        null,
    },

    active: activity.active ?? true,

    tripDay: activity.tripDay ?? null,
    date: activity.date ?? null,

    startTime: activity.startTime ?? null,
    endTime: activity.endTime ?? null,

    cost: {
      lowerEnd: activity.cost?.lowerEnd ?? 0,
      upperEnd:
        activity.cost?.upperEnd ??
        activity.cost?.lowerEnd ??
        0,
      currency: activity.cost?.currency ?? "USD",
    },
  };
}

class ActivityAPI {
  /**
   * Retrieves activities belonging to a selected trip.
   *
   * @param {number} tripId the selected trip ID
   * @returns {Promise<Array>} the trip's activities
   */
  async getAll(tripId) {
    const response = await fetch(tripUrl(tripId));

    if (!response.ok) {
      throw new Error(
        `Failed to load activities (${response.status}).`
      );
    }

    const trip = await response.json();

    return trip.activities ?? [];
  }

  /**
   * Adds an activity to a selected trip.
   *
   * @param {Object} activity the activity to create
   * @param {number} tripId the selected trip ID
   * @returns {Promise<Object>} the created activity
   */
  async add(activity, tripId) {
    const response = await fetch(
      `${tripUrl(tripId)}/activities`,
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(serializeActivity(activity)),
      }
    );

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to add activity (${response.status}): ${details}`
      );
    }

    return response.json();
  }

  /**
   * Updates an activity belonging to a selected trip.
   *
   * @param {number} id the activity ID
   * @param {Object} activity the updated activity
   * @param {number} tripId the selected trip ID
   * @returns {Promise<Object>} the updated activity
   */
  async update(id, activity, tripId) {
    const response = await fetch(
      `${tripUrl(tripId)}/activities/${id}`,
      {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          ...serializeActivity(activity),
          id,
        }),
      }
    );

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to update activity (${response.status}): ${details}`
      );
    }

    return response.json();
  }

  /**
   * Deletes an activity from a selected trip.
   *
   * @param {number} id the activity ID
   * @param {number} tripId the selected trip ID
   */
  async remove(id, tripId) {
    const response = await fetch(
      `${tripUrl(tripId)}/activities/${id}`,
      {
        method: "DELETE",
      }
    );

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to remove activity (${response.status}): ${details}`
      );
    }
  }

  /**
   * Changes an activity's scheduling mode for the selected trip.
   *
   * @param {number} id the activity ID
   * @param {boolean} useFixedDate true for fixed-date scheduling,
   * false for trip-day scheduling
   * @param {number} tripId the selected trip ID
   * @returns {Promise<Object>} the updated activity
   */
  async switchScheduleType(id, useFixedDate, tripId) {
    const params = new URLSearchParams({
      useFixedDate: String(useFixedDate),
    });

    const response = await fetch(
      `${tripUrl(tripId)}/activities/${id}/schedule-type?${params}`,
      {
        method: "PATCH",
      }
    );

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to switch activity schedule (${response.status}): ${details}`
      );
    }

    return response.json();
  }

  /**
   * Moves or resizes an activity while preserving its scheduling mode.
   *
   * @param {number} id the activity ID
   * @param {string} date the new calendar date
   * @param {string} startTime the new starting time
   * @param {string} endTime the new ending time
   * @param {number} tripId the selected trip ID
   * @returns {Promise<Object>} the updated activity
   */
  async moveDateTime(id, date, startTime, endTime, tripId) {
    const params = new URLSearchParams({
      date,
      startTime,
      endTime,
    });

    const response = await fetch(
      `${tripUrl(tripId)}/activities/${id}/schedule?${params}`,
      {
        method: "PATCH",
      }
    );

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to move activity (${response.status}): ${details}`
      );
    }

    return response.json();
  }
}

export default new ActivityAPI();
