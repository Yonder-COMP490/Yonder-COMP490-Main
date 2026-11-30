import pytest
from ai import google_places
from unittest.mock import Mock
from requests.exceptions import HTTPError, Timeout

def test_missing_api_key(monkeypatch):
	monkeypatch.setattr(google_places, "api_key", None)

	with pytest.raises(ValueError):
		google_places.search_places("Museum in Tokyo")

def test_empty_response(monkeypatch):
	monkeypatch.setattr(google_places, "api_key", "test_key")

	mock_response = Mock()
	mock_response.json.return_value = {"places": []}
	monkeypatch.setattr(google_places.requests, "post", Mock(return_value=mock_response))

	result = google_places.search_places("Museums in Tokyo")
	assert result == []

def test_valid_response(monkeypatch):
	monkeypatch.setattr(google_places, "api_key", "test_key")

	mock_response = Mock()
	mock_response.json.return_value = {
		"places": [
			{
				"id": "123",
				"displayName": {"text": "Tokyo National Museum"},
				"formattedAddress": "Tokyo, Japan",
				"types": ["museum"],
				"rating": 4.5,
				"userRatingCount": 100,
				"location": {
					"latitude": 35.17,
					"longitude": 139.77
				}
			}
		]
	}
	monkeypatch.setattr(
		google_places.requests,
		"post",
		Mock(return_value=mock_response)
	)
	result = google_places.search_places("Museums in Tokyo")

	assert result == [
		{
			"id": "123",
			"name": "Tokyo National Museum",
			"address": "Tokyo, Japan",
			"types": ["museum"],
			"rating": 4.5,
			"review_count": 100,
			"latitude": 35.17,
			"longitude": 139.77
		}
	]

def test_missing_optional_attributes(monkeypatch):
	monkeypatch.setattr(google_places, "api_key", "test_key")

	mock_response = Mock()
	mock_response.json.return_value = {
		"places": [
			{
				"id": "123",
				"displayName": {"text": "New Restaurant"}
			}
		]
	}

	monkeypatch.setattr(google_places.requests, "post", Mock(return_value=mock_response))
	result = google_places.search_places("Restaurants in Tokyo")

	assert result == [
		{
			"id": "123",
			"name": "New Restaurant",
			"address": None,
			"types": [],
			"rating": None,
			"review_count": 0,
			"latitude": None,
			"longitude": None
		}
	]

def test_http_error(monkeypatch):
	monkeypatch.setattr(google_places, "api_key", "test_key")

	mock_response = Mock()
	mock_response.raise_for_status.side_effect = HTTPError("403 Forbidden")

	monkeypatch.setattr(google_places.requests, "post", Mock(return_value=mock_response))

	with pytest.raises(HTTPError):
		google_places.search_places("Museums in Tokyo")

def test_request_timeout(monkeypatch):
	monkeypatch.setattr(google_places, "api_key", "test_key")
	monkeypatch.setattr(google_places.requests, "post", Mock(side_effect=Timeout("Request timed out")))

	with pytest.raises(Timeout):
		google_places.search_places("Museums in Tokyo")

def test_custom_search_parameters(monkeypatch):
	monkeypatch.setattr(google_places, "api_key", "test_key")

	mock_response = Mock()
	mock_response.json.return_value = {"places": []}

	mock_post = Mock(return_value=mock_response)
	monkeypatch.setattr(google_places.requests, "post", mock_post)
	google_places.search_places("Parks in Paris", page_size=10)

	mock_post.assert_called_once()
	assert mock_post.call_args.kwargs["json"] == {
		"textQuery": "Parks in Paris",
		"pageSize": 10
	}