/**
 * Class name: HousingAPI
 * Date: 12/2/2026
 * Programmer: Ryan Sommerhauser
 * Description: Handles API requests for retrieving, creating, updating,
 * and deleting housing bookings. Serializes housing data to match the
 * backend model and supports both trip-section and fixed-date scheduling.
 */

const API_BASE = "http://localhost:8080/api/trips";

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

  return `${API_BASE}/${id}`;
}

/**
 * Validates a housing booking ID.
 *
 * @param {number|string} id - The housing booking ID.
 * @returns {number} The validated ID.
 * @throws {Error} If the ID is invalid.
 */
function validateHousingId(id) {
  const housingId = Number(id);

  if (!Number.isInteger(housingId) || housingId < 1) {
    throw new Error("A valid housing ID is required.");
  }

  return housingId;
}

/**
 * Converts frontend housing data into the structure
 * expected by the backend HousingBooking model.
 *
 * @param {Object} housing - The housing booking to serialize.
 * @returns {Object} The formatted housing booking data.
 */
function serializeHousing(housing) {
  const description =
    housing.description &&
    typeof housing.description === "object"
      ? housing.description
      : {};

  const location = housing.location ?? {};

  const tripSectionId = housing.tripSectionId ?? null;
  const usesTripSection = tripSectionId !== null;

  const fixedCheckInDate = usesTripSection
    ? null
    : housing.fixedCheckInDate ??
      housing.checkInDate ??
      null;

  const checkOutDate = housing.checkOutDate ?? null;

  const calculatedNights =
    fixedCheckInDate && checkOutDate
      ? Math.max(
          0,
          Math.round(
            (Date.parse(`${checkOutDate}T00:00:00Z`) -
              Date.parse(`${fixedCheckInDate}T00:00:00Z`)) /
              86400000
          )
        )
      : 0;

  return {
    id: housing.id ?? 0,

    description: {
      name: description.name ?? housing.name ?? "",
      description:
        description.description ??
        (typeof housing.description === "string"
          ? housing.description
          : ""),
      notes: description.notes ?? housing.notes ?? "",
      picture: description.picture ?? housing.picture ?? null,
    },

    location: {
      readableAddress:
        location.readableAddress ??
        housing.readableAddress ??
        null,
      latitude:
        location.latitude ??
        housing.latitude ??
        null,
      longitude:
        location.longitude ??
        housing.longitude ??
        null,
    },

    active: housing.active ?? true,

    tripSectionId,
    fixedCheckInDate,

    checkInTime: housing.checkInTime ?? null,
    checkOutTime: housing.checkOutTime ?? null,

    // Fixed-date bookings store their own duration.
    // Section-based bookings calculate their duration
    // from the assigned TripSection.
    ...(usesTripSection
      ? {}
      : {
          nights: housing.nights ?? calculatedNights,
        }),

    costPerDay: {
      lowerEnd: housing.costPerDay?.lowerEnd ?? 0,
      upperEnd:
        housing.costPerDay?.upperEnd ??
        housing.costPerDay?.lowerEnd ??
        0,
      currency: housing.costPerDay?.currency ?? "USD",
    },
  };
}

class HousingAPI {
  /**
   * Retrieves housing bookings for a selected trip.
   *
   * @param {number|string} tripId - The selected trip ID.
   * @returns {Promise<Array>} The trip's housing bookings.
   * @throws {Error} If the request fails or the trip ID is invalid.
   */
  async getAll(tripId) {
    const response = await fetch(tripUrl(tripId));

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to load housing bookings (${response.status}): ${details}`
      );
    }

    const trip = await response.json();
    return trip.housingBookings ?? [];
  }

  /**
   * Adds a housing booking to a selected trip.
   *
   * @param {Object} housing - The housing booking to add.
   * @param {number|string} tripId - The selected trip ID.
   * @returns {Promise<Object>} The created housing booking.
   * @throws {Error} If the request fails or the trip ID is invalid.
   */
  async add(housing, tripId) {
    const response = await fetch(`${tripUrl(tripId)}/housing`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(serializeHousing(housing)),
    });

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to add housing (${response.status}): ${details}`
      );
    }

    return response.json();
  }

  /**
   * Updates a housing booking in a selected trip.
   *
   * @param {number|string} id - The housing booking ID.
   * @param {Object} housing - The updated housing booking.
   * @param {number|string} tripId - The selected trip ID.
   * @returns {Promise<Object>} The updated housing booking.
   * @throws {Error} If the request fails or an ID is invalid.
   */
  async update(id, housing, tripId) {
    const housingId = validateHousingId(id);

    const response = await fetch(
      `${tripUrl(tripId)}/housing/${housingId}`,
      {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          ...serializeHousing(housing),
          id: housingId,
        }),
      }
    );

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to update housing (${response.status}): ${details}`
      );
    }

    return response.json();
  }

  /**
   * Deletes a housing booking from a selected trip.
   *
   * @param {number|string} id - The housing booking ID.
   * @param {number|string} tripId - The selected trip ID.
   * @returns {Promise<void>}
   * @throws {Error} If the request fails or an ID is invalid.
   */
  async remove(id, tripId) {
    const housingId = validateHousingId(id);

    const response = await fetch(
      `${tripUrl(tripId)}/housing/${housingId}`,
      {
        method: "DELETE",
      }
    );

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to remove housing (${response.status}): ${details}`
      );
    }
  }
}

export default new HousingAPI();