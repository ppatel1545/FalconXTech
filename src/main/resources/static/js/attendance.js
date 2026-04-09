(() => {
  const {
    apiRequest,
    showMessage,
    clearMessage,
    escapeHtml,
    formatDate,
    todayValue
  } = window.FalconApi;

  const markForm = document.getElementById("attendanceForm");
  const markMessage = document.getElementById("attendanceMessage");
  const dateMessage = document.getElementById("attendanceByDateMessage");
  const studentMessage = document.getElementById("attendanceByStudentMessage");
  const markStudentSelect = document.getElementById("attendanceStudentId");
  const filterStudentSelect = document.getElementById("attendanceFilterStudentId");
  const byDateInput = document.getElementById("attendanceDate");
  const dateTableBody = document.getElementById("attendanceByDateBody");
  const studentTableBody = document.getElementById("attendanceByStudentBody");
  const dateSearchButton = document.getElementById("loadAttendanceByDate");
  const studentSearchButton = document.getElementById("loadAttendanceByStudent");

  function attendanceBadge(status) {
    return `<span class="badge ${status === "PRESENT" ? "green" : "red"}">${status}</span>`;
  }

  function renderRows(targetBody, attendanceList) {
    if (!attendanceList.length) {
      targetBody.innerHTML = `<tr><td colspan="6">No attendance records found.</td></tr>`;
      return;
    }

    targetBody.innerHTML = attendanceList.map((attendance) => `
      <tr>
        <td>${attendance.id}</td>
        <td>${escapeHtml(attendance.studentName)}</td>
        <td>${attendance.studentId}</td>
        <td>${formatDate(attendance.date)}</td>
        <td>${attendanceBadge(attendance.status)}</td>
        <td>${formatDate(attendance.updatedAt)}</td>
      </tr>
    `).join("");
  }

  async function loadStudents() {
    const response = await apiRequest("/students");
    const students = response.data || [];
    const options = students.map((student) => `<option value="${student.id}">${escapeHtml(student.fullName)} (#${student.id})</option>`).join("");
    markStudentSelect.innerHTML = options;
    filterStudentSelect.innerHTML = `<option value="">Choose student</option>${options}`;
  }

  async function loadAttendanceByDate() {
    clearMessage(dateMessage);
    if (!byDateInput.value) {
      showMessage(dateMessage, "Please choose a date.", "error");
      return;
    }
    const response = await apiRequest(`/attendance?date=${encodeURIComponent(byDateInput.value)}`);
    renderRows(dateTableBody, response.data || []);
  }

  async function loadAttendanceByStudent() {
    clearMessage(studentMessage);
    if (!filterStudentSelect.value) {
      showMessage(studentMessage, "Please choose a student.", "error");
      return;
    }
    const response = await apiRequest(`/attendance/student/${filterStudentSelect.value}`);
    renderRows(studentTableBody, response.data || []);
  }

  async function submitAttendance(event) {
    event.preventDefault();
    clearMessage(markMessage);

    const payload = {
      studentId: Number(markStudentSelect.value),
      date: document.getElementById("attendanceMarkDate").value,
      status: document.getElementById("attendanceStatus").value
    };

    if (!payload.studentId || !payload.date || !payload.status) {
      showMessage(markMessage, "Please choose a student, date, and status.", "error");
      return;
    }

    await apiRequest("/attendance", {
      method: "POST",
      body: JSON.stringify(payload)
    });

    showMessage(markMessage, "Attendance saved successfully.", "success");
    await loadAttendanceByDate();
    if (filterStudentSelect.value) {
      await loadAttendanceByStudent();
    }
  }

  markForm.addEventListener("submit", submitAttendance);
  dateSearchButton.addEventListener("click", loadAttendanceByDate);
  studentSearchButton.addEventListener("click", loadAttendanceByStudent);

  document.getElementById("attendanceMarkDate").value = todayValue();
  byDateInput.value = todayValue();

  Promise.resolve()
    .then(loadStudents)
    .then(loadAttendanceByDate)
    .catch((error) => {
      showMessage(markMessage, error.message, "error");
    });
})();
