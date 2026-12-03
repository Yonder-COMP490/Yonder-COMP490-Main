
/**
 * Component name: Activities
 * Date: 09/20/2026
 * Programmer: Ryan Sommerhauser
 * Description: Displays the activities for the current trip and provides
 * functionality for adding and updating activities.
 */
import { Link } from "react-router-dom";

import ActivityCard from "../components/ActivityCard";
import ActivityForm from "../components/ActivityForm";
import { useActivities } from "../components/ActivityContext";

import "./Activities.css";

function Activities() {
  const {
    activities,
    loading,
    error,
    addActivity,
    updateActivity,
    switchScheduleType,
  } = useActivities();

  if (loading) {
    return <p>Loading activities...</p>;
  }

  async function handleAdd(activity) {
    await addActivity(activity);
  }

  async function handleUpdate(activity) {
    await updateActivity(activity);
  }

  async function handleScheduleTypeChange(activity, useFixedDate) {
    await switchScheduleType(activity.id, useFixedDate);
  }

  return (
    <div>
      <h1>Activities</h1>

      {error && (
        <p role="alert">
          Failed to load activities: {error}
        </p>
      )}

      <div className="activities">
        {activities.map((activity) => (
          <ActivityCard
            key={activity.id}
            activity={activity}
            onSave={handleUpdate}
            onScheduleTypeChange={handleScheduleTypeChange}
          />
        ))}

        <ActivityForm onSave={handleAdd} />
      </div>

      <Link to="/">
        <button>Home</button>
      </Link>
    </div>
  );
}

export default Activities;
