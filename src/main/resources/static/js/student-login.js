(() => {
  const { apiRequest, showMessage, clearMessage, escapeHtml, formatValidationMessage } = window.FalconApi;

  const form = document.getElementById("studentLoginForm");
  const messageBox = document.getElementById("studentLoginMessage");
  const portalCard = document.getElementById("studentPortalCard");

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    clearMessage(messageBox);

    const userId = document.getElementById("slUserId").value.trim();
    const password = document.getElementById("slPassword").value;

    if (!userId || !password) {
      showMessage(messageBox, "Please enter user ID and password.", "error");
      return;
    }

    try {
      const response = await apiRequest("/auth/student/login", {
        method: "POST",
        body: JSON.stringify({ userId, password })
      });
      const login = response.data;

      showMessage(messageBox, login.message || "Login successful", "success");
      portalCard.innerHTML = `
        <strong>${escapeHtml(login.fullName)}</strong>
        <span>User ID: ${escapeHtml(login.userId)}</span><br />
        <span>Student ID: ${login.studentId}</span><br />
        <span>Session: active</span>
      `;
      sessionStorage.setItem("studentLoginUser", login.userId);
      setTimeout(() => {
        window.location.href = "/index.html";
      }, 800);
    } catch (error) {
      const message = error.payload ? formatValidationMessage(error.payload) : error.message;
      showMessage(messageBox, message, "error");
      portalCard.innerHTML = `
        <strong>Not logged in</strong>
        <span>Please enter valid credentials.</span>
      `;
    }
  });
})();
