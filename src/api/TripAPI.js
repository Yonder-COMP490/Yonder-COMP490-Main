/**
 * Class name: TripAPI
 * Date: 12/2/2026
 * Programmer: Ryan Sommerhauser
 * Description: Handles API requests for listing, retrieving, creating,
 * updating, and deleting trips. Serializes trip data, including its
 * associated trip sections, before sending updates to the backend.
 */

const API_URL = "http://localhost:8080/api/trips";

/**
 * Validates a trip ID and returns its trip-specific API URL.
 *
 * @param {number|string} tripId - The selected trip ID.
 * @returns {string} The trip-specific API URL.
 * @throws {Error} If the trip ID is invalid.
 */
function tripUrl(tripId) {
  const id = Number(tripId);

  if (!Number.isInteger(id) || id < 1) {
    throw new Error("A valid trip ID is required.");
  }

  return `${API_URL}/${id}`;
}

/**
 * Converts a trip object into the format expected by the backend.
 *
 * Includes the trip's basic information and associated trip sections.
 * Missing section coordinates are converted to null.
 *
 * @param {Object} trip - The trip object to serialize.
 * @returns {Object} The formatted trip data.
 */
function serializeTrip(trip) {
  return {
    id: trip.id,
    name: trip.name,
    startDate: trip.startDate,
    days: trip.days,
    preferredCurrency: trip.preferredCurrency,
    location: trip.location ?? "",
    numberOfTravelers: trip.numberOfTravelers ?? 1,
    targetBudget: trip.targetBudget ?? 0,

    tripSections: (trip.tripSections ?? []).map((section) => ({
      id: section.id,
      name: section.name,
      days: section.days,
      hexColor: section.hexColor,
      latitude: section.latitude ?? null,
      longitude: section.longitude ?? null,
    })),
  };
}

class TripAPI {
  /**
   * Retrieves all trips from the backend.
   *
   * @returns {Promise<Array>} A promise containing the trips.
   * @throws {Error} If the request fails.
   */
  async getAll() {
    const response = await fetch(API_URL);

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to load trips (${response.status}): ${details}`
      );
    }

    return response.json();
  }

  /**
   * Retrieves a specific trip by its ID.
   *
   * @param {number|string} tripId - The selected trip ID.
   * @returns {Promise<Object>} A promise containing the trip.
   * @throws {Error} If the request fails or the ID is invalid.
   */
  async getById(tripId) {
    const response = await fetch(tripUrl(tripId));

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to load trip (${response.status}): ${details}`
      );
    }

    return response.json();
  }

  /**
   * Creates a new trip.
   *
   * The request must match the backend CreateTripRequest structure.
   *
   * @param {Object} request - The trip creation request.
   * @returns {Promise<Object>} A promise containing the created trip.
   * @throws {Error} If the request fails.
   */
  async create(request) {
    const response = await fetch(API_URL, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(request),
    });

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to create trip (${response.status}): ${details}`
      );
    }

    return response.json();
  }

  /**
   * Updates a trip using its unique identifier.
   *
   * @param {Object} trip - The updated trip information.
   * @returns {Promise<Object>} A promise containing the updated trip.
   * @throws {Error} If the trip ID is invalid or the request fails.
   */
  async update(trip) {
    const response = await fetch(tripUrl(trip?.id), {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(serializeTrip(trip)),
    });

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to update trip (${response.status}): ${details}`
      );
    }

    return response.json();
  }

  /**
   * Deletes a trip by its ID.
   *
   * @param {number|string} tripId - The ID of the trip to delete.
   * @returns {Promise<void>}
   * @throws {Error} If the request fails or the ID is invalid.
   */
  async delete(tripId) {
    const response = await fetch(tripUrl(tripId), {
      method: "DELETE",
    });

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to delete trip (${response.status}): ${details}`
      );
    }
  }
}

export default new TripAPI();