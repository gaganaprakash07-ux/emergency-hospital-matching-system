
import MapView from "./MapView";
import { useEffect, useMemo, useState } from "react";
import {
  Activity, Ambulance, ArrowRight, Bed, Bell,
  CheckCircle2, Clock, Cross, Filter, HeartPulse,
  Hospital, MapPin, Menu, Navigation, Search,
  ShieldCheck, Stethoscope, X, LocateFixed, Phone,
  User
} from "lucide-react";
import "./styles.css";

const API_URL = import.meta.env.VITE_API_BASE_URL || "";
const MOCK_MODE = import.meta.env.VITE_USE_MOCK_DATA !== "false";

const sampleHospitals = [
  {
    id: 1,
    name: "CityCare Multispeciality Hospital",
    address: "Residency Road, Bengaluru",
    lat: 12.9719,
    lng: 77.6011,
    phone: "08023456789",
    beds: 4,
    specialties: ["Cardiology", "Emergency Medicine", "Critical Care"],
    doctorAvailable: true,
    equipment: true,
    status: "Available"
  },
  {
    id: 2,
    name: "St. Mary's Medical Centre",
    address: "Richmond Town, Bengaluru",
    lat: 12.9668,
    lng: 77.6068,
    phone: "08023456780",
    beds: 2,
    specialties: ["Emergency Medicine", "Orthopedics"],
    doctorAvailable: true,
    equipment: true,
    status: "Available"
  },
  {
    id: 3,
    name: "NorthStar Emergency Centre",
    address: "Vasanth Nagar, Bengaluru",
    lat: 12.9892,
    lng: 77.5946,
    phone: "08023456782",
    beds: 3,
    specialties: ["Cardiology", "Neurology", "Critical Care"],
    doctorAvailable: true,
    equipment: false,
    status: "Available"
  },
  {
    id: 4,
    name: "GreenCross General Hospital",
    address: "Wilson Garden, Bengaluru",
    lat: 12.9538,
    lng: 77.5984,
    phone: "08023456781",
    beds: 0,
    specialties: ["General Surgery"],
    doctorAvailable: false,
    equipment: true,
    status: "Limited"
  }
];

const conditions = [
  "Chest pain",
  "Road traffic injury",
  "Breathing difficulty",
  "Stroke symptoms",
  "Severe bleeding",
  "Other emergency"
];

const specialists = [
  "Cardiology",
  "Emergency Medicine",
  "Neurology",
  "Orthopedics",
  "General Surgery",
  "Critical Care",
  "Not sure"
];

function distanceKm(a, b) {
  if (!a || !b) return null;

  const rad = value => value * Math.PI / 180;
  const dLat = rad(b.lat - a.lat);
  const dLng = rad(b.lng - a.lng);

  const x =
    Math.sin(dLat / 2) ** 2 +
    Math.cos(rad(a.lat)) *
    Math.cos(rad(b.lat)) *
    Math.sin(dLng / 2) ** 2;

  return 6371 * 2 * Math.atan2(
    Math.sqrt(x),
    Math.sqrt(1 - x)
  );
}

function calculateDemoScore(hospital, form) {
  let score = 45;

  if (
    form.specialist === "Not sure" ||
    hospital.specialties.includes(form.specialist)
  ) score += 25;

  if (form.icu !== "Yes" || hospital.beds > 0) score += 15;

  if (form.equipment !== "Required" || hospital.equipment) {
    score += 10;
  }

  if (hospital.doctorAvailable) score += 5;

  if (form.icu === "Yes" && hospital.beds === 0) {
    score -= 25;
  }

  if (form.equipment === "Required" && !hospital.equipment) {
    score -= 15;
  }

  return Math.max(0, Math.min(99, score));
}

function StatCard({ icon: Icon, title, value, detail }) {
  return (
    <div className="stat-card">
      <div className="stat-icon"><Icon size={21} /></div>
      <div>
        <p>{title}</p>
        <h2>{value}</h2>
        <small>{detail}</small>
      </div>
    </div>
  );
}

function HospitalCard({
  hospital,
  selected,
  onSelect,
  onDetails,
  onRefer
}) {
  return (
    <article className={`hospital-card ${selected ? "selected" : ""}`}>
      <div className="hospital-heading">
        <div className="hospital-icon">
          <Hospital size={22} />
        </div>

        <div className="hospital-name">
          <h3>{hospital.name}</h3>
          <p><MapPin size={13} /> {hospital.address}</p>
        </div>

        <span className={`status ${
          hospital.status === "Available" ? "available" : "limited"
        }`}>
          {hospital.status}
        </span>
      </div>

      <div className="match-row">
        <strong>{hospital.score ?? "--"}% match</strong>
        <span>
          <Navigation size={14} />
          {hospital.distance != null
            ? `${hospital.distance.toFixed(1)} km`
            : "Distance unavailable"}
        </span>
      </div>

      <div className="resource-grid">
        <div>
          <Bed size={16} />
          <span>ICU beds</span>
          <strong>{hospital.beds ?? "Unknown"}</strong>
        </div>

        <div>
          <Stethoscope size={16} />
          <span>Doctor</span>
          <strong>{hospital.doctorAvailable ? "Listed" : "Not listed"}</strong>
        </div>

        <div>
          <Activity size={16} />
          <span>Equipment</span>
          <strong>{hospital.equipment ? "Listed" : "Not listed"}</strong>
        </div>
      </div>

      <p className="specialty">
        Specialties: {hospital.specialties?.join(", ") || "Not provided"}
      </p>

      <div className="card-actions">
        <button className="button secondary" onClick={() => onDetails(hospital)}>
          Details
        </button>

        <button className="button secondary" onClick={() => onSelect(hospital)}>
          Show map
        </button>

        <button className="button primary" onClick={() => onRefer(hospital)}>
          Request referral <ArrowRight size={14} />
        </button>
      </div>
    </article>
  );
}
const formatReferralDate = (createdAt) => {
  if (!createdAt) return "Date unavailable";

  const hasTimezone = /Z|[+-]\d{2}:\d{2}$/i.test(createdAt);
  const dateValue = hasTimezone ? createdAt : `${createdAt}Z`;

  const date = new Date(dateValue);

  if (Number.isNaN(date.getTime())) {
    return "Date unavailable";
  }

  return date.toLocaleString("en-IN", {
    timeZone: "Asia/Kolkata"
  });
};
export default function App() {
  const [page, setPage] = useState("matching");

  const [form, setForm] = useState({
    patientName: "",
    age: "",
    gender: "",
    phone: "",
    condition: "Chest pain",
    urgency: "High",
    specialist: "Cardiology",
    icu: "Yes",
    equipment: "Required",
    location: ""
  });

  const [patientLocation, setPatientLocation] = useState(null);
  const [hospitals, setHospitals] = useState(sampleHospitals);
  const [results, setResults] = useState([]);
  const [selected, setSelected] = useState(sampleHospitals[0]);

  const [referrals, setReferrals] = useState(() => {
    try {
      return JSON.parse(
        localStorage.getItem("careroute-referrals") || "[]"
      );
    } catch {
      return [];
    }
  });

  const [search, setSearch] = useState("");
  const [sort, setSort] = useState("match");
  const [notice, setNotice] = useState(
    "Demo mode: sample hospital data is being used."
  );
  const [loading, setLoading] = useState(false);
  const [locationLoading, setLocationLoading] = useState(false);
  const [details, setDetails] = useState(null);
  const [menuOpen, setMenuOpen] = useState(false);

  useEffect(() => {
    localStorage.setItem(
      "careroute-referrals",
      JSON.stringify(referrals)
    );
  }, [referrals]);

  useEffect(() => {
    if (!MOCK_MODE && API_URL) {
      fetch(`${API_URL}/api/referrals`)
        .then(res => res.ok ? res.json() : [])
        .then(data => {
          if (Array.isArray(data) && data.length > 0) {
            setReferrals(data);
          }
        })
        .catch(() => {});
    }
  }, []);

  function updateForm(event) {
    setForm(current => ({
      ...current,
      [event.target.name]: event.target.value
    }));
  }

  async function findHospitals(event) {
    event.preventDefault();
    setLoading(true);

    try {
      if (!MOCK_MODE && API_URL) {
        const response = await fetch(`${API_URL}/api/hospitals/match`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ ...form, patientLocation })
        });

        if (!response.ok) {
          throw new Error("Hospital matching API failed.");
        }

        const data = await response.json();
        const list = Array.isArray(data)
          ? data
          : data.hospitals || data.recommendations || [];

        setHospitals(list);
        setResults(list);
        setSelected(list[0] || null);
        setNotice("Hospital results received from backend.");
      } else {
        const list = hospitals.map(hospital => ({
          ...hospital,
          score: calculateDemoScore(hospital, form),
          distance: patientLocation
            ? distanceKm(patientLocation, {
                lat: hospital.lat,
                lng: hospital.lng
              })
            : null
        }));

        list.sort((a, b) => b.score - a.score);

        setResults(list);
        setSelected(list[0] || null);

        setNotice(
          "Demo matching completed. Scores are illustrative, not AI predictions."
        );
      }
    } catch (error) {
      setNotice(error.message);
    } finally {
      setLoading(false);
    }
  }

  function getLocation() {
    if (!navigator.geolocation) {
      setNotice("Geolocation is not supported by this browser.");
      return;
    }

    setLocationLoading(true);

    navigator.geolocation.getCurrentPosition(
      ({ coords }) => {
        const location = {
          lat: coords.latitude,
          lng: coords.longitude
        };

        setPatientLocation(location);

        setForm(current => ({
          ...current,
          location: `${location.lat.toFixed(5)}, ${location.lng.toFixed(5)}`
        }));

        setNotice("Your current browser location was added.");
        setLocationLoading(false);
      },
      () => {
        setNotice("Location permission denied or location unavailable.");
        setLocationLoading(false);
      }
    );
  }

  async function createReferral(hospital) {
    if (
      !form.patientName.trim() ||
      !form.age ||
      !form.gender ||
      !form.phone.trim()
    ) {
      setNotice(
        "Please enter the patient's name, age, gender and phone number before requesting a referral."
      );
      return;
    }

    const payload = {
      patientName: form.patientName,
      age: parseInt(form.age, 10) || null,
      gender: form.gender,
      phone: form.phone,
      hospitalId: hospital.id,
      condition: form.condition,
      urgency: form.urgency,
      specialist: form.specialist,
      icuRequired: form.icu === "Yes",
      specialEquipmentRequired: form.equipment === "Required",
      location: form.location || (patientLocation ? `${patientLocation.lat.toFixed(5)}, ${patientLocation.lng.toFixed(5)}` : "Unknown location"),
      patientLatitude: patientLocation?.lat || null,
      patientLongitude: patientLocation?.lng || null
    };

    if (!MOCK_MODE && API_URL) {
      try {
        const response = await fetch(`${API_URL}/api/referrals`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload)
        });

        if (response.ok) {
          const savedReferral = await response.json();
          setReferrals(current => [savedReferral, ...current]);
          setPage("referrals");
          setNotice(`Referral ${savedReferral.id} created and recorded in database!`);
          return;
        }
      } catch (err) {
        console.warn("Backend referral creation failed, falling back to local mode:", err.message);
      }
    }

    const referral = {
      id: `CR-${Date.now().toString().slice(-7)}`,
      hospital: { ...hospital },
      patient: {
        name: form.patientName,
        age: form.age,
        gender: form.gender,
        phone: form.phone,
        location: form.location
      },
      status: "Pending confirmation",
      condition: form.condition,
      urgency: form.urgency,
      specialist: form.specialist,
      createdAt: new Date().toISOString()
    };

    setReferrals(current => [referral, ...current]);
    setPage("referrals");

    setNotice(
      "Demo referral created. (Local fallback mode)"
    );
  }

  // NEW: Create a referral with the next untried recommended hospital.
  function createNextReferral(referral) {
    const rankedHospitals = results.length > 0 ? results : hospitals;
    const patientPhone = referral.patient?.phone;

    const triedHospitalIds = referrals
      .filter(existing =>
        patientPhone
          ? existing.patient?.phone === patientPhone
          : existing.id === referral.id
      )
      .map(existing => existing.hospital?.id);

    const nextHospital = rankedHospitals.find(
      hospital => !triedHospitalIds.includes(hospital.id)
    );

    if (!nextHospital) {
      setNotice(
        "No more untried hospitals are available in the current recommendations. Try a new hospital search."
      );
      return;
    }

    const nextReferral = {
      id: `CR-${Date.now().toString().slice(-7)}`,
      hospital: { ...nextHospital },
      patient: { ...referral.patient },
      status: "Pending confirmation",
      condition: referral.condition,
      urgency: referral.urgency,
      specialist: referral.specialist,
      createdAt: new Date().toISOString(),
      previousReferralId: referral.id
    };

    setReferrals(current => [nextReferral, ...current]);
    setSelected(nextHospital);

    setNotice(
      `New demo referral created for ${nextHospital.name}. Patient information has been carried forward.`
    );
  }

  async function updateReferral(id, status) {
    if (!MOCK_MODE && API_URL) {
      try {
        const response = await fetch(
          `${API_URL}/api/referrals/${id}/status`,
          {
            method: "PATCH",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ status })
          }
        );

        if (!response.ok) throw new Error("Could not update referral.");
      } catch (error) {
        setNotice(error.message);
        return;
      }
    }

    setReferrals(current =>
      current.map(referral =>
        referral.id === id ? { ...referral, status } : referral
      )
    );

    setNotice(`Referral status changed to ${status}.`);
  }

  const filteredResults = useMemo(() => {
    let list = results.filter(h =>
      `${h.name} ${h.address} ${(h.specialties || []).join(" ")}`
        .toLowerCase()
        .includes(search.toLowerCase())
    );

    return [...list].sort((a, b) =>
      sort === "distance"
        ? (a.distance ?? 9999) - (b.distance ?? 9999)
        : (b.score ?? 0) - (a.score ?? 0)
    );
  }, [results, search, sort]);

  const available = hospitals.filter(
    h => h.status === "Available"
  ).length;

  return (
    <div className="app-shell">
      <aside className={`sidebar ${menuOpen ? "open" : ""}`}>
        <div className="brand">
          <div className="brand-logo"><Cross size={25} /></div>
          <div>
            <h2>CareRoute</h2>
            <p>Emergency coordination</p>
          </div>
          <button className="close-menu" onClick={() => setMenuOpen(false)}>
            <X size={18} />
          </button>
        </div>

        <p className="sidebar-label">WORKSPACE</p>

        <button
          className={`nav-item ${page === "matching" ? "active" : ""}`}
          onClick={() => { setPage("matching"); setMenuOpen(false); }}
        >
          <Search size={18} /> Hospital matching
        </button>

        <button
          className={`nav-item ${page === "referrals" ? "active" : ""}`}
          onClick={() => { setPage("referrals"); setMenuOpen(false); }}
        >
          <CheckCircle2 size={18} /> Referral tracking
          <span className="nav-count">{referrals.length}</span>
        </button>

        <div className="sidebar-bottom">
          <div className="help-card">
            <ShieldCheck size={22} />
            <h4>Safety notice</h4>
            <p>
              This is a demonstration application. It does not contact
              hospitals or emergency services.
            </p>
          </div>

          <div className="profile">
            <div className="avatar">EC</div>
            <div>
              <strong>Emergency Coordinator</strong>
              <p>Demo workspace</p>
            </div>
          </div>
        </div>
      </aside>

      <main className="main-content">
        <header className="topbar">
          <button className="menu-button" onClick={() => setMenuOpen(!menuOpen)}>
            <Menu size={21} />
          </button>

          <div className="breadcrumb">
            Emergency coordination / <strong>{page}</strong>
          </div>

          <div className="topbar-right">
            <span className="demo-label">● DEMO MODE</span>
            <button
              className="icon-button"
              onClick={() => setNotice("No live notifications are connected.")}
            >
              <Bell size={18} />
            </button>
          </div>
        </header>

        <div className="page-content">
          <div className="page-heading">
            <div>
              <p className="eyebrow">
                <HeartPulse size={15} /> EMERGENCY RESPONSE WORKSPACE
              </p>
              <h1>
                {page === "matching"
                  ? "Find the right hospital"
                  : "Referral tracking"}
              </h1>
              <p className="page-description">
                Match patient needs with hospital capabilities, not just distance.
              </p>
            </div>
            <span className="demo-badge">Prototype</span>
          </div>

          {notice && (
            <div className="notice">
              <ShieldCheck size={17} />
              <span>{notice}</span>
              <button onClick={() => setNotice("")}><X size={16} /></button>
            </div>
          )}

          {page === "matching" && (
            <>
              <div className="safety-banner">
                <Ambulance size={25} />
                <div>
                  <strong>Demonstration mode</strong>
                  <p>
                    Hospital records are sample data. In a real emergency,
                    contact local emergency services.
                  </p>
                </div>
              </div>

              <div className="stats-grid">
                <StatCard
                  icon={Hospital}
                  title="Hospitals in demo"
                  value={hospitals.length}
                  detail="Sample directory"
                />
                <StatCard
                  icon={CheckCircle2}
                  title="Listed available"
                  value={available}
                  detail="Not live-confirmed"
                />
                <StatCard
                  icon={Stethoscope}
                  title="Potential matches"
                  value={results.filter(h => (h.score || 0) >= 70).length}
                  detail="Demo score ≥ 70"
                />
                <StatCard
                  icon={Clock}
                  title="Total referrals"
                  value={referrals.length}
                  detail="Browser records"
                />
              </div>

              <div className="section-heading">
                <div>
                  <h2>Emergency patient details</h2>
                  <p>Enter the patient's information and requirements.</p>
                </div>
                <span className="step-label">STEP 01</span>
              </div>

              <form className="patient-form" onSubmit={findHospitals}>
                <h3 className="form-subheading">
                  <User size={18} /> Patient information
                </h3>

                <div className="form-grid">
                  <label>
                    Patient name
                    <input
                      name="patientName"
                      value={form.patientName}
                      onChange={updateForm}
                      placeholder="Enter patient name"
                    />
                  </label>

                  <label>
                    Age
                    <input
                      name="age"
                      type="number"
                      min="0"
                      max="120"
                      value={form.age}
                      onChange={updateForm}
                      placeholder="Enter age"
                    />
                  </label>

                  <label>
                    Gender
                    <select name="gender" value={form.gender} onChange={updateForm}>
                      <option value="">Select gender</option>
                      <option>Male</option>
                      <option>Female</option>
                      <option>Other</option>
                      <option>Prefer not to say</option>
                    </select>
                  </label>

                  <label>
                    Patient contact number
                    <input
                      name="phone"
                      type="tel"
                      value={form.phone}
                      onChange={updateForm}
                      placeholder="Enter contact number"
                    />
                  </label>
                </div>

                <h3 className="form-subheading">
                  <HeartPulse size={18} /> Emergency requirements
                </h3>

                <div className="form-grid">
                  <label>
                    Medical condition
                    <select name="condition" value={form.condition} onChange={updateForm}>
                      {conditions.map(v => <option key={v}>{v}</option>)}
                    </select>
                  </label>

                  <label>
                    Emergency urgency
                    <select name="urgency" value={form.urgency} onChange={updateForm}>
                      <option>Critical</option>
                      <option>High</option>
                      <option>Moderate</option>
                    </select>
                  </label>

                  <label>
                    Required specialist
                    <select name="specialist" value={form.specialist} onChange={updateForm}>
                      {specialists.map(v => <option key={v}>{v}</option>)}
                    </select>
                  </label>

                  <label>
                    ICU bed required?
                    <select name="icu" value={form.icu} onChange={updateForm}>
                      <option>Yes</option>
                      <option>No</option>
                      <option>Unknown</option>
                    </select>
                  </label>

                  <label>
                    Special equipment
                    <select name="equipment" value={form.equipment} onChange={updateForm}>
                      <option>Required</option>
                      <option>Not required</option>
                      <option>Unknown</option>
                    </select>
                  </label>

                  <label>
                    Patient location
                    <div className="location-input">
                      <MapPin size={16} />
                      <input
                        name="location"
                        value={form.location}
                        onChange={updateForm}
                        placeholder="Enter area or coordinates"
                      />
                    </div>
                    <button
                      type="button"
                      className="location-button"
                      onClick={getLocation}
                      disabled={locationLoading}
                    >
                      <LocateFixed size={14} />
                      {locationLoading ? "Getting location..." : "Use my current location"}
                    </button>
                  </label>
                </div>

                <div className="form-footer">
                  <p><ShieldCheck size={16} /> Use fictional details in this prototype.</p>
                  <button className="button primary" type="submit" disabled={loading}>
                    <Search size={16} />
                    {loading ? "Finding hospitals..." : "Find suitable hospitals"}
                  </button>
                </div>
              </form>

              <div className="section-heading results-heading">
                <div>
                  <h2>Recommended hospitals</h2>
                  <p>
                    {results.length
                      ? "Results based on the selected requirements."
                      : "Submit patient details to calculate demo match scores."}
                  </p>
                </div>

                <label className="sort-control">
                  <Filter size={14} />
                  <select value={sort} onChange={e => setSort(e.target.value)}>
                    <option value="match">Best match</option>
                    <option value="distance">Nearest first</option>
                  </select>
                </label>
              </div>

              <div className="results-layout">
                <section className="hospital-list">
                  <div className="search-bar">
                    <Search size={16} />
                    <input
                      value={search}
                      onChange={e => setSearch(e.target.value)}
                      placeholder="Search hospitals or specialties"
                    />
                  </div>

                  {filteredResults.length ? (
                    filteredResults.map(hospital => (
                      <HospitalCard
                        key={hospital.id}
                        hospital={hospital}
                        selected={selected?.id === hospital.id}
                        onSelect={setSelected}
                        onDetails={setDetails}
                        onRefer={createReferral}
                      />
                    ))
                  ) : (
                    <div className="empty-state">
                      <Search size={28} />
                      <h3>No hospitals found</h3>
                      <p>Submit a search or try another search term.</p>
                    </div>
                  )}
                </section>

                <MapView
                  hospitals={hospitals}
                  selected={selected}
                  patientLocation={patientLocation}
                />
              </div>
            </>
          )}

          {page === "referrals" && (
            <section className="referral-panel">
              <div className="section-heading">
                <div>
                  <h2>Referral requests</h2>
                  <p>Demo requests stored in this browser.</p>
                </div>
                <span className="step-label">{referrals.length} TOTAL</span>
              </div>

              {!referrals.length ? (
                <div className="empty-state">
                  <h3>No referral requests yet</h3>
                  <p>Go to Hospital matching and request a referral.</p>
                  <button className="button primary" onClick={() => setPage("matching")}>
                    Hospital matching <ArrowRight size={14} />
                  </button>
                </div>
              ) : referrals.map(referral => {
                const accepted = referral.status === "Accepted (demo)";
                const rejected = referral.status === "Rejected (demo)";
                const patient = referral.patient || {};
                const hospital = referral.hospital || {};

                return (
                  <article className="referral-card" key={referral.id}>
                    <div className="referral-card-top">
                      <div>
                        <p className="eyebrow">REFERRAL {referral.id}</p>
                        <h3>{hospital.name || "Unknown hospital"}</h3>
                        <p>{hospital.address || ""}</p>
                      </div>

                      <span className={`status ${
                        accepted
                          ? "available"
                          : rejected
                            ? "rejected"
                            : "limited"
                      }`}>
                        {referral.status}
                      </span>
                    </div>

                    <div className="referral-meta">
                      <span><Activity size={14} /> {referral.condition}</span>
                      <span><Stethoscope size={14} /> {referral.specialist}</span>
                      <span><Clock size={14} /> {formatReferralDate(referral.createdAt)}</span>
                    </div>

                    {accepted && ( 
                      <div className="accepted-contact-section">
                        <div className="accepted-heading">
                          <CheckCircle2 size={20} />
                          <div>
                            <h3>Referral accepted</h3>
                            <p>Patient and hospital contact information</p>
                          </div>
                        </div>

                        <div className="contact-details-grid">
                          <div className="contact-detail-card">
                            <h4><User size={17} /> Patient information</h4>
                            <p><strong>Name:</strong> {patient.name || "Not provided"}</p>
                            <p><strong>Age:</strong> {patient.age || "Not provided"}</p>
                            <p><strong>Gender:</strong> {patient.gender || "Not provided"}</p>
                            <p><strong>Condition:</strong> {referral.condition}</p>
                            <p><strong>Location:</strong> {patient.location || "Not provided"}</p>
                            <p><strong>Phone:</strong> {patient.phone || "Not provided"}</p>

                            {patient.phone && (
                              <a
                                className="button primary call-button"
                                href={`tel:${patient.phone.replace(/[^\d+]/g, "")}`}
                              >
                                <Phone size={16} /> Call Patient
                              </a>
                            )}
                          </div>

                          <div className="contact-detail-card">
                            <h4><Hospital size={17} /> Hospital information</h4>
                            <p><strong>Name:</strong> {referral.hospital.name}</p>
                            <p><strong>Address:</strong> {referral.hospital.address}</p>
                            <p><strong>Specialties:</strong> {referral.hospital.specialties?.join(", ") || "Not available"}</p>
                            <p><strong>Hospital phone:</strong> {referral.hospital.phone || "Not provided"}</p>

                            {referral.hospital.phone && (
                              <a
                                className="button primary call-button"
                                href={`tel:${referral.hospital.phone.replace(/[^\d+]/g, "")}`}
                              >
                                <Phone size={16} /> Call Hospital
                              </a>
                            )}
                          </div>
                        </div>

                        <p className="demo-explain">
                          Contact numbers are fictional demo numbers. Acceptance is simulated and does not represent a real hospital confirmation.
                        </p>
                      </div>
                    )}

                    {!accepted && (
                      <p className="demo-explain">
                        Contact details will appear here after simulated hospital acceptance.
                      </p>
                    )}

                    {rejected && (
                      <div className="next-hospital-section">
                        <p>
                          This hospital rejected the referral. You can try the next recommended hospital.
                        </p>
                        <button
                          className="find-next-button"
                          onClick={() => createNextReferral(referral)}
                        >
                          <Hospital size={16} />
                          Find Next Hospital
                          <ArrowRight size={16} />
                        </button>
                      </div>
                    )}

                    <div className="referral-actions">
                      <button
                        className="button primary"
                        onClick={() => updateReferral(referral.id, "Accepted (demo)")}
                      >
                        Simulate acceptance
                      </button>

                      <button
                        className="button secondary"
                        onClick={() => updateReferral(referral.id, "Rejected (demo)")}
                      >
                        Simulate rejection
                      </button>

                      <button
                        className="button secondary"
                        onClick={() => updateReferral(referral.id, "Pending confirmation")}
                      >
                        Mark pending
                      </button>
                    </div>
                  </article>
                );
              })}
            </section>
          )}

          <footer className="page-footer">
            <span>CareRoute · Emergency hospital matching prototype</span>
            <span><ShieldCheck size={14} /> Sample data · Not for clinical use</span>
          </footer>
        </div>
      </main>

      {details && (
        <div className="modal-backdrop" onClick={() => setDetails(null)}>
          <section
            className="details-modal"
            role="dialog"
            aria-modal="true"
            onClick={e => e.stopPropagation()}
          >
            <button className="modal-close" onClick={() => setDetails(null)}>
              <X size={19} />
            </button>

            <div className="hospital-icon"><Hospital size={24} /></div>
            <p className="eyebrow">SAMPLE HOSPITAL PROFILE</p>
            <h2>{details.name}</h2>
            <p>{details.address}</p>

            <div className="detail-grid">
              <div><span>ICU beds</span><strong>{details.beds}</strong></div>
              <div><span>Doctor availability</span><strong>{details.doctorAvailable ? "Listed" : "Not listed"}</strong></div>
              <div><span>Equipment</span><strong>{details.equipment ? "Listed" : "Not listed"}</strong></div>
              <div><span>Status</span><strong>{details.status}</strong></div>
            </div>

            <h4>Specialties</h4>
            <p>{details.specialties.join(", ")}</p>

            <p className="demo-explain">
              These are fictional demonstration records, not verified hospital details.
            </p>

            <div className="modal-actions">
              <button className="button secondary" onClick={() => {
                setSelected(details);
                setDetails(null);
              }}>
                Show on map
              </button>

              <button className="button primary" onClick={() => {
                createReferral(details);
                setDetails(null);
              }}>
                Request referral
              </button>
            </div>
          </section>
        </div>
      )}
    </div>
  );
}
