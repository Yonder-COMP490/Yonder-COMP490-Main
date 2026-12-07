import os
from dotenv import load_dotenv
from openai import OpenAI
from typing import Optional, Literal
from pydantic import BaseModel

load_dotenv()

class MessageAnalysis(BaseModel):
	intent: Literal[
		"recommendation",
		"travel_question",
		"follow_up",
		"casual",
		"unrelated"
	]
	destination: Optional[str] = None
	category: Optional[str] = None

def analyze_message(message: str) -> MessageAnalysis:
	client = OpenAI(api_key=os.getenv("OPENAI_API_KEY"))

	response = client.responses.parse(
		model="gpt-5.4-nano",
		instructions=(
			"You are an intent analyzer for Yonder, "
			"a travel planning application. "
			"Analyze the user's message without answering it. "

			"Classify the message into one of the following intents: "

			"recommendation: The user wants suggestions for places "
			"to visit, activities, attractions, or restaurants. "

			"travel_question: The user asks for general travel "
			"information, transportation, accommodation, or budgeting. "

			"follow_up: The user asks for more information about "
			"previously discussed places or recommendations. "

			"casual: Greetings, gratitude, acknowledgments, "
			"or short conversational messages. "

			"unrelated: Requests outside the travel domain. "

			"Extract the destination if explicitly mentioned. "
			"Include the city and country when unambiguous. "

			"Extract the requested place category if specified. "

			"Return null for missing or ambiguous destinations "
			"and unspecified categories. "
			"Do not invent missing information."
		),
		input=message,
		text_format=MessageAnalysis
	)

	if response.output_parsed is None:
		raise ValueError("Unable to analyze user message.")

	return response.output_parsed