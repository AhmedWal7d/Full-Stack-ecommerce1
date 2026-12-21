package com.ecommerce.ecommerce.web;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Server-side geocoding proxy for the store map.
 *
 * <p>The browser never talks to the geocoder directly. Nominatim's usage policy
 * (https://operations.osmfoundation.org/policies/nominatim/) applies its limits
 * per application, not per visitor: the traffic of every user of the site counts
 * together, it asks for a proxy and for cached results, and it asks that the
 * provider can be switched without shipping a new app. So the calls go through
 * this service, which owns one shared rate limit, one shared cache, an
 * identifying User-Agent, and reads the provider, its base URL and the limits
 * from configuration instead of hard-coding them.
 *
 * <p>Only the Nominatim JSON shape is mapped today; another provider means one
 * more adapter, not a change to the app. Switching to another Nominatim
 * instance (or a mirror) is a property change only.
 */
@Service
public class GeocodeService {

	/** One place on the map, already shaped the way the frontend expects it. */
	public record GeoPlace(String id, String title, String label, double lat, double lon) {
	}

	private record Timed<T>(Instant expiresAt, T value) {
	}

	private static final String SUPPORTED_PROVIDER = "nominatim";

	/** Greater Cairo box: searches are limited to it. */
	private static final double CAIRO_WEST = 30.75;
	private static final double CAIRO_NORTH = 30.35;
	private static final double CAIRO_EAST = 31.70;
	private static final double CAIRO_SOUTH = 29.85;

	private final ObjectMapper mapper = new ObjectMapper();
	private final HttpClient http = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(5))
			.build();

	private final String provider;
	private final String baseUrl;
	private final String userAgent;
	private final long minIntervalMs;
	private final long cacheTtlSeconds;
	private final int cacheMaxEntries;
	private final long maxQueueWaitMs;

	private final Map<String, Timed<List<GeoPlace>>> searchCache = new ConcurrentHashMap<>();
	private final Map<String, Timed<GeoPlace>> reverseCache = new ConcurrentHashMap<>();

	/** Shared gate: one outbound call per interval across every user of the site. */
	private final Object gate = new Object();
	private long nextAllowedAt = 0L;

	public GeocodeService(
			@Value("${app.geocode.provider:nominatim}") String provider,
			@Value("${app.geocode.base-url:https://nominatim.openstreetmap.org}") String baseUrl,
			@Value("${app.geocode.user-agent:DakkanStore/1.0}") String userAgent,
			@Value("${app.geocode.min-interval-ms:1100}") long minIntervalMs,
			@Value("${app.geocode.cache-ttl-seconds:86400}") long cacheTtlSeconds,
			@Value("${app.geocode.cache-max-entries:500}") int cacheMaxEntries,
			@Value("${app.geocode.max-queue-wait-ms:3000}") long maxQueueWaitMs) {
		this.provider = provider;
		this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
		this.userAgent = userAgent;
		this.minIntervalMs = minIntervalMs;
		this.cacheTtlSeconds = cacheTtlSeconds;
		this.cacheMaxEntries = cacheMaxEntries;
		this.maxQueueWaitMs = maxQueueWaitMs;
	}

	/** Free-text Cairo address to up to {@code limit} candidate places. */
	public List<GeoPlace> search(String rawQuery, int limit) {
		String query = rawQuery == null ? "" : rawQuery.trim();
		if (query.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "query_required");
		}

		String key = "search:" + query.toLowerCase(Locale.ROOT) + ":" + limit;
		List<GeoPlace> cached = read(searchCache, key);
		if (cached != null) {
			return cached;
		}

		List<GeoPlace> places = requestSearch(query, limit);

		// Free-text matching wants every word to match a real place, so a street
		// plus a district that OSM files elsewhere ("شارع فيصل الهرم") finds
		// nothing. Retry once without the trailing word before giving up.
		String[] words = query.split("\\s+");
		if (places.isEmpty() && words.length >= 3) {
			places = requestSearch(String.join(" ", Arrays.copyOf(words, words.length - 1)), limit);
		}

		write(searchCache, key, places);
		return places;
	}

	/** A point on the map to the address at that point, or null when there is none. */
	public GeoPlace reverse(double lat, double lon) {
		String key = String.format(Locale.ROOT, "reverse:%.5f:%.5f", lat, lon);
		Timed<GeoPlace> cached = reverseCache.get(key);
		if (cached != null && cached.expiresAt().isAfter(Instant.now())) {
			return cached.value();
		}

		String path = "/reverse?format=jsonv2&addressdetails=1&zoom=18&accept-language=ar"
				+ "&lat=" + encode(Double.toString(lat))
				+ "&lon=" + encode(Double.toString(lon));

		JsonNode node = call(path);
		GeoPlace place = node.hasNonNull("place_id") ? toPlace(node) : null;
		putBounded(reverseCache, key, new Timed<>(expiry(), place));
		return place;
	}

	private List<GeoPlace> requestSearch(String query, int limit) {
		String path = "/search?format=jsonv2&addressdetails=1"
				+ "&limit=" + limit
				+ "&countrycodes=eg"
				+ "&accept-language=ar"
				+ "&viewbox=" + CAIRO_WEST + "," + CAIRO_NORTH + "," + CAIRO_EAST + "," + CAIRO_SOUTH
				+ "&bounded=1"
				+ "&q=" + encode(query);

		JsonNode node = call(path);
		List<GeoPlace> places = new ArrayList<>();
		if (node.isArray()) {
			for (JsonNode item : node) {
				places.add(toPlace(item));
			}
		}
		return places;
	}

	private JsonNode call(String pathAndQuery) {
		if (!SUPPORTED_PROVIDER.equalsIgnoreCase(provider)) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "geocode_provider_unsupported");
		}
		awaitSlot();

		HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + pathAndQuery))
				.header("User-Agent", userAgent)
				.header("Accept", "application/json")
				.header("Accept-Language", "ar")
				.timeout(Duration.ofSeconds(8))
				.GET()
				.build();

		try {
			HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
			if (response.statusCode() == 429) {
				throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "geocode_rate_limited");
			}
			if (response.statusCode() >= 400) {
				throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "geocode_upstream_error");
			}
			return mapper.readTree(response.body());
		}
		catch (ResponseStatusException ex) {
			throw ex;
		}
		catch (IOException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "geocode_unreachable", ex);
		}
		catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "geocode_interrupted", ex);
		}
		catch (RuntimeException ex) {
			// Jackson 3 throws unchecked exceptions on a malformed body.
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "geocode_bad_response", ex);
		}
	}

	/**
	 * Waits for the application's turn and books the next slot. The monitor is
	 * held on purpose: two visitors searching at the same moment queue here
	 * instead of both hitting the geocoder.
	 */
	private void awaitSlot() {
		synchronized (gate) {
			long wait = nextAllowedAt - System.currentTimeMillis();
			if (wait > maxQueueWaitMs) {
				throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "geocode_busy");
			}
			if (wait > 0) {
				try {
					Thread.sleep(wait);
				}
				catch (InterruptedException ex) {
					Thread.currentThread().interrupt();
					throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "geocode_interrupted", ex);
				}
			}
			nextAllowedAt = System.currentTimeMillis() + minIntervalMs;
		}
	}

	private GeoPlace toPlace(JsonNode node) {
		String displayName = node.path("display_name").asText("");
		String name = node.path("name").asText("");
		JsonNode address = node.path("address");

		String street = name.isEmpty() ? address.path("road").asText("") : name;
		String district = firstNonEmpty(
				address.path("suburb").asText(""),
				address.path("neighbourhood").asText(""),
				address.path("city").asText(""));

		String title = joinParts(street, district);
		if (title.isEmpty()) {
			int comma = displayName.indexOf(',');
			title = comma > 0 ? displayName.substring(0, comma).trim() : displayName;
		}

		return new GeoPlace(
				node.path("place_id").asText(""),
				title,
				displayName,
				node.path("lat").asDouble(0),
				node.path("lon").asDouble(0));
	}

	private static String firstNonEmpty(String... values) {
		for (String value : values) {
			if (value != null && !value.isBlank()) {
				return value;
			}
		}
		return "";
	}

	private static String joinParts(String first, String second) {
		if (first.isBlank()) {
			return second == null ? "" : second;
		}
		if (second == null || second.isBlank()) {
			return first;
		}
		return first + "، " + second;
	}

	private static String encode(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8);
	}

	private Instant expiry() {
		return Instant.now().plusSeconds(cacheTtlSeconds);
	}

	private <T> T read(Map<String, Timed<T>> cache, String key) {
		Timed<T> entry = cache.get(key);
		if (entry == null) {
			return null;
		}
		if (entry.expiresAt().isBefore(Instant.now())) {
			cache.remove(key);
			return null;
		}
		return entry.value();
	}

	private <T> void write(Map<String, Timed<T>> cache, String key, T value) {
		putBounded(cache, key, new Timed<>(expiry(), value));
	}

	private <T> void putBounded(Map<String, Timed<T>> cache, String key, Timed<T> value) {
		if (cache.size() >= cacheMaxEntries) {
			cache.entrySet().removeIf(entry -> entry.getValue().expiresAt().isBefore(Instant.now()));
			if (cache.size() >= cacheMaxEntries) {
				cache.clear();
			}
		}
		cache.put(key, value);
	}
}
