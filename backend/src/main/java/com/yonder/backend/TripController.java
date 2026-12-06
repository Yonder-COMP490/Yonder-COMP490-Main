
package com.yonder.backend;

import com.yonder.backend.models.Activity;
import com.yonder.backend.models.BudgetItem;
import com.yonder.backend.models.BudgetSummary;
import com.yonder.backend.models.HousingBooking;
import com.yonder.backend.models.Trip;
import com.yonder.backend.services.BudgetService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.temporal.ChronoUnit;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Provides REST endpoints for managing multiple trips and their
 * associated activities, housing bookings, and budgets.
 *
 * All operations on an individual trip are scoped by its trip ID.
 * Budget calculations are delegated to BudgetService.
 *
 * @author R. Sommerhauser
 * @author A. Garcia
 * @version 2.0
 */
@RestController
@CrossOrigin(
    origins = "http://localhost:5173",
    allowedHeaders = "*",
    methods = {
        RequestMethod.GET,
        RequestMethod.POST,
        RequestMethod.PUT,
        RequestMethod.PATCH,
        RequestMethod.DELETE,
        RequestMethod.OPTIONS
    }
)
public class TripController {

    private final TripManager tripManager;
    private final BudgetService budgetService;

    public TripController(
        TripManager tripManager,
        BudgetService budgetService
    ) {
        this.tripManager = tripManager;
        this.budgetService = budgetService;
    }

    // ============================================================
    // TRIP COLLECTION ENDPOINTS
    // ============================================================

    /**
     * Returns all trips currently stored by the trip manager.
     *
     * @return all available trips
     */
    @GetMapping("/api/trips")
    public List<Trip> getTrips() {
        return tripManager.getTrips();
    }

    /**
     * Creates a new trip using its submitted name, dates, and currency.
     *
     * Converts the inclusive start/end date range into a duration in days.
     *
     * @param request the requested trip information
     * @return the newly created trip
     * @throws ResponseStatusException if the request or date range is invalid
     */
    @PostMapping("/api/trips")
    @ResponseStatus(HttpStatus.CREATED)
    public Trip createTrip(
        @RequestBody CreateTripRequest request
    ) {
        if (request == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Trip information is required"
            );
        }

        if (request.startDate() == null ||
            request.endDate() == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Trip start and end dates are required"
            );
        }

        if (request.endDate().isBefore(request.startDate())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "End date cannot be before start date"
            );
        }

        long duration = ChronoUnit.DAYS.between(
            request.startDate(),
            request.endDate()
        ) + 1;

        if (duration < 1 || duration > Integer.MAX_VALUE) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid trip duration"
            );
        }

        Trip newTrip = new Trip();

        newTrip.setId(0);
        newTrip.setName(request.name());
        newTrip.setLocation(request.location());
        newTrip.setStartDate(request.startDate());
        newTrip.setDays((int) duration);
        newTrip.setPreferredCurrency(
            request.preferredCurrency()
        );

        try {
            return tripManager.createTrip(newTrip);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                ex
            );
        }
    }

    // ============================================================
    // INDIVIDUAL TRIP ENDPOINTS
    // ============================================================

    /**
     * Retrieves a trip using its unique identifier.
     *
     * @param tripId the ID of the requested trip
     * @return the matching trip
     * @throws ResponseStatusException if the trip does not exist
     */
    @GetMapping("/api/trips/{tripId}")
    public Trip getTripById(
        @PathVariable int tripId
    ) {
        return requireExistingTrip(tripId);
    }

    /**
     * Updates the selected trip without modifying other trips.
     *
     * @param tripId the ID of the trip to update
     * @param updated the updated trip information
     * @return the updated trip
     * @throws ResponseStatusException if the trip does not exist
     *         or the update is invalid
     */
    @PutMapping("/api/trips/{tripId}")
    public Trip updateTripById(
        @PathVariable int tripId,
        @RequestBody Trip updated
    ) {
        requireExistingTrip(tripId);

        try {
            return tripManager.updateTrip(tripId, updated);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                ex
            );
        }
    }

    /**
     * Deletes the selected trip and its associated in-memory data.
     *
     * @param tripId the ID of the trip to delete
     * @throws ResponseStatusException if the trip does not exist
     */
    @DeleteMapping("/api/trips/{tripId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTripById(
        @PathVariable int tripId
    ) {
        requireExistingTrip(tripId);

        if (!tripManager.deleteTrip(tripId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Trip not found: " + tripId
            );
        }
    }

    // ============================================================
    // ACTIVITY ENDPOINTS
    // ============================================================

    /**
     * Adds an activity to the specified trip.
     *
     * @param tripId the ID of the trip receiving the activity
     * @param activity the activity to add
     * @return the newly created activity
     */
    @PostMapping("/api/trips/{tripId}/activities")
    @ResponseStatus(HttpStatus.CREATED)
    public Activity addTripActivity(
        @PathVariable int tripId,
        @RequestBody Activity activity
    ) {
        requireExistingTrip(tripId);

        return tripManager.addActivity(
            tripId,
            activity
        );
    }

    /**
     * Updates an activity within the specified trip.
     *
     * @param tripId the ID of the trip containing the activity
     * @param activityId the ID of the activity to update
     * @param activity the replacement activity information
     * @return the updated activity
     * @throws ResponseStatusException if the activity does not exist
     */
    @PutMapping("/api/trips/{tripId}/activities/{activityId}")
    public Activity updateTripActivity(
        @PathVariable int tripId,
        @PathVariable int activityId,
        @RequestBody Activity activity
    ) {
        requireExistingTrip(tripId);

        Activity updated = tripManager.updateActivity(
            tripId,
            activityId,
            activity
        );

        if (updated == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Activity not found"
            );
        }

        return updated;
    }

    /**
     * Removes an activity from the specified trip.
     *
     * @param tripId the ID of the trip containing the activity
     * @param activityId the ID of the activity to remove
     * @throws ResponseStatusException if the activity does not exist
     */
    @DeleteMapping("/api/trips/{tripId}/activities/{activityId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeTripActivity(
        @PathVariable int tripId,
        @PathVariable int activityId
    ) {
        requireExistingTrip(tripId);

        if (!tripManager.removeActivity(tripId, activityId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Activity not found"
            );
        }
    }

    /**
     * Moves or resizes an activity while preserving its scheduling mode.
     *
     * @param tripId the ID of the trip containing the activity
     * @param activityId the ID of the activity to move
     * @param date the new calendar date
     * @param startTime the new starting time
     * @param endTime the new ending time
     * @return the updated activity
     * @throws ResponseStatusException if the activity does not exist
     */
    @PatchMapping("/api/trips/{tripId}/activities/{activityId}/schedule")
    public Activity moveTripActivity(
        @PathVariable int tripId,
        @PathVariable int activityId,
        @RequestParam LocalDate date,
        @RequestParam LocalTime startTime,
        @RequestParam LocalTime endTime
    ) {
        requireExistingTrip(tripId);

        Activity updated = tripManager.moveActivity(
            tripId,
            activityId,
            date,
            startTime,
            endTime
        );

        if (updated == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Activity not found"
            );
        }

        return updated;
    }

    /**
     * Switches an activity between fixed-date and trip-day scheduling.
     *
     * @param tripId the ID of the trip containing the activity
     * @param activityId the ID of the activity to update
     * @param useFixedDate true for fixed-date scheduling,
     *                     false for trip-day scheduling
     * @return the updated activity
     * @throws ResponseStatusException if the activity does not exist
     */
    @PatchMapping("/api/trips/{tripId}/activities/{activityId}/schedule-type")
    public Activity switchTripActivityScheduleType(
        @PathVariable int tripId,
        @PathVariable int activityId,
        @RequestParam boolean useFixedDate
    ) {
        requireExistingTrip(tripId);

        Activity updated = tripManager.switchActivityScheduleType(
            tripId,
            activityId,
            useFixedDate
        );

        if (updated == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Activity not found"
            );
        }

        return updated;
    }

    // ============================================================
    // HOUSING ENDPOINTS
    // ============================================================

    /**
     * Adds a housing booking to the specified trip.
     *
     * @param tripId the ID of the trip receiving the booking
     * @param housing the housing booking to add
     * @return the newly created housing booking
     */
    @PostMapping("/api/trips/{tripId}/housing")
    @ResponseStatus(HttpStatus.CREATED)
    public HousingBooking addTripHousingBooking(
        @PathVariable int tripId,
        @RequestBody HousingBooking housing
    ) {
        requireExistingTrip(tripId);

        return tripManager.addHousingBooking(
            tripId,
            housing
        );
    }

    /**
     * Updates a housing booking within the specified trip.
     *
     * @param tripId the ID of the trip containing the booking
     * @param housingId the ID of the booking to update
     * @param housing the replacement booking information
     * @return the updated housing booking
     * @throws ResponseStatusException if the booking does not exist
     */
    @PutMapping("/api/trips/{tripId}/housing/{housingId}")
    public HousingBooking updateTripHousingBooking(
        @PathVariable int tripId,
        @PathVariable int housingId,
        @RequestBody HousingBooking housing
    ) {
        requireExistingTrip(tripId);

        HousingBooking updated = tripManager.updateHousingBooking(
            tripId,
            housingId,
            housing
        );

        if (updated == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Housing booking not found"
            );
        }

        return updated;
    }

    /**
     * Removes a housing booking from the specified trip.
     *
     * @param tripId the ID of the trip containing the booking
     * @param housingId the ID of the booking to remove
     * @throws ResponseStatusException if the booking does not exist
     */
    @DeleteMapping("/api/trips/{tripId}/housing/{housingId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeTripHousingBooking(
        @PathVariable int tripId,
        @PathVariable int housingId
    ) {
        requireExistingTrip(tripId);

        if (!tripManager.removeHousingBooking(tripId, housingId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Housing booking not found"
            );
        }
    }

    // ============================================================
    // BUDGET ENDPOINTS
    // ============================================================

    /**
     * Retrieves the calculated budget summary for the selected trip.
     *
     * @param tripId the ID of the trip whose budget is requested
     * @return the selected trip's budget summary
     */
    @GetMapping("/api/trips/{tripId}/budget")
    public BudgetSummary getTripBudgetSummary(
        @PathVariable int tripId
    ) {
        Trip selectedTrip = requireExistingTrip(tripId);

        return budgetService.getBudgetSummary(selectedTrip);
    }

    /**
     * Adds a budget item to the specified trip.
     *
     * @param tripId the ID of the trip receiving the item
     * @param item the budget item to add
     * @return the newly created budget item
     */
    @PostMapping("/api/trips/{tripId}/budget-items")
    @ResponseStatus(HttpStatus.CREATED)
    public BudgetItem addTripBudgetItem(
        @PathVariable int tripId,
        @RequestBody BudgetItem item
    ) {
        requireExistingTrip(tripId);

        return tripManager.addBudgetItem(
            tripId,
            item
        );
    }

    /**
     * Updates a budget item within the specified trip.
     *
     * @param tripId the ID of the trip containing the item
     * @param itemId the ID of the item to update
     * @param item the replacement budget item
     * @return the updated budget item
     * @throws ResponseStatusException if the item does not exist
     */
    @PutMapping("/api/trips/{tripId}/budget-items/{itemId}")
    public BudgetItem updateTripBudgetItem(
        @PathVariable int tripId,
        @PathVariable int itemId,
        @RequestBody BudgetItem item
    ) {
        requireExistingTrip(tripId);

        BudgetItem updated = tripManager.updateBudgetItem(
            tripId,
            itemId,
            item
        );

        if (updated == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Budget item not found"
            );
        }

        return updated;
    }

    /**
     * Removes a budget item from the specified trip.
     *
     * @param tripId the ID of the trip containing the item
     * @param itemId the ID of the item to remove
     * @throws ResponseStatusException if the item does not exist
     */
    @DeleteMapping("/api/trips/{tripId}/budget-items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeTripBudgetItem(
        @PathVariable int tripId,
        @PathVariable int itemId
    ) {
        requireExistingTrip(tripId);

        if (!tripManager.removeBudgetItem(tripId, itemId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Budget item not found"
            );
        }
    }

    // ============================================================
    // SHARED HELPERS
    // ============================================================

    /**
     * Retrieves a trip or returns an HTTP 404 response.
     *
     * @param tripId the ID of the requested trip
     * @return the matching trip
     * @throws ResponseStatusException if the trip does not exist
     */
    private Trip requireExistingTrip(int tripId) {
        Trip selectedTrip = tripManager.getTripById(tripId);

        if (selectedTrip == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Trip not found: " + tripId
            );
        }

        return selectedTrip;
    }
}
