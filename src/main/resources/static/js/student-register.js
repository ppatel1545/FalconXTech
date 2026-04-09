(() => {
  const { apiRequest, showMessage, clearMessage, formatValidationMessage } = window.FalconApi;

  const form = document.getElementById("studentRegisterForm");
  const messageBox = document.getElementById("studentRegisterMessage");

  function payload() {
    return {
      userId: document.getElementById("srUserId").value.trim(),
      password: document.getElementById("srPassword").value,
      fullName: document.getElementById("srFullName").value.trim(),
      dateOfBirth: document.getElementById("srDateOfBirth").value,
      gender: document.getElementById("srGender").value.trim(),
      contactNumber: document.getElementById("srContactNumber").value.trim(),
      parentContactNumber: document.getElementById("srParentContactNumber").value.trim(),
      address: document.getElementById("srAddress").value.trim(),
      enrollmentStatus: document.getElementById("srEnrollmentStatus").value
    };
  }

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    clearMessage(messageBox);

    try {
      const data = payload();
      if (!data.userId || !data.password || data.password.length < 6) {
        showMessage(messageBox, "User ID and a 6+ character password are required.", "error");
        return;
      }
      await apiRequest("/students", {
        method: "POST",
        body: JSON.stringify(data)
      });
      showMessage(messageBox, "Student registered successfully.", "success");
      form.reset();
      setTimeout(() => {
        window.location.href = "/student-login.html";
      }, 800);
    } catch (error) {
      showMessage(messageBox, error.payload ? formatValidationMessage(error.payload) : error.message, "error");
    }
  });
})();
