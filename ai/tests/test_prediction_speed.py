import time
import pandas as pd

# from ai.preference_model import predict_rating, ratings
from ai.preference_model import predict_user_profile, ratings

# Simulate a newly registered user
user = pd.Series(float("nan"), index=ratings.columns)

user["museums"] = 5
user["restaurants"] = 4
user["beaches"] = 5
user["parks"] = 5
user["malls"] = 2

start = time.perf_counter()

profile = predict_user_profile(user)

for category in user.index:
	if pd.isna(user[category]):
		predicted = profile[category]

		if pd.notna(predicted):
			print(f"{category}: {predicted:.2f}")
		else:
			print(f"{category}: No prediction")

end = time.perf_counter()

print(f"\nExecution time: {end - start:.2f} seconds")