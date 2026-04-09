window.FalconApi = (() => {
  const baseUrl = "/api/admin";
  function apiUrl(path) { return `${baseUrl}${path}`; }
  async function apiRequest(path, options = {}) {
    const response = await fetch(apiUrl(path), {
      headers: { "Content-Type": "application/json", ...(options.headers || {}) },
      credentials: "same-origin",
      ...options
    });
    const contentType = response.headers.get("content-type") || "";
    const payload = contentType.includes("application/json") ? await response.json() : null;
    if (!response.ok) {
      const message = payload?.message || payload?.error || "Request failed";
      const err = new Error(message);
      err.payload = payload;
      throw err;
    }
    return payload;
  }
  function showMessage(element, text, type = "success") {
    if (!element) return;
    element.textContent = text;
    element.className = `message ${type}`;
    element.style.display = "block";
  }
  function clearMessage(element) {
    if (!element) return;
    element.textContent = "";
    element.className = "message";
    element.style.display = "none";
  }
  function escapeHtml(value) {
    if (value === null || value === undefined) return "";
    return String(value)
      .replaceAll("&", "&amp;")
      .replaceAll("<", "&lt;")
      .replaceAll(">", "&gt;")
      .replaceAll('"', "&quot;")
      .replaceAll("'", "&#039;");
  }
  function formatDate(value) {
    if (!value) return "-";
    if (/^\d{4}-\d{2}-\d{2}$/.test(value)) {
      const [year, month, day] = value.split("-");
      return `${day}/${month}/${year}`;
    }
    return new Date(value).toLocaleDateString("en-IN");
  }
  function formatDateTime(value) { return value ? new Date(value).toLocaleString("en-IN") : "-"; }
  function todayValue() {
    const now = new Date();
    const local = new Date(now.getTime() - now.getTimezoneOffset() * 60000);
    return local.toISOString().slice(0, 10);
  }
  function formatValidationMessage(payload) {
    if (!payload) {
      return "Validation failed";
    }

    const fieldErrors = payload.fieldErrors || payload.errors;
    if (fieldErrors && typeof fieldErrors === "object") {
      const entries = Object.entries(fieldErrors);
      if (entries.length > 0) {
        return entries.map(([field, message]) => `${field}: ${message}`).join(" | ");
      }
    }

    return payload.message || payload.error || "Validation failed";
  }

  return {
    apiRequest,
    showMessage,
    clearMessage,
    escapeHtml,
    formatDate,
    formatDateTime,
    todayValue,
    formatValidationMessage
  };
})();
