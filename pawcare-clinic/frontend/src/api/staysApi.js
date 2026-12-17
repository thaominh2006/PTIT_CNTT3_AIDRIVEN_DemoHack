async function parseResponse(response) {
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data.error || `Yêu cầu thất bại (${response.status})`);
  return data;
}

export async function fetchHealth() {
  return parseResponse(await fetch("/api/health"));
}

export async function fetchStays({ status = "", petName = "" } = {}) {
  const params = new URLSearchParams();
  if (status) params.set("status", status);
  if (petName.trim()) params.set("petName", petName.trim());
  const query = params.toString();
  return parseResponse(await fetch(`/api/stays${query ? `?${query}` : ""}`));
}

export async function createStay(payload) {
  return parseResponse(await fetch("/api/stays", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  }));
}

export async function cancelStay(id) {
  return parseResponse(await fetch(`/api/stays/${id}/cancel`, { method: "POST" }));
}

export async function rescheduleStay(id, newDate) {
  return parseResponse(await fetch(`/api/stays/${id}/reschedule`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ newDate }),
  }));
}

export async function fetchHistory(id) {
  return parseResponse(await fetch(`/api/stays/${id}/history`));
}

export async function completeStay(id, loyaltyCode) {
  return parseResponse(await fetch(`/api/stays/${id}/complete`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ loyaltyCode }),
  }));
}

export async function fetchDailyReport(date) {
  const params = new URLSearchParams();
  if (date) params.set("date", date);
  return parseResponse(await fetch(`/api/reports/daily?${params.toString()}`));
}
