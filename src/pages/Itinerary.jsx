import { useEffect, useMemo, useRef, useState } from "react";
import { useOutletContext } from "react-router-dom";
import { useActivities } from "../components/ActivityContext";
import { useHousing } from "../components/HousingContext";
import "./Itinerary.css";

const HOUR_HEIGHT = 54;
const MINUTE_HEIGHT = HOUR_HEIGHT / 60;
const MAX_START_MINUTES = 22 * 60 + 45;
const MAX_TIME_MINUTES = 23 * 60 + 45;
const DAY_COUNT = 7;
const COMPACT_EVENT_HEIGHT = 42;
const DRAG_THRESHOLD = 5;

/**
 * Adds a specified number of days to a date string.
 *
 * @param {string} dateString - The starting date in YYYY-MM-DD format.
 * @param {number} amount - The number of days to add.
 * @returns {string} The resulting date in YYYY-MM-DD format.
 */
function addDays(dateString, amount) {
  const date = new Date(`${dateString}T12:00:00`);
  date.setDate(date.getDate() + amount);

  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");

  return `${year}-${month}-${day}`;
}

/**
 * Formats a date string for display.
 *
 * @param {string} dateString - The date in YYYY-MM-DD format.
 * @param {Object} [options={}] - Optional formatting settings.
 * @returns {string} The formatted date.
 */
function formatDate(dateString, options = {}) {
  if (!dateString) return "";

  const date = new Date(`${dateString}T12:00:00`);

  return date.toLocaleDateString("en-US", {
    weekday: options.weekday || "short",
    month: options.month || "short",
    day: "numeric",
  });
}

/**
 * Converts a time string into minutes since midnight.
 *
 * @param {string} time - The time in HH:mm format.
 * @returns {?number} The number of minutes, or null if invalid.
 */
function timeToMinutes(time) {
  if (!time) return null;

  const [hours, minutes] = time.split(":").map(Number);

  if (Number.isNaN(hours) || Number.isNaN(minutes)) {
    return null;
  }

  return hours * 60 + minutes;
}

/**
 * Converts minutes since midnight into a time string rounded to the
 * nearest 15-minute interval.
 *
 * @param {number} minutes - Minutes since midnight.
 * @returns {string} The resulting time in HH:mm format.
 */
function minutesToTime(minutes) {
  const safeMinutes = Math.max(
    0,
    Math.min(MAX_TIME_MINUTES, Math.round(minutes / 15) * 15)
  );

  const hours = Math.floor(safeMinutes / 60);
  const mins = safeMinutes % 60;

  return `${String(hours).padStart(2, "0")}:${String(mins).padStart(2, "0")}`;
}

/**
 * Converts minutes since midnight into a readable 12-hour time.
 *
 * @param {number} minutes - Minutes since midnight.
 * @returns {string} The formatted time.
 */
function formatTime(minutes) {
  const hours = Math.floor(minutes / 60);
  const mins = minutes % 60;
  const suffix = hours >= 12 ? "PM" : "AM";
  const displayHour = hours % 12 || 12;

  return `${displayHour}:${String(mins).padStart(2, "0")} ${suffix}`;
}

/**
 * Determines an activity's ending time.
 *
 * @param {Object} activity - The activity to evaluate.
 * @returns {?number} The ending time in minutes, or null if invalid.
 */
function getActivityEnd(activity) {
  const start = timeToMinutes(activity.startTime);
  const suppliedEnd = timeToMinutes(activity.endTime);

  if (start === null) return null;

  if (suppliedEnd !== null && suppliedEnd > start) {
    return suppliedEnd;
  }

  return Math.min(start + 60, MAX_TIME_MINUTES);
}

/**
 * Creates timeline events for activities scheduled on a specific date.
 *
 * @param {Array<Object>} activities - The activities to filter.
 * @param {string} date - The date to retrieve activities for.
 * @returns {Array<Object>} The matching activity events.
 */
function getActivityEvents(activities, date) {
  return activities
    .filter(
      (activity) =>
        activity != null &&
        activity.date === date &&
        timeToMinutes(activity.startTime) !== null
    )
    .map((activity) => ({
      id: `activity-${activity.id}`,
      type: "activity",
      activity,
      title: activity.description?.name || "Untitled activity",
      start: timeToMinutes(activity.startTime),
      end: getActivityEnd(activity),
    }));
}

/**
 * Creates timeline events for housing check-ins and check-outs.
 *
 * @param {Array<Object>} housing - The housing bookings.
 * @param {string} date - The date to retrieve housing events for.
 * @returns {Array<Object>} The matching housing events.
 */
function getHousingEvents(housing, date) {
  const events = [];

  housing.forEach((booking) => {
    if (!booking) return;

    const bookingName = booking.description?.name;
    const readableAddress = booking.location?.readableAddress;

    if (booking.checkInDate === date) {
      const start = timeToMinutes(booking.checkInTime) ?? 15 * 60;

      events.push({
        id: `housing-checkin-${booking.id}`,
        type: "checkin",
        title: bookingName || readableAddress || "Housing check-in",
        start,
        end: Math.min(start + 30, MAX_TIME_MINUTES),
      });
    }

    if (booking.checkOutDate === date) {
      const start = timeToMinutes(booking.checkOutTime) ?? 11 * 60;

      events.push({
        id: `housing-checkout-${booking.id}`,
        type: "checkout",
        title: bookingName || readableAddress || "Housing check-out",
        start,
        end: Math.min(start + 30, MAX_TIME_MINUTES),
      });
    }
  });

  return events;
}

/**
 * Assigns horizontal lanes to overlapping timeline events.
 *
 * @param {Array<Object>} events - The timeline events.
 * @returns {Array<Object>} Sorted events with lane information.
 */
function assignLanes(events) {
  const sorted = [...events].sort((a, b) => a.start - b.start);
  const laneEnds = [];

  sorted.forEach((event) => {
    let lane = laneEnds.findIndex((end) => end <= event.start);

    if (lane === -1) {
      lane = laneEnds.length;
      laneEnds.push(event.end);
    } else {
      laneEnds[lane] = event.end;
    }

    event.lane = lane;
  });

  sorted.forEach((event) => {
    const overlapping = sorted.filter(
      (other) =>
        other.start < event.end &&
        other.end > event.start
    );

    event.laneCount = Math.max(
      1,
      ...overlapping.map((item) => item.lane + 1)
    );
  });

  return sorted;
}

/**
 * Renders the hourly labels alongside the weekly timeline.
 *
 * @returns {JSX.Element} The hourly timeline labels.
 */
function HourLabels() {
  return (
    <div className="week-hour-labels">
      {Array.from({ length: 24 }, (_, hour) => (
        <div className="week-hour-label" key={hour}>
          {formatTime(hour * 60)}
        </div>
      ))}
    </div>
  );
}

/**
 * Displays a seven-day scheduling grid with activities and housing bookings.
 * Supports activity dragging, repositioning, resizing, and adding activities.
 *
 * @returns {JSX.Element} The expanded weekly itinerary.
 */
export default function Itinerary() {
  const { selectedDate, selectDate } = useOutletContext();

  const {
    activities,
    loading,
    error,
    moveActivity,
  } = useActivities();

  const { housing } = useHousing();

  const validActivities = Array.isArray(activities)
    ? activities.filter((activity) => activity != null)
    : [];

  const validHousing = Array.isArray(housing)
    ? housing.filter((booking) => booking != null)
    : [];

  const [windowStart, setWindowStart] = useState(
    addDays(selectedDate, -3)
  );

  const [dragPreview, setDragPreview] = useState(null);
  const [dropError, setDropError] = useState("");
  const [expandedEventId, setExpandedEventId] = useState(null);

  const scrollRef = useRef(null);
  const dayAreaRefs = useRef({});
  const dragRef = useRef(null);
  const suppressEventClickRef = useRef(false);

  const dates = useMemo(
    () =>
      Array.from({ length: DAY_COUNT }, (_, index) =>
        addDays(windowStart, index)
      ),
    [windowStart]
  );

  // Center the selected date when entering the expanded page.
  useEffect(() => {
    setWindowStart(addDays(selectedDate, -3));
  }, []);

  // Initially show the timeline around 6 AM.
  useEffect(() => {
    if (scrollRef.current) {
      scrollRef.current.scrollTop = HOUR_HEIGHT * 6;
    }
  }, []);

  // Remove pointer listeners if the component is unmounted mid-drag.
  useEffect(() => {
    return () => {
      window.removeEventListener("pointermove", handlePointerMove);
      window.removeEventListener("pointerup", handlePointerUp);
      window.removeEventListener("pointercancel", handlePointerCancel);
    };
  }, []);

  /**
   * Shifts the displayed seven-day window and selected date.
   *
   * @param {number} amount - The number of days to shift.
   */
  function shiftWindow(amount) {
    const nextStart = addDays(windowStart, amount);

    setWindowStart(nextStart);
    selectDate(addDays(selectedDate, amount));
    setExpandedEventId(null);
  }

  /**
   * Selects a date from the date header.
   *
   * @param {string} date - The selected date.
   */
  function chooseDate(date) {
    selectDate(date);
  }

  /**
   * Toggles the expanded text for a timeline event.
   *
   * @param {string} eventId - The event to expand or collapse.
   */
  function toggleExpandedEvent(eventId) {
    setExpandedEventId((current) =>
      current === eventId ? null : eventId
    );
  }

  /**
   * Retrieves and arranges all events for a specific date.
   *
   * @param {string} date - The date to retrieve events for.
   * @returns {Array<Object>} The sorted timeline events.
   */
  function getEventsForDate(date) {
    return assignLanes([
      ...getActivityEvents(validActivities, date),
      ...getHousingEvents(validHousing, date),
    ]);
  }

  /**
   * Calculates the positioning, dimensions, and text size of a timeline event.
   *
   * @param {Object} event - The timeline event.
   * @param {?Object} preview - Optional temporary timing information.
   * @returns {Object} CSS positioning and sizing properties.
   */
  function getEventStyle(event, preview) {
    const start = preview?.start ?? event.start;
    const end = preview?.end ?? event.end;

    const top = start * MINUTE_HEIGHT;
    const height = Math.max((end - start) * MINUTE_HEIGHT, 24);
    const width = 100 / event.laneCount;
    const left = width * event.lane;

    // Scale text from 0.7rem to 1.05rem based on event height.
    const fontSize = Math.min(
      1.05,
      0.7 + (height / HOUR_HEIGHT) * 0.35
    );

    return {
      top: `${top}px`,
      height: `${height}px`,
      left: `${left}%`,
      width: `${width}%`,
      "--event-font-size": `${fontSize}rem`,
    };
  }

  /**
   * Initializes an activity drag or resize operation.
   *
   * @param {React.PointerEvent} pointerEvent - The initiating pointer event.
   * @param {Object} activity - The activity being changed.
   * @param {string} [mode="move"] - The operation mode.
   */
  function startActivityDrag(pointerEvent, activity, mode = "move") {
    if (pointerEvent.button !== 0) return;

    pointerEvent.preventDefault();
    pointerEvent.stopPropagation();

    const start = timeToMinutes(activity.startTime);
    const end = getActivityEnd(activity);

    if (start === null || end === null) return;

    // Reset click suppression whenever a new interaction begins.
    suppressEventClickRef.current = false;

    dragRef.current = {
      activity,
      mode,
      pointerId: pointerEvent.pointerId,
      startX: pointerEvent.clientX,
      startY: pointerEvent.clientY,
      originalStart: start,
      originalEnd: end,
      previewStart: start,
      previewEnd: end,
      sourceDate: activity.date,
      changed: false,
      moved: false,
    };

    setDragPreview({
      activityId: activity.id,
      date: activity.date,
      start,
      end,
    });

    window.addEventListener("pointermove", handlePointerMove);
    window.addEventListener("pointerup", handlePointerUp);
    window.addEventListener("pointercancel", handlePointerCancel);
  }

  /**
   * Updates the temporary activity schedule while dragging or resizing.
   * A movement threshold distinguishes dragging from an ordinary click.
   *
   * @param {PointerEvent} pointerEvent - The pointer movement event.
   */
  function handlePointerMove(pointerEvent) {
    const drag = dragRef.current;
    if (!drag) return;

    const deltaX = pointerEvent.clientX - drag.startX;
    const deltaY = pointerEvent.clientY - drag.startY;

    // Only treat the interaction as a drag after sufficient pointer movement.
    if (
      !drag.moved &&
      (Math.abs(deltaX) >= DRAG_THRESHOLD ||
        Math.abs(deltaY) >= DRAG_THRESHOLD)
    ) {
      drag.moved = true;
      setExpandedEventId(null);
    }

    const deltaMinutes =
      Math.round(deltaY / (MINUTE_HEIGHT * 15)) * 15;

    let nextStart = drag.originalStart;
    let nextEnd = drag.originalEnd;

    if (drag.mode === "move") {
      const duration = drag.originalEnd - drag.originalStart;

      nextStart = Math.max(
        0,
        Math.min(
          MAX_START_MINUTES - duration,
          drag.originalStart + deltaMinutes
        )
      );

      nextEnd = nextStart + duration;
    } else if (drag.mode === "resize-start") {
      nextStart = Math.max(
        0,
        Math.min(
          drag.originalEnd - 15,
          drag.originalStart + deltaMinutes
        )
      );
    } else if (drag.mode === "resize-end") {
      nextEnd = Math.max(
        drag.originalStart + 15,
        Math.min(
          MAX_TIME_MINUTES,
          drag.originalEnd + deltaMinutes
        )
      );
    }

    drag.previewStart = nextStart;
    drag.previewEnd = nextEnd;

    drag.changed =
      nextStart !== drag.originalStart ||
      nextEnd !== drag.originalEnd;

    setDragPreview({
      activityId: drag.activity.id,
      date: drag.sourceDate,
      start: nextStart,
      end: nextEnd,
    });
  }

  /**
   * Determines the destination day using the pointer's horizontal position.
   * Vertical position is deliberately ignored.
   *
   * @param {PointerEvent} pointerEvent - The pointer release event.
   * @param {string} fallbackDate - The original activity date.
   * @returns {string} The destination date.
   */
  function getDropDate(pointerEvent, fallbackDate) {
    const pointerX = pointerEvent.clientX;

    for (const date of dates) {
      const element = dayAreaRefs.current[date];

      if (!element) continue;

      const rect = element.getBoundingClientRect();

      if (pointerX >= rect.left && pointerX < rect.right) {
        return date;
      }
    }

    return fallbackDate;
  }

  /**
   * Completes an activity drag or resize and saves the updated schedule.
   *
   * @param {PointerEvent} pointerEvent - The pointer release event.
   * @returns {Promise<void>}
   */
  async function handlePointerUp(pointerEvent) {
    const drag = dragRef.current;
    if (!drag) return;

    // Suppress the click generated after a completed drag.
    suppressEventClickRef.current = drag.moved;

    const targetDate =
      drag.mode === "move"
        ? getDropDate(pointerEvent, drag.sourceDate)
        : drag.sourceDate;

    // A date change counts as a schedule change, even if the time is unchanged.
    const scheduleChanged =
      drag.changed || targetDate !== drag.sourceDate;

    if (scheduleChanged) {
      try {
        await moveActivity(
          drag.activity.id,
          targetDate,
          minutesToTime(drag.previewStart),
          minutesToTime(drag.previewEnd)
        );

        setDropError("");
      } catch {
        setDropError("Unable to update this activity.");
      }
    }

    clearDrag();
  }

  /**
   * Cancels the current drag operation.
   */
  function handlePointerCancel() {
    clearDrag();
  }

  /**
   * Resets the drag operation and removes its event listeners.
   */
  function clearDrag() {
    dragRef.current = null;
    setDragPreview(null);

    window.removeEventListener("pointermove", handlePointerMove);
    window.removeEventListener("pointerup", handlePointerUp);
    window.removeEventListener("pointercancel", handlePointerCancel);
  }

  /**
   * Allows activities to be dropped into a timeline day.
   *
   * @param {React.DragEvent<HTMLDivElement>} event - The drag-over event.
   */
  function handleDragOver(event) {
    event.preventDefault();
    event.dataTransfer.dropEffect = "copy";
  }

  /**
   * Handles dropping an activity from another component onto a day.
   *
   * @param {React.DragEvent<HTMLDivElement>} event - The drop event.
   * @param {string} date - The destination date.
   * @returns {Promise<void>}
   */
  async function handleDrop(event, date) {
    event.preventDefault();

    const activityId = event.dataTransfer.getData(
      "application/x-yonder-activity"
    );

    if (!activityId) return;

    const activity = validActivities.find(
      (item) => String(item.id) === String(activityId)
    );

    if (!activity) {
      setDropError("Could not find that activity.");
      return;
    }

    const rect = event.currentTarget.getBoundingClientRect();

    const rawMinutes =
      ((event.clientY - rect.top) / HOUR_HEIGHT) * 60;

    const start = Math.max(
      0,
      Math.min(MAX_START_MINUTES, Math.round(rawMinutes / 15) * 15)
    );

    const end = Math.min(start + 60, MAX_TIME_MINUTES);

    try {
      await moveActivity(
        activity.id,
        date,
        minutesToTime(start),
        minutesToTime(end)
      );

      setDropError("");
    } catch {
      setDropError("Unable to add this activity to the itinerary.");
    }
  }

  /**
   * Toggles an event's expanded text unless the click followed a drag.
   *
   * @param {React.MouseEvent} clickEvent - The click event.
   * @param {string} eventId - The event being clicked.
   */
  function handleEventClick(clickEvent, eventId) {
    clickEvent.stopPropagation();

    if (suppressEventClickRef.current) {
      suppressEventClickRef.current = false;
      return;
    }

    toggleExpandedEvent(eventId);
  }

  /**
   * Handles keyboard activation of an event's clickable text.
   *
   * @param {React.KeyboardEvent} keyEvent - The keyboard event.
   * @param {string} eventId - The event being activated.
   */
  function handleEventKeyDown(keyEvent, eventId) {
    if (
      keyEvent.key === "Enter" ||
      keyEvent.key === " "
    ) {
      keyEvent.preventDefault();
      toggleExpandedEvent(eventId);
    }
  }

  return (
    <div className="expanded-itinerary">
      {dropError && (
        <p className="expanded-itinerary-error">{dropError}</p>
      )}

      {error && (
        <p className="expanded-itinerary-error">{error}</p>
      )}

      {loading && <p className="itinerary-loading">Loading activities...</p>}

      <div className="week-scroll" ref={scrollRef}>
        <div className="week-grid">
          <div className="week-header-row">
            <div className="week-header-spacer">
              <button
                type="button"
                className="itinerary-nav-button"
                onClick={() => shiftWindow(-1)}
                aria-label="Previous week"
                title="Previous week"
              >
                &#8249;
              </button>

              <button
                type="button"
                className="itinerary-nav-button"
                onClick={() => shiftWindow(1)}
                aria-label="Next week"
                title="Next week"
              >
                &#8250;
              </button>
            </div>

            {dates.map((date) => (
              <button
                type="button"
                key={date}
                className={`week-day-header ${
                  date === selectedDate ? "selected" : ""
                }`}
                onClick={() => chooseDate(date)}
                title={formatDate(date, {
                  weekday: "long",
                  month: "long",
                })}
              >
                {formatDate(date)}
              </button>
            ))}
          </div>

          <div className="week-timeline-row">
            <HourLabels />

            {dates.map((date) => {
              const events = getEventsForDate(date);

              return (
                <div
                  key={date}
                  className={`week-day-column ${
                    date === selectedDate ? "selected" : ""
                  }`}
                >
                  <div
                    className="week-day-event-area"
                    ref={(element) => {
                      dayAreaRefs.current[date] = element;
                    }}
                    onDragOver={handleDragOver}
                    onDrop={(event) => handleDrop(event, date)}
                  >
                    {Array.from({ length: 24 }, (_, hour) => (
                      <div
                        key={hour}
                        className="week-hour-line"
                        style={{ top: `${hour * HOUR_HEIGHT}px` }}
                      />
                    ))}

                    {events.map((event) => {
                      const preview =
                        dragPreview &&
                        event.type === "activity" &&
                        dragPreview.activityId === event.activity?.id &&
                        dragPreview.date === date
                          ? dragPreview
                          : null;

                      const eventClass =
                        event.type === "activity"
                          ? "week-event-activity"
                          : "week-event-housing";

                      const displayedStart =
                        preview?.start ?? event.start;

                      const displayedEnd =
                        preview?.end ?? event.end;

                      const eventHeight = Math.max(
                        (displayedEnd - displayedStart) * MINUTE_HEIGHT,
                        24
                      );

                      const compactEvent =
                        eventHeight < COMPACT_EVENT_HEIGHT;

                      const isExpanded = expandedEventId === event.id;

                      return (
                        <div
                          key={event.id}
                          className={`week-event ${eventClass} ${
                            compactEvent ? "week-event-compact" : ""
                          } ${
                            preview ? "week-event-dragging" : ""
                          } ${
                            isExpanded ? "week-event-text-expanded" : ""
                          }`}
                          style={getEventStyle(event, preview)}
                          onPointerDown={
                            event.type === "activity"
                              ? (pointerEvent) =>
                                  startActivityDrag(
                                    pointerEvent,
                                    event.activity,
                                    "move"
                                  )
                              : undefined
                          }
                        >
                          {event.type === "activity" && (
                            <>
                              <div
                                className="week-resize-handle top"
                                onPointerDown={(pointerEvent) =>
                                  startActivityDrag(
                                    pointerEvent,
                                    event.activity,
                                    "resize-start"
                                  )
                                }
                              />

                              <div
                                className="week-resize-handle bottom"
                                onPointerDown={(pointerEvent) =>
                                  startActivityDrag(
                                    pointerEvent,
                                    event.activity,
                                    "resize-end"
                                  )
                                }
                              />
                            </>
                          )}

                          <strong
                            className="week-event-title"
                            role="button"
                            tabIndex={0}
                            aria-expanded={isExpanded}
                            onClick={(clickEvent) =>
                              handleEventClick(clickEvent, event.id)
                            }
                            onKeyDown={(keyEvent) =>
                              handleEventKeyDown(keyEvent, event.id)
                            }
                          >
                            {event.title}
                          </strong>

                          <span
                            className="week-event-time"
                            role="button"
                            tabIndex={0}
                            aria-expanded={isExpanded}
                            onClick={(clickEvent) =>
                              handleEventClick(clickEvent, event.id)
                            }
                            onKeyDown={(keyEvent) =>
                              handleEventKeyDown(keyEvent, event.id)
                            }
                          >
                            {formatTime(displayedStart)} –{" "}
                            {formatTime(displayedEnd)}
                          </span>
                        </div>
                      );
                    })}
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  );
}