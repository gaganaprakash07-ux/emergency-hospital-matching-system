
import React, { useEffect, useMemo, useState } from "react";
import {
  MapContainer,
  TileLayer,
  Marker,
  Popup,
  Polyline,
  useMap,
} from "react-leaflet";

import L from "leaflet";
import "leaflet/dist/leaflet.css";

import markerIcon from "leaflet/dist/images/marker-icon.png";
import markerIcon2x from "leaflet/dist/images/marker-icon-2x.png";
import markerShadow from "leaflet/dist/images/marker-shadow.png";

const hospitalIcon = new L.Icon({
  iconUrl: markerIcon,
  iconRetinaUrl: markerIcon2x,
  shadowUrl: markerShadow,
  iconSize: [25, 41],
  iconAnchor: [12, 41],
  popupAnchor: [1, -34],
});

const patientIcon = new L.DivIcon({
  className: "patient-marker",
  html: `<div style="
    width:18px;
    height:18px;
    background:#2563eb;
    border:4px solid white;
    border-radius:50%;
    box-shadow:0 0 8px #2563eb;
  "></div>`,
  iconSize: [26, 26],
  iconAnchor: [13, 13],
});

function getCoordinates(place) {
  if (!place || typeof place !== "object") return null;

  const lat = Number(place.lat ?? place.latitude);
  const lng = Number(place.lng ?? place.lon ?? place.longitude);

  const hasLat =
    place.lat !== undefined || place.latitude !== undefined;

  const hasLng =
    place.lng !== undefined ||
    place.lon !== undefined ||
    place.longitude !== undefined;

  if (
    hasLat &&
    hasLng &&
    Number.isFinite(lat) &&
    Number.isFinite(lng) &&
    Math.abs(lat) <= 90 &&
    Math.abs(lng) <= 180
  ) {
    return [lat, lng];
  }

  return null;
}

function MoveMap({ position }) {
  const map = useMap();

  useEffect(() => {
    if (position) {
      map.flyTo(position, 14, { duration: 1.2 });
    }
  }, [position, map]);

  return null;
}

function FitRoute({ coordinates }) {
  const map = useMap();

  useEffect(() => {
    if (coordinates.length > 1) {
      map.fitBounds(coordinates, {
        padding: [45, 45],
        maxZoom: 15,
      });
    }
  }, [coordinates, map]);

  return null;
}

export default function MapView({
  hospitals = [],
  selected = null,
  patientLocation = null,
}) {
  const [currentPosition, setCurrentPosition] = useState(null);
  const [routeCoordinates, setRouteCoordinates] = useState([]);
  const [routeInfo, setRouteInfo] = useState(null);
  const [routeLoading, setRouteLoading] = useState(false);
  const [routeError, setRouteError] = useState("");

  const [address, setAddress] = useState("");
  const [addressLoading, setAddressLoading] = useState(false);
  const [locationName, setLocationName] = useState("");

  const selectedCoordinates = useMemo(
    () => getCoordinates(selected),
    [selected]
  );

  const patientCoordinates = useMemo(
    () => getCoordinates(patientLocation),
    [patientLocation]
  );

  const effectiveCurrentPosition =
    currentPosition || patientCoordinates;

  // Accept coordinates supplied by the parent component.
  useEffect(() => {
    if (patientCoordinates) {
      setCurrentPosition(patientCoordinates);
      setLocationName("Patient location");
    }
  }, [patientCoordinates]);

  // Search for a manually entered address.
  const searchAddress = async (event) => {
    event?.preventDefault();

    const query = address.trim();

    if (!query) {
      setRouteError("Please enter an address or area.");
      return;
    }

    setAddressLoading(true);
    setRouteError("");

    try {
      const url =
        "https://nominatim.openstreetmap.org/search" +
        `?format=jsonv2&limit=1&addressdetails=1&q=${encodeURIComponent(query)}`;

      const response = await fetch(url, {
        headers: {
          "Accept-Language": "en",
        },
      });

      if (!response.ok) {
        throw new Error("Address search is temporarily unavailable.");
      }

      const results = await response.json();

      if (!results.length) {
        throw new Error(
          "Address not found. Try entering a nearby area or landmark."
        );
      }

      const place = results[0];

      const coordinates = [
        Number(place.lat),
        Number(place.lon),
      ];

      if (
        !Number.isFinite(coordinates[0]) ||
        !Number.isFinite(coordinates[1])
      ) {
        throw new Error("Could not read the location coordinates.");
      }

      setCurrentPosition(coordinates);
      setLocationName(place.display_name);
      setRouteCoordinates([]);
      setRouteInfo(null);
      setRouteError("");
    } catch (error) {
      setRouteError(
        error.message || "Unable to find this address."
      );
    } finally {
      setAddressLoading(false);
    }
  };

  // Get the device's current GPS location.
  const getCurrentLocation = () => {
    if (!navigator.geolocation) {
      setRouteError("Geolocation is not supported by your browser.");
      return;
    }

    setRouteError("");

    navigator.geolocation.getCurrentPosition(
      (position) => {
        const coordinates = [
          position.coords.latitude,
          position.coords.longitude,
        ];

        setCurrentPosition(coordinates);
        setLocationName("Device GPS location");
        setAddress("");
      },
      () => {
        setRouteError(
          "Unable to get your location. Please allow location access."
        );
      },
      {
        enableHighAccuracy: true,
        timeout: 10000,
      }
    );
  };

  // Calculate the driving route using OSRM.
  useEffect(() => {
    if (!effectiveCurrentPosition || !selectedCoordinates) {
      setRouteCoordinates([]);
      setRouteInfo(null);
      return;
    }

    let cancelled = false;

    const getRoute = async () => {
      setRouteLoading(true);
      setRouteError("");
      setRouteCoordinates([]);
      setRouteInfo(null);

      try {
        const [startLat, startLng] = effectiveCurrentPosition;
        const [endLat, endLng] = selectedCoordinates;

        const url =
          "https://router.project-osrm.org/route/v1/driving/" +
          `${startLng},${startLat};${endLng},${endLat}` +
          "?overview=full&geometries=geojson";

        const response = await fetch(url);

        if (!response.ok) {
          throw new Error("Route service is unavailable.");
        }

        const data = await response.json();

        if (!data.routes || data.routes.length === 0) {
          throw new Error("No driving route was found.");
        }

        if (cancelled) return;

        const route = data.routes[0];

        const coordinates = route.geometry.coordinates.map(
          ([lng, lat]) => [lat, lng]
        );

        setRouteCoordinates(coordinates);

        setRouteInfo({
          distance: (route.distance / 1000).toFixed(2),
          duration: Math.round(route.duration / 60),
        });
      } catch (error) {
        if (!cancelled) {
          setRouteError(
            error.message || "Unable to calculate the route."
          );
        }
      } finally {
        if (!cancelled) {
          setRouteLoading(false);
        }
      }
    };

    getRoute();

    return () => {
      cancelled = true;
    };
  }, [effectiveCurrentPosition, selectedCoordinates]);

  const mapCenter =
    effectiveCurrentPosition ||
    selectedCoordinates ||
    [12.9716, 77.5946];

  return (
    <section className="map-section">
      <div className="map-heading">
        <div>
          <h2>Hospital Locations & Route</h2>
          <p>
            Find your location and view the route to a suitable hospital.
          </p>
        </div>

        <button
          className="location-button"
          onClick={getCurrentLocation}
          type="button"
        >
          📍 Get Current Location
        </button>
      </div>

      {/* Manual address search */}
      <form
        onSubmit={searchAddress}
        style={{
          display: "flex",
          gap: "10px",
          margin: "16px 0",
          flexWrap: "wrap",
        }}
      >
        <input
          type="text"
          value={address}
          onChange={(event) => setAddress(event.target.value)}
          placeholder="Enter patient address, area or landmark..."
          aria-label="Patient address"
          style={{
            flex: "1",
            minWidth: "220px",
            padding: "12px 14px",
            border: "1px solid #d1d5db",
            borderRadius: "9px",
            fontSize: "14px",
          }}
        />

        <button
          type="submit"
          disabled={addressLoading}
          className="location-button"
        >
          {addressLoading ? "Searching..." : "Search Location"}
        </button>
      </form>

      {locationName && (
        <p style={{ fontSize: "13px", color: "#475569", marginBottom: "12px" }}>
          <strong>Starting location:</strong> {locationName}
        </p>
      )}

      <div className="hospital-map">
        <MapContainer
          center={mapCenter}
          zoom={13}
          scrollWheelZoom={true}
          style={{
            height: "450px",
            width: "100%",
            borderRadius: "14px",
          }}
        >
          <MoveMap position={mapCenter} />
          <FitRoute coordinates={routeCoordinates} />

          <TileLayer
            attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
            url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
          />

          {/* Hospital markers */}
          {hospitals.map((hospital) => {
            const coordinates = getCoordinates(hospital);

            if (!coordinates) return null;

            return (
              <Marker
                key={hospital.id}
                position={coordinates}
                icon={hospitalIcon}
              >
                <Popup>
                  <div style={{ minWidth: "190px" }}>
                    <h3>{hospital.name}</h3>
                    <p>
                      <strong>Address:</strong>{" "}
                      {hospital.address || "Not available"}
                    </p>
                    <p>
                      <strong>Specialties:</strong>{" "}
                      {hospital.specialties?.join(", ") || "Not available"}
                    </p>
                    <p>
                      <strong>ICU Beds:</strong>{" "}
                      {hospital.beds ?? "Not available"}
                    </p>
                    <p>
                      <strong>Status:</strong>{" "}
                      {hospital.status || "Not available"}
                    </p>
                  </div>
                </Popup>
              </Marker>
            );
          })}

          {/* Patient starting location */}
          {effectiveCurrentPosition && (
            <Marker
              position={effectiveCurrentPosition}
              icon={patientIcon}
            >
              <Popup>
                <strong>Patient Starting Location</strong>
                <p>{locationName || "Route starting point"}</p>
              </Popup>
            </Marker>
          )}

          {/* Driving route */}
          {routeCoordinates.length > 0 && (
            <Polyline
              positions={routeCoordinates}
              pathOptions={{
                color: "#2563eb",
                weight: 6,
                opacity: 0.85,
              }}
            />
          )}
        </MapContainer>
      </div>

      <div className="map-legend">
        <span>
          <span className="legend-dot hospital-dot"></span>
          Hospitals
        </span>

        <span>
          <span className="legend-dot patient-dot"></span>
          Patient Location
        </span>

        <span>
          <span className="legend-dot route-dot"></span>
          Driving Route
        </span>
      </div>

      {routeLoading && (
        <p className="route-message">
          Calculating driving route...
        </p>
      )}

      {routeInfo && (
        <div className="route-info">
          <h3>Route Information</h3>

          <p>
            <strong>Selected Hospital:</strong>{" "}
            {selected?.name || "Hospital"}
          </p>

          <p>
            <strong>Driving Distance:</strong>{" "}
            {routeInfo.distance} km
          </p>

          <p>
            <strong>Estimated Travel Time:</strong>{" "}
            {routeInfo.duration} minutes
          </p>

          <p>
            <strong>Travel Mode:</strong> Car / Road
          </p>
        </div>
      )}

      {routeError && (
        <p className="map-error">{routeError}</p>
      )}

      {!effectiveCurrentPosition && (
        <p className="route-message">
          Enter an address or use GPS to set the patient's starting location.
        </p>
      )}

      <p className="map-note">
        Note: Address lookup uses OpenStreetMap Nominatim.
        Route and travel-time information uses the public OSRM demo
        service. These services are for demonstration only and are
        not intended for real emergency navigation.
      </p>
    </section>
  );
}
