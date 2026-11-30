import os
import requests
import json

from dotenv import load_dotenv

load_dotenv()

api_key = os.getenv("GOOGLE_PLACES_KEY")

if api_key:
	print("API key loaded successfully!")
else:
	print("API key not found")

def search_places(query, page_size=5):
	if not api_key:
		raise ValueError("Google Places API key is missing")
	
	url = "https://places.googleapis.com/v1/places:searchText"

	headers = {
		"Content-Type": "application/json",
		"X-Goog-Api-Key": api_key,
		"X-Goog-FieldMask": (
			"places.id,"
			"places.displayName,"
			"places.formattedAddress,"
			"places.types,"
			"places.rating,"
			"places.userRatingCount,"
			"places.location"
			)
	}

	body = {
		"textQuery": query,
		"pageSize": page_size
	}

	response = requests.post(url, headers=headers, json=body, timeout=15)
	# print(response.status_code)
	response.raise_for_status()
	data = response.json()
	places = []

	for place in data.get("places", []):
		item = {
			"id":place.get("id"),
			"name":place.get("displayName", {}).get("text"),
			"address":place.get("formattedAddress"),
			"types":place.get("types",[]),
			"rating":place.get("rating"),
			"review_count":place.get("userRatingCount", 0),
			"latitude":place.get("location", {}).get("latitude"),
			"longitude":place.get("location",{}).get("longitude")
		}
		places.append(item)
	return places

if __name__ == "__main__":
	try:
		results = search_places("Museums in Tokyo")
		print(json.dumps(results, indent=4, ensure_ascii=False))

	except requests.exceptions.RequestException as e:
		print("Google places API error: {e}")

	except ValueError as e:
		print("f'Error: {e}")