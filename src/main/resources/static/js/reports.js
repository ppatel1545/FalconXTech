(() => {
  const {
    apiRequest,
    showMessage,
    clearMessage,
    escapeHtml,
    formatDate,
    formatDateTime,
    todayValue
  } = window.FalconApi;

  const form = document.getElementById("reportForm");
  const messageBox = document.getElementById("reportMessage");
  const tableBody = document.getElementById("reportsTableBody");
  const studentFilter = document.getElementById("reportStudentFilter");
  const filterMessage = document.getElementById("reportFilterMessage");

  const fields = {
    studentId: document.getElementById("reportStudentId"),
    subject: document.getElementById("reportSubject"),
    marks: document.getElementById("reportMarks"),
    remarks: document.getElementById("reportRemarks"),
    examDate: document.getElementById("reportExamDate")
  };

  function renderReports(reports) {
    if (!reports.length) {
      tableBody.innerHTML = `<tr><td colspan="8">No reports found.</td></tr>`;
      return;
    }

    tableBody.innerHTML = reports.map((report) => `
      <tr>
        <td>${report.id}</td>
        <td>${escapeHtml(report.studentName)}</td>
        <td>${report.studentId}</td>
        <td>${escapeHtml(report.subject)}</td>
        <td>${report.marks}</td>
        <td>${escapeHtml(report.remarks || "-")}</td>
        <td>${formatDate(report.examDate)}</td>
        <td>${formatDateTime(report.updatedAt)}</td>
      </tr>
    `).join("");
  }

  async function loadStudents() {
    const response = await apiRequest("/students");
    const students = response.data || [];
    const options = students.map((student) => `<option value="${student.id}">${escapeHtml(student.fullName)} (#${student.id})</option>`).join("");
    fields.studentId.innerHTML = options;
    studentFilter.innerHTML = `<option value="">All Students</option>${options}`;
  }

  async function loadReports(studentId = "") {
    clearMessage(filterMessage);
    const endpoint = studentId ? `/reports/student/${studentId}` : "/reports";
    const response = await apiRequest(endpoint);
    renderReports(response.data || []);
  }

  async function submitReport(event) {
    event.preventDefault();
    clearMessage(messageBox);

    const payload = {
      studentId: Number(fields.studentId.value),
      subject: fields.subject.value.trim(),
      marks: Number(fields.marks.value),
      remarks: fields.remarks.value.trim(),
      examDate: fields.examDate.value
    };

    if (!payload.studentId || !payload.subject || Number.isNaN(payload.marks) || !payload.examDate) {
      showMessage(messageBox, "Please fill in the report form completely.", "error");
      return;
    }

    await apiRequest("/reports", {
      method: "POST",
      body: JSON.stringify(payload)
    });

    showMessage(messageBox, "Progress report saved successfully.", "success");
    form.reset();
    fields.examDate.value = todayValue();
    await loadReports(studentFilter.value);
  }

  form.addEventListener("submit", submitReport);
  studentFilter.addEventListener("change", () => loadReports(studentFilter.value));

  fields.examDate.value = todayValue();

  Promise.resolve()
    .then(loadStudents)
    .then(() => loadReports())
    .catch((error) => showMessage(messageBox, error.message, "error"));
})();
