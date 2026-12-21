package com.ecommerce.ecommerce.web;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public geocoding endpoints for the store map. The browser calls these instead
 * of the geocoder, so the shared rate limit and cache in {@link GeocodeService}
 * apply to the whole site.
 */
@RestController
@RequestMapping(value = "/api/web/geocode", produces = MediaType.APPLICATION_JSON_VALUE)
public class WebGeocodeController {

	private final GeocodeService geocodeService;

	public WebGeocodeController(GeocodeService geocodeService) {
		this.geocodeService = geocodeService;
	}

	@GetMapping("/search")
	public List<GeocodeService.GeoPlace> search(
			@RequestParam("q") String query,
			@RequestParam(value = "limit", defaultValue = "5") int limit) {
		int capped = Math.max(1, Math.min(limit, 10));
		return geocodeService.search(query, capped);
	}

	@GetMapping("/reverse")
	public ResponseEntity<GeocodeService.GeoPlace> reverse(
			@RequestParam("lat") double lat,
			@RequestParam("lon") double lon) {
		GeocodeService.GeoPlace place = geocodeService.reverse(lat, lon);
		if (place == null) {
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.ok(place);
	}
}
