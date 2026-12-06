
package com.yonder.backend;

import com.yonder.backend.models.Activity;
import com.yonder.backend.models.BudgetItem;
import com.yonder.backend.models.Cost;
import com.yonder.backend.models.Description;
import com.yonder.backend.models.HousingBooking;
import com.yonder.backend.models.Location;
import com.yonder.backend.models.Trip;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages all trips and their associated activities, housing bookings,
 * and budget items.
 *
 * Trips are stored in memory and accessed exclusively through their
 * unique trip IDs. Each trip maintains its own collections and child IDs.
 *
 * @author R. Sommerhauser
 * @author A. Garcia
 * @version 2.0
 */
@Component
public class TripManager {

    /**
     * Stores all trips, indexed by their unique IDs.
     * LinkedHashMap preserves insertion order.
     */
    private final Map<Integer, Trip> trips = new LinkedHashMap<>();

    /**
     * Initializes the trip manager with sample development data.
     */
    public TripManager() {
        Trip sampleTrip = createSampleTrip();
        trips.put(sampleTrip.getId(), sampleTrip);
    }

    // ============================================================
    // SAMPLE DATA
    // ============================================================

    /**
     * Creates a sample trip for development and testing.
     *
     * The sample trip is stored in the same collection as all other trips
     * and has no special behavior.
     *
     * @return the initialized sample trip
     */
    private Trip createSampleTrip() {
        Trip sampleTrip = new Trip(
            1,
            "Japan Trip",
            LocalDate.of(2027, 4, 1),
            10,
            "USD"
        );

        sampleTrip.addActivity(new Activity(
            1,
            new Description(
                "Visit a Kyoto Temple",
                "Visit a temple in Kyoto.",
                "",
                null
            ),
            LocalDate.of(2027, 4, 3),
            LocalTime.of(10, 0),
            LocalTime.of(12, 0),
            new Cost(25.0, "USD"),
            new Location(
                "Kyoto, Japan",
                35.0116,
                135.7681
            )
        ));

        sampleTrip.addHousingBooking(new HousingBooking(
            1,
            new Description(
                "Kyoto Hotel",
                "A sample hotel booking.",
                "",
                null
            ),
            LocalDate.of(2027, 4, 1),
            LocalTime.of(15, 0),
            LocalDate.of(2027, 4, 5),
            LocalTime.of(11, 0),
            new Cost(80.0, "USD"),
            new Location(
                "Kyoto, Japan",
                35.0116,
                135.7681
            )
        ));

        return sampleTrip;
    }

    // ============================================================
    // TRIP MANAGEMENT
    // ============================================================

    /**
     * Returns all trips currently stored in memory.
     *
     * @return a list of trips in insertion order
     */
    public synchronized List<Trip> getTrips() {
        return new ArrayList<>(trips.values());
    }

    /**
     * Retrieves a trip using its unique identifier.
     *
     * @param tripId the ID of the requested trip
     * @return the matching trip, or null if it does not exist
     */
    public synchronized Trip getTripById(int tripId) {
        return trips.get(tripId);
    }

    /**
     * Creates a new trip and assigns its unique identifier.
     *
     * The requested trip's ID is ignored. A new ID is generated based
     * on the IDs currently stored in the collection.
     *
     * @param requested the requested trip information
     * @return the newly created trip
     * @throws IllegalArgumentException if the trip information is invalid
     */
    public synchronized Trip createTrip(Trip requested) {
        if (requested == null ||
            requested.getName() == null ||
            requested.getName().isBlank()) {

            throw new IllegalArgumentException(
                "Trip name is required."
            );
        }

        if (requested.getStartDate() == null) {
            throw new IllegalArgumentException(
                "Trip start date is required."
            );
        }

        if (requested.getDays() < 1) {
            throw new IllegalArgumentException(
                "Trip duration must be at least one day."
            );
        }

        int nextId = trips.keySet()
            .stream()
            .mapToInt(Integer::intValue)
            .max()
            .orElse(0) + 1;

        Trip newTrip = new Trip(
            nextId,
            requested.getName().trim(),
            requested.getStartDate(),
            requested.getDays(),
            requested.getPreferredCurrency()
        );

        newTrip.setLocation(requested.getLocation());
        newTrip.setNumberOfTravelers(
            requested.getNumberOfTravelers()
        );
        newTrip.setTargetBudget(
            requested.getTargetBudget()
        );

        trips.put(newTrip.getId(), newTrip);

        return newTrip;
    }

    /**
     * Updates an existing trip without changing its associated child data.
     *
     * @param tripId the ID of the trip to update
     * @param updated the updated trip information
     * @return the updated trip
     * @throws IllegalArgumentException if the trip does not exist
     *         or the updated information is invalid
     */
    public synchronized Trip updateTrip(
        int tripId,
        Trip updated
    ) {
        Trip selectedTrip = requireTrip(tripId);

        if (updated == null || updated.getId() != tripId) {
            throw new IllegalArgumentException(
                "Trip ID does not match the requested trip."
            );
        }

        if (updated.getName() == null ||
            updated.getName().isBlank()) {

            throw new IllegalArgumentException(
                "Trip name is required."
            );
        }

        if (updated.getStartDate() == null) {
            throw new IllegalArgumentException(
                "Trip start date is required."
            );
        }

        if (updated.getDays() < 1) {
            throw new IllegalArgumentException(
                "Trip must be at least one day long."
            );
        }

        selectedTrip.setName(updated.getName().trim());
        selectedTrip.setStartDate(updated.getStartDate());
        selectedTrip.setPreferredCurrency(
            updated.getPreferredCurrency()
        );
        selectedTrip.setLocation(updated.getLocation());
        selectedTrip.setNumberOfTravelers(
            updated.getNumberOfTravelers()
        );
        selectedTrip.setTargetBudget(
            updated.getTargetBudget()
        );

        selectedTrip.setDaysAndTripSections(
            updated.getDays(),
            updated.getTripSections()
        );

        return selectedTrip;
    }

    /**
     * Deletes a trip and all data associated with it.
     *
     * Any trip can be deleted, including the original sample trip.
     *
     * @param tripId the ID of the trip to delete
     * @return true if the trip was deleted, otherwise false
     */
    public synchronized boolean deleteTrip(int tripId) {
        return trips.remove(tripId) != null;
    }

    // ============================================================
    // ACTIVITY MANAGEMENT
    // ============================================================

    /**
     * Adds an activity to the specified trip.
     *
     * Activity IDs are generated independently within each trip.
     *
     * @param tripId the ID of the trip receiving the activity
     * @param activity the activity to add
     * @return the newly added activity
     * @throws IllegalArgumentException if the trip does not exist
     */
    public synchronized Activity addActivity(
        int tripId,
        Activity activity
    ) {
        Trip selectedTrip = requireTrip(tripId);

        if (activity == null) {
            throw new IllegalArgumentException(
                "Activity information is required."
            );
        }

        int nextId = selectedTrip.getActivities()
            .stream()
            .mapToInt(Activity::getId)
            .max()
            .orElse(0) + 1;

        activity.setId(nextId);
        selectedTrip.addActivity(activity);

        return activity;
    }

    /**
     * Updates an activity within the specified trip.
     *
     * Preserves the activity's existing ID and attaches its scheduling
     * information to the selected trip's start date.
     *
     * @param tripId the ID of the trip containing the activity
     * @param activityId the ID of the activity to update
     * @param updated the replacement activity information
     * @return the updated activity, or null if it does not exist
     * @throws IllegalArgumentException if the trip does not exist
     */
    public synchronized Activity updateActivity(
        int tripId,
        int activityId,
        Activity updated
    ) {
        Trip selectedTrip = requireTrip(tripId);

        if (updated == null) {
            throw new IllegalArgumentException(
                "Activity information is required."
            );
        }

        List<Activity> activities = selectedTrip.getActivities();

        for (int i = 0; i < activities.size(); i++) {
            if (activities.get(i).getId() == activityId) {
                updated.setId(activityId);
                updated.attachToTrip(
                    selectedTrip.getStartDate()
                );

                activities.set(i, updated);

                return updated;
            }
        }

        return null;
    }

    /**
     * Removes an activity from the specified trip.
     *
     * @param tripId the ID of the trip containing the activity
     * @param activityId the ID of the activity to remove
     * @return true if the activity was removed, otherwise false
     * @throws IllegalArgumentException if the trip does not exist
     */
    public synchronized boolean removeActivity(
        int tripId,
        int activityId
    ) {
        Trip selectedTrip = requireTrip(tripId);

        int previousSize = selectedTrip.getActivities().size();

        selectedTrip.removeActivity(activityId);

        return selectedTrip.getActivities().size() < previousSize;
    }

    /**
     * Switches an activity between fixed-date and trip-day scheduling.
     *
     * Uses the selected trip's start date when converting between
     * scheduling methods.
     *
     * @param tripId the ID of the trip containing the activity
     * @param activityId the ID of the activity to update
     * @param useFixedDate true for fixed-date scheduling,
     *                     false for trip-day scheduling
     * @return the updated activity, or null if it does not exist
     * @throws IllegalArgumentException if the trip does not exist
     */
    public synchronized Activity switchActivityScheduleType(
        int tripId,
        int activityId,
        boolean useFixedDate
    ) {
        Trip selectedTrip = requireTrip(tripId);

        for (Activity activity : selectedTrip.getActivities()) {
            if (activity.getId() == activityId) {
                activity.switchScheduleType(
                    useFixedDate,
                    selectedTrip.getStartDate()
                );

                activity.attachToTrip(
                    selectedTrip.getStartDate()
                );

                return activity;
            }
        }

        return null;
    }

    /**
     * Moves or resizes an activity while preserving its scheduling mode.
     *
     * @param tripId the ID of the trip containing the activity
     * @param activityId the ID of the activity to move
     * @param newDate the new calendar date
     * @param newStartTime the new starting time
     * @param newEndTime the new ending time
     * @return the updated activity, or null if it does not exist
     * @throws IllegalArgumentException if the trip does not exist
     */
    public synchronized Activity moveActivity(
        int tripId,
        int activityId,
        LocalDate newDate,
        LocalTime newStartTime,
        LocalTime newEndTime
    ) {
        Trip selectedTrip = requireTrip(tripId);

        for (Activity activity : selectedTrip.getActivities()) {
            if (activity.getId() == activityId) {
                activity.moveDateTime(
                    newDate,
                    newStartTime,
                    newEndTime,
                    selectedTrip.getStartDate()
                );

                return activity;
            }
        }

        return null;
    }

    // ============================================================
    // HOUSING MANAGEMENT
    // ============================================================

    /**
     * Adds a housing booking to the specified trip.
     *
     * Housing IDs are generated independently within each trip.
     *
     * @param tripId the ID of the trip receiving the booking
     * @param housing the housing booking to add
     * @return the newly added housing booking
     * @throws IllegalArgumentException if the trip does not exist
     */
    public synchronized HousingBooking addHousingBooking(
        int tripId,
        HousingBooking housing
    ) {
        Trip selectedTrip = requireTrip(tripId);

        if (housing == null) {
            throw new IllegalArgumentException(
                "Housing information is required."
            );
        }

        int nextId = selectedTrip.getHousingBookings()
            .stream()
            .mapToInt(HousingBooking::getId)
            .max()
            .orElse(0) + 1;

        housing.setId(nextId);
        selectedTrip.addHousingBooking(housing);

        return housing;
    }

    /**
     * Updates a housing booking within the specified trip.
     *
     * Preserves the existing booking ID and refreshes the trip's housing
     * collection through the Trip model.
     *
     * @param tripId the ID of the trip containing the booking
     * @param housingId the ID of the booking to update
     * @param updated the replacement booking information
     * @return the updated booking, or null if it does not exist
     * @throws IllegalArgumentException if the trip does not exist
     */
    public synchronized HousingBooking updateHousingBooking(
        int tripId,
        int housingId,
        HousingBooking updated
    ) {
        Trip selectedTrip = requireTrip(tripId);

        if (updated == null) {
            throw new IllegalArgumentException(
                "Housing information is required."
            );
        }

        List<HousingBooking> bookings =
            selectedTrip.getHousingBookings();

        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).getId() == housingId) {
                updated.setId(housingId);
                bookings.set(i, updated);

                selectedTrip.setHousingBookings(bookings);

                return updated;
            }
        }

        return null;
    }

    /**
     * Removes a housing booking from the specified trip.
     *
     * @param tripId the ID of the trip containing the booking
     * @param housingId the ID of the booking to remove
     * @return true if the booking was removed, otherwise false
     * @throws IllegalArgumentException if the trip does not exist
     */
    public synchronized boolean removeHousingBooking(
        int tripId,
        int housingId
    ) {
        Trip selectedTrip = requireTrip(tripId);

        int previousSize =
            selectedTrip.getHousingBookings().size();

        selectedTrip.removeHousingBooking(housingId);

        return selectedTrip.getHousingBookings().size()
            < previousSize;
    }

    // ============================================================
    // BUDGET MANAGEMENT
    // ============================================================

    /**
     * Adds a budget item to the specified trip.
     *
     * Budget item IDs are generated independently within each trip.
     *
     * @param tripId the ID of the trip receiving the item
     * @param item the budget item to add
     * @return the newly added budget item
     * @throws IllegalArgumentException if the trip does not exist
     */
    public synchronized BudgetItem addBudgetItem(
        int tripId,
        BudgetItem item
    ) {
        Trip selectedTrip = requireTrip(tripId);

        if (item == null) {
            throw new IllegalArgumentException(
                "Budget item information is required."
            );
        }

        int nextId = selectedTrip.getBudgetItems()
            .stream()
            .mapToInt(BudgetItem::getId)
            .max()
            .orElse(0) + 1;

        item.setId(nextId);
        selectedTrip.addBudgetItem(item);

        return item;
    }

    /**
     * Updates a budget item within the specified trip.
     *
     * Preserves the existing budget item ID.
     *
     * @param tripId the ID of the trip containing the item
     * @param itemId the ID of the item to update
     * @param updated the replacement budget item
     * @return the updated item, or null if it does not exist
     * @throws IllegalArgumentException if the trip does not exist
     */
    public synchronized BudgetItem updateBudgetItem(
        int tripId,
        int itemId,
        BudgetItem updated
    ) {
        Trip selectedTrip = requireTrip(tripId);

        if (updated == null) {
            throw new IllegalArgumentException(
                "Budget item information is required."
            );
        }

        List<BudgetItem> items = selectedTrip.getBudgetItems();

        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == itemId) {
                updated.setId(itemId);
                items.set(i, updated);

                return updated;
            }
        }

        return null;
    }

    /**
     * Removes a budget item from the specified trip.
     *
     * @param tripId the ID of the trip containing the item
     * @param itemId the ID of the item to remove
     * @return true if the item was removed, otherwise false
     * @throws IllegalArgumentException if the trip does not exist
     */
    public synchronized boolean removeBudgetItem(
        int tripId,
        int itemId
    ) {
        Trip selectedTrip = requireTrip(tripId);

        int previousSize = selectedTrip.getBudgetItems().size();

        selectedTrip.removeBudgetItem(itemId);

        return selectedTrip.getBudgetItems().size() < previousSize;
    }

    // ============================================================
    // SHARED HELPERS
    // ============================================================

    /**
     * Retrieves a trip or throws an exception if it does not exist.
     *
     * @param tripId the ID of the requested trip
     * @return the matching trip
     * @throws IllegalArgumentException if the trip does not exist
     */
    private Trip requireTrip(int tripId) {
        Trip selectedTrip = trips.get(tripId);

        if (selectedTrip == null) {
            throw new IllegalArgumentException(
                "Trip not found: " + tripId
            );
        }

        return selectedTrip;
    }
}
