const BASE = import.meta.env.VITE_API_BASE_URL || "";

export async function api(path, { token, method = "GET", body } = {}) {
  const headers = { Accept: "application/json" };
  if (body !== undefined) headers["Content-Type"] = "application/json";
  if (token) headers.Authorization = `Bearer ${token}`;

  let response;
  try {
    response = await fetch(`${BASE}${path}`, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body)
    });
  } catch {
    throw new Error("Cannot connect to the backend. Make sure Spring Boot is running on port 8080.");
  }

  const raw = await response.text();
  let data = null;
  if (raw) {
    try { data = JSON.parse(raw); } catch { data = raw; }
  }
  if (!response.ok) {
    const message = (data && typeof data === "object" && (data.message || data.error || data.detail))
      || (typeof data === "string" && data)
      || `Request failed (${response.status})`;
    throw new Error(`${message}${response.status === 401 ? " — please sign in again." : ""}`);
  }
  return data;
}

export const money = value => new Intl.NumberFormat("en-IN", {
  style: "currency", currency: "INR", maximumFractionDigits: 2
}).format(Number(value || 0));

export const dateTime = value => value
  ? new Date(value).toLocaleString("en-IN", { dateStyle: "medium", timeStyle: "short" })
  : "Date to be announced";