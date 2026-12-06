import pandas as pd
import json

from ai.preference_model import predict_user_profile, ratings
from ai.google_places import search_places


def get_top_categories(preferences, top_n=5):
    """Return the highest-rated categories for a user."""

    user = pd.Series(float("nan"), index=ratings.columns)

    # Set known user preferences
    for category, rating in preferences.items():
        if category in user.index:
            user[category] = rating

    # Predict missing preferences
    profile = predict_user_profile(user)
   #  tests
    print("\nFull predicted user profile:")
    print(profile.sort_values(ascending=False))

    # Sort categories by preference rating
    top_categories = (
        profile.dropna()
        .sort_values(ascending=False, kind="stable")
        .head(top_n)
    )

    return top_categories

def recommend_places(preferences, destination,
                     top_n=5, places_per_category=3):
    """Recommend real places based on user preferences."""

    top_categories = get_top_categories(preferences, top_n)

# temp check
    print("Top predicted categories:")
    print(top_categories)
# end

    recommendations = []

    for category, score in top_categories.items():

        # Build a Google Places search query
        query = f"{category.replace('_', ' ')} in {destination}"

        places = search_places(query, places_per_category)

        for place in places:
            place["category"] = category
            place["preference_score"] = float(score)

            recommendations.append(place)

    return recommendations

if __name__ == "__main__":

    preferences = {
        "museums": 5,
        "restaurants": 4,
        "beaches": 5,
        "parks": 5,
        "malls": 2
    }

    recommendations = recommend_places(
        preferences,
        "Tokyo, Japan"
    )

    print(json.dumps(
        recommendations,
        indent=4,
        ensure_ascii=False
    ))

    print(f"\nTotal recommendations: {len(recommendations)}")