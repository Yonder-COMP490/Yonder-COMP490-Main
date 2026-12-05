/**
 * Class name: BudgetAPI
 * Date: 12/2/2026
 * Programmer: Ryan Sommerhauser
 * Description: Handles API requests for retrieving budget summaries
 * and creating, updating, and deleting individual budget items.
 * Serializes budget item data before sending it to the backend.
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
 * Validates a budget item ID.
 *
 * @param {number|string} id - The budget item ID.
 * @returns {number} The validated ID.
 * @throws {Error} If the ID is invalid.
 */
function validateBudgetItemId(id) {
  const itemId = Number(id);

  if (!Number.isInteger(itemId) || itemId < 1) {
    throw new Error("A valid budget item ID is required.");
  }

  return itemId;
}

/**
 * Converts a budget item into the format expected by the backend.
 *
 * Supplies default values for missing IDs, costs, currencies,
 * and durations.
 *
 * @param {Object} item - The budget item to serialize.
 * @returns {Object} The formatted budget item data.
 */
function serializeBudgetItem(item) {
  return {
    id: item.id ?? 0,
    name: item.name,
    cost: {
      lowerEnd: item.cost?.lowerEnd ?? 0,
      upperEnd:
        item.cost?.upperEnd ??
        item.cost?.lowerEnd ??
        0,
      currency: item.cost?.currency ?? "USD",
    },
    days: item.days ?? 1,
  };
}

class BudgetAPI {
  /**
   * Retrieves the calculated budget summary for a selected trip.
   *
   * @param {number|string} tripId - The selected trip ID.
   * @returns {Promise<Object>} The calculated budget summary.
   * @throws {Error} If the request fails or the trip ID is invalid.
   */
  async getSummary(tripId) {
    const response = await fetch(`${tripUrl(tripId)}/budget`);

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to load budget (${response.status}): ${details}`
      );
    }

    return response.json();
  }

  /**
   * Adds a budget item to a selected trip.
   *
   * @param {Object} item - The budget item to add.
   * @param {number|string} tripId - The selected trip ID.
   * @returns {Promise<Object>} The created budget item.
   * @throws {Error} If the request fails or the trip ID is invalid.
   */
  async add(item, tripId) {
    const response = await fetch(
      `${tripUrl(tripId)}/budget-items`,
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(serializeBudgetItem(item)),
      }
    );

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to add budget item (${response.status}): ${details}`
      );
    }

    return response.json();
  }

  /**
   * Updates a budget item belonging to a selected trip.
   *
   * @param {number|string} id - The budget item ID.
   * @param {Object} item - The updated budget item.
   * @param {number|string} tripId - The selected trip ID.
   * @returns {Promise<Object>} The updated budget item.
   * @throws {Error} If the request fails or an ID is invalid.
   */
  async update(id, item, tripId) {
    const itemId = validateBudgetItemId(id);

    const response = await fetch(
      `${tripUrl(tripId)}/budget-items/${itemId}`,
      {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          ...serializeBudgetItem(item),
          id: itemId,
        }),
      }
    );

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to update budget item (${response.status}): ${details}`
      );
    }

    return response.json();
  }

  /**
   * Deletes a budget item from a selected trip.
   *
   * @param {number|string} id - The budget item ID.
   * @param {number|string} tripId - The selected trip ID.
   * @returns {Promise<void>}
   * @throws {Error} If the request fails or an ID is invalid.
   */
  async remove(id, tripId) {
    const itemId = validateBudgetItemId(id);

    const response = await fetch(
      `${tripUrl(tripId)}/budget-items/${itemId}`,
      {
        method: "DELETE",
      }
    );

    if (!response.ok) {
      const details = await response.text();

      throw new Error(
        `Failed to remove budget item (${response.status}): ${details}`
      );
    }
  }
}

export default new BudgetAPI();