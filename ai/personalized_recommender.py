import pandas as pd
import json

from ai.preference_model import predict_user_profile, ratings
from ai.google_places import search_places

def calculate_place_score(place, m=100, C=4.0):
    """Calculate a weighted score based on rating and review count."""
    rating = place.get("rating") or 0
    reviews = place.get("review_count") or 0

    if rating <= 0 or reviews <= 0:
        return 0.0

    score = (reviews * rating + m * C) / (reviews + m)

    return score

def matches_destination(place, destination):
    """Check whether the place address matches the destination."""

    address = (place.get("address") or "").casefold()

    destination_parts = [
        part.strip().casefold()
        for part in destination.split(",")
        if part.strip()
	 ] 

    return bool(destination_parts) and all(part in address for part in destination_parts)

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
   #  print("\nFull predicted user profile:")
   #  print(profile.sort_values(ascending=False))

    # Sort categories by preference rating
    top_categories = (
        profile.dropna()
        .sort_values(ascending=False, kind="stable")
        .head(top_n)
    )

    return top_categories

def recommend_places(preferences, destination,
                     top_n=5, places_per_category=5):
    """Recommend real places based on user preferences."""

    top_categories = get_top_categories(preferences, top_n)

# check
    print("\n[ML] Top predicted categories:")
    for category, score in top_categories.items():
        print(f"{category:<18} {score:.2f}")
# end

    recommendations = []
    selected_ids = set()
    for category, score in top_categories.items():

        # Build a Google Places search query
        query = f"{category.replace('_', ' ')} in {destination}"

        places = search_places(query, places_per_category)
        places = [
            place for place in places
            if matches_destination(place, destination)
		  ]
        
		#   Rank places by weighted rating
        ranked_places = sorted(places, key=calculate_place_score, reverse=True)
        for place in ranked_places:
            # Skip previously selected places
            if place["id"] in selected_ids:
                continue
            
            place["category"] = category
            place["preference_score"] = float(score)
            place["place_score"] = calculate_place_score(place)

            recommendations.append(place)
            selected_ids.add(place["id"])

            break

    return recommendations

# if __name__ == "__main__":
#     preferences = {
#         "museums": 5,
#         "restaurants": 4,
#         "beaches": 5,
#         "parks": 5,
#         "malls": 2
#     }
#     recommendations = recommend_places(
#         preferences,
#         "Tokyo, Japan"
#     )
#     print(json.dumps(
#         recommendations,
#         indent=4,
#         ensure_ascii=False
#     ))
#     print(f"\nTotal recommendations: {len(recommendations)}")