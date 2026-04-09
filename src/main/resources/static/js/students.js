(() => {
  const {
    apiRequest,
    showMessage,
    clearMessage,
    escapeHtml,
    formatDate,
    formatValidationMessage
  } = window.FalconApi;

  const form = document.getElementById("studentForm");
  const messageBox = document.getElementById("studentMessage");
  const tableBody = document.getElementById("studentsTableBody");
  const formTitle = document.getElementById("studentFormTitle");
  const resetButton = document.getElementById("resetStudentForm");
  const idField = document.getElementById("studentId");
  const searchField = document.getElementById("studentSearch");
  const pageSizeField = document.getElementById("pageSize");
  const searchButton = document.getElementById("searchStudents");
  const prevPageButton = document.getElementById("prevPage");
  const nextPageButton = document.getElementById("nextPage");
  const pageInfo = document.getElementById("studentPageInfo");

  const formElements = {
    userId: document.getElementById("userId"),
    password: document.getElementById("password"),
    fullName: document.getElementById("fullName"),
    dateOfBirth: document.getElementById("dateOfBirth"),
    gender: document.getElementById("gender"),
    contactNumber: document.getElementById("contactNumber"),
    parentContactNumber: document.getElementById("parentContactNumber"),
    address: document.getElementById("address"),
    enrollmentStatus: document.getElementById("enrollmentStatus")
  };

  const state = {
    page: 0,
    totalPages: 0,
    search: "",
    size: Number(pageSizeField.value || 10)
  };

  function resetForm() {
    form.reset();
    idField.value = "";
    formTitle.textContent = "Add Student";
    resetButton.textContent = "Clear";
    formElements.password.placeholder = "Leave blank on edit";
  }

  function buildPayload() {
    return {
      userId: formElements.userId.value.trim(),
      password: formElements.password.value,
      fullName: formElements.fullName.value.trim(),
      dateOfBirth: formElements.dateOfBirth.value,
      gender: formElements.gender.value.trim(),
      contactNumber: formElements.contactNumber.value.trim(),
      parentContactNumber: formElements.parentContactNumber.value.trim(),
      address: formElements.address.value.trim(),
      enrollmentStatus: formElements.enrollmentStatus.value
    };
  }

  function validateForm(payload) {
    if (!payload.userId || !payload.fullName || !payload.dateOfBirth || !payload.gender || !payload.contactNumber || !payload.address || !payload.enrollmentStatus) {
      return "Please fill in all required fields.";
    }
    if (!idField.value && (!payload.password || payload.password.trim().length < 6)) {
      return "Password must be at least 6 characters.";
    }
    if (payload.password && payload.password.trim().length > 0 && payload.password.trim().length < 6) {
      return "Password must be at least 6 characters.";
    }
    return null;
  }

  function accountBadge(enabled) {
    return enabled ? `<span class="badge green">Enabled</span>` : `<span class="badge red">Disabled</span>`;
  }

  function renderStudents(page) {
    const students = page?.content || [];
    if (!students.length) {
      tableBody.innerHTML = `<tr><td colspan="11">No students found.</td></tr>`;
      return;
    }

    tableBody.innerHTML = students.map((student) => `
      <tr>
        <td>${student.id}</td>
        <td>${escapeHtml(student.userId)}</td>
        <td>${escapeHtml(student.fullName)}</td>
        <td>${formatDate(student.dateOfBirth)}</td>
        <td>${escapeHtml(student.gender)}</td>
        <td>${escapeHtml(student.contactNumber)}</td>
        <td>${escapeHtml(student.parentContactNumber || "-")}</td>
        <td>${escapeHtml(student.address)}</td>
        <td><span class="badge ${student.enrollmentStatus === "ENROLLED" ? "green" : student.enrollmentStatus === "VISITED" ? "orange" : "red"}">${student.enrollmentStatus}</span></td>
        <td>${accountBadge(student.accountEnabled)}</td>
        <td>
          <div class="table-actions">
            <button type="button" class="secondary" data-action="edit" data-id="${student.id}">Edit</button>
            <button type="button" class="secondary" data-action="toggle" data-enabled="${!student.accountEnabled}" data-id="${student.id}">
              ${student.accountEnabled ? "Disable" : "Enable"}
            </button>
            <button type="button" class="danger" data-action="delete" data-id="${student.id}">Delete</button>
          </div>
        </td>
      </tr>
    `).join("");
  }

  function updatePagination(page) {
    state.totalPages = page?.totalPages || 0;
    pageInfo.textContent = `Page ${state.page + 1} of ${state.totalPages || 1}`;
    prevPageButton.disabled = state.page <= 0;
    nextPageButton.disabled = state.page >= (state.totalPages - 1);
  }

  async function loadStudents() {
    try {
      clearMessage(messageBox);
      state.size = Number(pageSizeField.value || 10);
      const response = await apiRequest(`/students?search=${encodeURIComponent(state.search)}&page=${state.page}&size=${state.size}`);
      renderStudents(response.data);
      updatePagination(response.data);
    } catch (error) {
      const message = error.payload ? formatValidationMessage(error.payload) : error.message;
      showMessage(messageBox, message, "error");
    }
  }

  async function submitForm(event) {
    event.preventDefault();
    clearMessage(messageBox);

    try {
      const payload = buildPayload();
      const validationError = validateForm(payload);
      if (validationError) {
        showMessage(messageBox, validationError, "error");
        return;
      }

      const id = idField.value;
      const method = id ? "PUT" : "POST";
      const url = id ? `/students/${id}` : "/students";

      await apiRequest(url, {
        method,
        body: JSON.stringify(payload)
      });

      showMessage(messageBox, id ? "Student updated successfully." : "Student created successfully.", "success");
      resetForm();
      await loadStudents();
    } catch (error) {
      const message = error.payload ? formatValidationMessage(error.payload) : error.message;
      showMessage(messageBox, message, "error");
    }
  }

  async function handleTableAction(event) {
    const button = event.target.closest("button[data-action]");
    if (!button) {
      return;
    }

    const id = button.dataset.id;
    const action = button.dataset.action;

    try {
      if (action === "edit") {
        const response = await apiRequest(`/students/${id}`);
        const student = response.data;
        idField.value = student.id;
        formElements.userId.value = student.userId;
        formElements.password.value = "";
        formElements.fullName.value = student.fullName;
        formElements.dateOfBirth.value = student.dateOfBirth;
        formElements.gender.value = student.gender;
        formElements.contactNumber.value = student.contactNumber;
        formElements.parentContactNumber.value = student.parentContactNumber || "";
        formElements.address.value = student.address;
        formElements.enrollmentStatus.value = student.enrollmentStatus;
        formTitle.textContent = `Edit Student #${student.id}`;
        resetButton.textContent = "Cancel Edit";
        formElements.password.placeholder = "Leave blank to keep existing password";
        showMessage(messageBox, "Loaded student for editing.", "success");
        return;
      }

      if (action === "toggle") {
        const enabled = button.dataset.enabled === "true";
        await apiRequest(`/students/${id}/account-status?enabled=${enabled}`, { method: "PATCH" });
        showMessage(messageBox, `Student account ${enabled ? "enabled" : "disabled"} successfully.`, "success");
        await loadStudents();
        return;
      }

      if (action === "delete") {
        if (!confirm("Delete this student? The record will be soft deleted.")) {
          return;
        }
        await apiRequest(`/students/${id}`, { method: "DELETE" });
        showMessage(messageBox, "Student deleted successfully.", "success");
        await loadStudents();
      }
    } catch (error) {
      const message = error.payload ? formatValidationMessage(error.payload) : error.message;
      showMessage(messageBox, message, "error");
    }
  }

  searchButton.addEventListener("click", () => {
    state.search = searchField.value.trim();
    state.page = 0;
    loadStudents();
  });

  prevPageButton.addEventListener("click", () => {
    if (state.page > 0) {
      state.page -= 1;
      loadStudents();
    }
  });

  nextPageButton.addEventListener("click", () => {
    if (state.page < state.totalPages - 1) {
      state.page += 1;
      loadStudents();
    }
  });

  pageSizeField.addEventListener("change", () => {
    state.page = 0;
    loadStudents();
  });

  form.addEventListener("submit", submitForm);
  resetButton.addEventListener("click", resetForm);
  tableBody.addEventListener("click", handleTableAction);

  loadStudents();
})();
