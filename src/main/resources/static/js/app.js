const API = "/api/toolshare";

const state = {
    members: [],
    tools: [],
    locations: [],
    certifications: [],
    editingMemberId: null,
    editingToolId: null,
    currentUser: null,
    csrf: null
};
const pendingControlStates = new WeakMap();

async function request(path, options = {}) {
    const method = (options.method || "GET").toUpperCase();
    const headers = new Headers(options.headers || {});
    if (!headers.has("Accept")) headers.set("Accept", "application/json");
    if (!["GET", "HEAD", "OPTIONS", "TRACE"].includes(method)) {
        if (!state.csrf) {
            const error = new Error("The security token is not ready. Reload and sign in again.");
            error.status = 403;
            throw error;
        }
        headers.set(state.csrf.headerName, state.csrf.token);
    }

    const url = path.startsWith("/api/") ? path : `${API}${path}`;
    const response = await fetch(url, {
        ...options,
        method,
        headers,
        credentials: "same-origin"
    });
    const contentType = response.headers.get("content-type") || "";
    const body = response.status === 204
        ? null
        : contentType.includes("application/json")
            ? await response.json()
            : await response.text();

    if (!response.ok) {
        const message = typeof body === "object" && body !== null && typeof body.message === "string"
            ? body.message
            : `Request failed (${response.status})`;
        const error = new Error(message);
        error.status = response.status;
        error.details = body;
        if (error.status === 401) showSignInPrompt();
        throw error;
    }

    return body;
}

function jsonOptions(method, payload) {
    return {
        method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
    };
}

function setMessage(elementId, message) {
    document.getElementById(elementId).textContent = message;
}

function failureMessage(error, resource) {
    if (error.status === 401) return "Your session expired or is not authenticated. Sign in to continue.";
    if (error.status === 403) return error.message || "Access denied. Check your role and security token.";
    if (!error.status) return `Unable to reach the server. Your input is still here; check the connection and retry.`;
    if (error.status === 400) return error.message || "Some values need correction.";
    if (error.status === 404) return error.message || `${resource} no longer exists. Reload the list and try again.`;
    if (error.status === 409) return error.message || "This change conflicts with related records.";
    return error.message || `The request failed (${error.status}).`;
}

function showSignInPrompt() {
    const status = document.getElementById("auth-status");
    status.textContent = "Your session is no longer authenticated. Sign in to continue.";
    document.getElementById("sign-in-link").hidden = false;
}

function isManager() {
    return Boolean(state.currentUser
        && state.currentUser.roles
        && state.currentUser.roles.includes("ROLE_MANAGER"));
}

function applyAuthorization() {
    const manager = isManager();
    document.querySelectorAll(".manager-only").forEach(control => {
        control.hidden = !manager;
    });
    const roleNames = state.currentUser.roles
        .map(role => role.replace(/^ROLE_/, ""))
        .join(", ");
    document.getElementById("current-user").textContent =
        `${state.currentUser.username} (${roleNames})`;
    document.getElementById("auth-status").textContent = "";
    document.getElementById("sign-in-link").hidden = true;
}

function clearFieldErrors(form) {
    form.querySelectorAll("[data-error-for]").forEach(error => {
        error.textContent = "";
    });
    form.querySelectorAll("[aria-invalid='true']").forEach(field => {
        field.removeAttribute("aria-invalid");
    });
}

function displayFieldErrors(form, error) {
    const fieldErrors = error.details && Array.isArray(error.details.errors)
        ? error.details.errors
        : [];

    fieldErrors.forEach(item => {
        const message = form.querySelector(`[data-error-for="${CSS.escape(item.field)}"]`);
        const field = form.elements.namedItem(item.field);
        if (message) message.textContent = item.message || "Invalid value.";
        if (field && "setAttribute" in field) field.setAttribute("aria-invalid", "true");
    });
}

function showFormError(form, error, resource) {
    const status = form.querySelector(".form-status");
    status.textContent = failureMessage(error, resource);
    displayFieldErrors(form, error);
}

function makeElement(tag, className, text) {
    const element = document.createElement(tag);
    if (className) element.className = className;
    if (text !== undefined) element.textContent = text;
    return element;
}

function addCardLine(card, text) {
    card.appendChild(makeElement("p", "", text));
}

function makeActionButton(text, className, action) {
    const button = makeElement("button", className, text);
    button.type = "button";
    button.addEventListener("click", action);
    return button;
}

function renderMembers() {
    const list = document.getElementById("member-list");
    list.replaceChildren();
    document.getElementById("member-count").textContent = state.members.length;

    state.members.forEach(member => {
        const card = makeElement("article", "data-card");
        card.appendChild(makeElement("h3", "", member.name));
        addCardLine(card, `Member ID: ${member.memberId}`);
        addCardLine(card, `Phone: ${member.phone}`);
        addCardLine(card, `Joined: ${member.membershipStartDate}`);

        if (isManager()) {
            const actions = makeElement("div", "card-actions");
            actions.append(
                makeActionButton("Edit", "button-secondary", () => beginMemberEdit(member)),
                makeActionButton("Delete", "button-danger", event => deleteMember(member, event.currentTarget))
            );
            card.appendChild(actions);
        }
        list.appendChild(card);
    });

    setMessage("member-status", state.members.length ? "" : "No members found.");
}

function renderTools() {
    const list = document.getElementById("tool-list");
    list.replaceChildren();
    document.getElementById("tool-count").textContent = state.tools.length;

    state.tools.forEach(tool => {
        const card = makeElement("article", "data-card");
        card.appendChild(makeElement("h3", "", tool.name));
        addCardLine(card, `Tool ID: ${tool.toolId}`);
        addCardLine(card, `Category: ${tool.category}`);
        addCardLine(card, `Location: ${tool.locationCode}`);
        addCardLine(card, `Purchased: ${tool.purchaseDate}`);

        if (isManager()) {
            const actions = makeElement("div", "card-actions");
            actions.append(
                makeActionButton("Edit", "button-secondary", () => beginToolEdit(tool)),
                makeActionButton("Delete", "button-danger", event => deleteTool(tool, event.currentTarget))
            );
            card.appendChild(actions);
        }
        list.appendChild(card);
    });

    setMessage("tool-status", state.tools.length ? "" : "No tools found.");
}

function renderBorrowings(borrowings) {
    const list = document.getElementById("borrowing-list");
    list.replaceChildren();
    document.getElementById("borrowing-count").textContent = borrowings.length;

    borrowings.forEach(record => {
        const card = makeElement("article", "data-card");
        card.appendChild(makeElement("h3", "", `Borrowing: Member ${record.id.memberId}`));
        addCardLine(card, `Tool ID: ${record.id.toolId}`);
        addCardLine(card, `Borrow date: ${record.id.borrowDate}`);
        addCardLine(card, `Return date: ${record.returnDate || "Not yet returned"}`);
        list.appendChild(card);
    });

    setMessage("borrowing-status", borrowings.length ? "" : "No borrowing records found.");
}

async function loadMembers() {
    setMessage("member-status", "Loading members...");
    try {
        state.members = await request("/members");
        renderMembers();
        return true;
    } catch (error) {
        setMessage("member-status", failureMessage(error, "Members"));
        return false;
    }
}

async function loadTools() {
    setMessage("tool-status", "Loading tools...");
    try {
        state.tools = await request("/tools");
        renderTools();
        return true;
    } catch (error) {
        setMessage("tool-status", failureMessage(error, "Tools"));
        return false;
    }
}

async function loadBorrowings() {
    setMessage("borrowing-status", "Loading borrowing records...");
    try {
        const borrowings = await request("/borrowings");
        renderBorrowings(borrowings);
    } catch (error) {
        setMessage("borrowing-status", failureMessage(error, "Borrowing records"));
    }
}

function setSelectOptions(select, items, valueFor, labelFor, placeholder) {
    select.replaceChildren(new Option(placeholder, ""));
    items.forEach(item => {
        select.add(new Option(labelFor(item), valueFor(item)));
    });
}

async function loadLocations() {
    const select = document.getElementById("tool-location-code");
    try {
        state.locations = await request("/locations");
        select.disabled = false;
        setSelectOptions(
            select,
            state.locations,
            location => location.locationCode,
            location => `${location.locationCode} - ${location.description}`,
            "Choose a storage location"
        );
    } catch (error) {
        select.replaceChildren(new Option("Unable to load locations; reload to retry", ""));
        select.disabled = true;
        setMessage("tool-form-status", failureMessage(error, "Storage locations"));
    }
}

async function loadCertifications() {
    const select = document.getElementById("certification-id");
    try {
        state.certifications = await request("/certifications");
        select.disabled = false;
        setSelectOptions(
            select,
            state.certifications,
            certification => certification.certificationId,
            certification => `${certification.certificationId} - ${certification.name}`,
            "Choose a certification"
        );
    } catch (error) {
        select.replaceChildren(new Option("Unable to load certifications; reload to retry", ""));
        select.disabled = true;
        setMessage("member-form-status", failureMessage(error, "Certifications"));
    }
}

function clearFormStatus(form) {
    clearFieldErrors(form);
    form.querySelector(".form-status").textContent = "";
}

function resetMemberForm() {
    const form = document.getElementById("member-form");
    state.editingMemberId = null;
    form.reset();
    clearFormStatus(form);
    document.getElementById("member-id").disabled = false;
    document.getElementById("certification-id").required = true;
    document.getElementById("completion-date").required = true;
    document.getElementById("member-workflow-fields").hidden = false;
    document.getElementById("completion-date-field").hidden = false;
    document.getElementById("certification-id").disabled = state.certifications.length === 0;
    document.getElementById("completion-date").disabled = false;
    document.getElementById("member-form-heading").textContent = "Register a member";
    form.querySelector("[type='submit']").textContent = "Register member with certification";
    document.getElementById("cancel-member-edit").hidden = true;
}

function beginMemberEdit(member) {
    const form = document.getElementById("member-form");
    state.editingMemberId = member.memberId;
    form.elements.namedItem("memberId").value = member.memberId;
    form.elements.namedItem("memberId").disabled = true;
    form.elements.namedItem("name").value = member.name;
    form.elements.namedItem("phone").value = member.phone;
    form.elements.namedItem("membershipStartDate").value = member.membershipStartDate;
    document.getElementById("member-workflow-fields").hidden = true;
    document.getElementById("completion-date-field").hidden = true;
    document.getElementById("certification-id").required = false;
    document.getElementById("completion-date").required = false;
    document.getElementById("member-form-heading").textContent = `Edit member ${member.memberId}`;
    form.querySelector("[type='submit']").textContent = "Update member";
    document.getElementById("cancel-member-edit").hidden = false;
    clearFormStatus(form);
    form.scrollIntoView({ behavior: "smooth", block: "start" });
}

function beginToolEdit(tool) {
    const form = document.getElementById("tool-form");
    state.editingToolId = tool.toolId;
    form.elements.namedItem("toolId").value = tool.toolId;
    form.elements.namedItem("toolId").disabled = true;
    form.elements.namedItem("name").value = tool.name;
    form.elements.namedItem("category").value = tool.category;
    form.elements.namedItem("purchaseDate").value = tool.purchaseDate;
    form.elements.namedItem("locationCode").value = tool.locationCode;
    document.getElementById("tool-form-heading").textContent = `Edit tool ${tool.toolId}`;
    form.querySelector("[type='submit']").textContent = "Update tool";
    document.getElementById("cancel-tool-edit").hidden = false;
    clearFormStatus(form);
    form.scrollIntoView({ behavior: "smooth", block: "start" });
}

function resetToolForm() {
    const form = document.getElementById("tool-form");
    state.editingToolId = null;
    form.reset();
    clearFormStatus(form);
    document.getElementById("tool-id").disabled = false;
    document.getElementById("tool-location-code").disabled = state.locations.length === 0;
    document.getElementById("tool-form-heading").textContent = "Add a tool";
    form.querySelector("[type='submit']").textContent = "Create tool";
    document.getElementById("cancel-tool-edit").hidden = true;
}

async function logout() {
    const button = document.getElementById("logout");
    button.disabled = true;
    try {
        await request("/api/auth/logout", { method: "POST" });
        window.location.assign("/login.html");
    } catch (error) {
        document.getElementById("auth-status").textContent =
            failureMessage(error, "Session");
    } finally {
        button.disabled = false;
    }
}

async function initializeApplication() {
    setMessage("auth-status", "Checking session...");
    try {
        state.csrf = await request("/api/auth/csrf");
        state.currentUser = await request("/api/auth/me");
        applyAuthorization();
        await Promise.all([
            loadMembers(),
            loadTools(),
            loadBorrowings(),
            loadLocations(),
            loadCertifications()
        ]);
    } catch (error) {
        if (error.status !== 401) {
            setMessage("auth-status", failureMessage(error, "Session"));
        }
    }
}

function formText(form, name) {
    return form.elements.namedItem(name).value.trim();
}

function dateValue(form, name) {
    return form.elements.namedItem(name).value;
}

function validateForm(form, fields) {
    clearFormStatus(form);
    const invalid = fields.find(field => !field.value.trim()
        || (field.type === "number" && Number(field.value) <= 0));
    if (invalid) {
        form.querySelector(".form-status").textContent = "Complete all required fields with valid values.";
        invalid.focus();
        return false;
    }
    return true;
}

function setPending(form, pending) {
    form.dataset.pending = pending ? "true" : "false";
    const submit = form.querySelector("[type='submit']");
    if (pending) {
        const controls = Array.from(form.querySelectorAll("input, select, button"));
        pendingControlStates.set(form, controls.map(control => [control, control.disabled]));
        controls.forEach(control => {
            if (!control.hidden) control.disabled = true;
        });
    } else {
        (pendingControlStates.get(form) || []).forEach(([control, wasDisabled]) => {
            control.disabled = wasDisabled;
        });
        pendingControlStates.delete(form);
    }
    submit.disabled = pending;
}

async function submitMemberForm(event) {
    event.preventDefault();
    const form = event.currentTarget;
    if (form.dataset.pending === "true") return;

    const idField = form.elements.namedItem("memberId");
    const nameField = form.elements.namedItem("name");
    const phoneField = form.elements.namedItem("phone");
    const dateField = form.elements.namedItem("membershipStartDate");
    const fields = [idField, nameField, phoneField, dateField];
    if (state.editingMemberId === null) {
        fields.push(form.elements.namedItem("certificationId"), form.elements.namedItem("completionDate"));
    }
    if (!validateForm(form, fields)) return;

    const payload = {
        name: formText(form, "name"),
        phone: formText(form, "phone"),
        membershipStartDate: dateValue(form, "membershipStartDate")
    };

    let path;
    let method;
    if (state.editingMemberId === null) {
        payload.memberId = Number(formText(form, "memberId"));
        payload.certificationId = Number(formText(form, "certificationId"));
        payload.completionDate = dateValue(form, "completionDate");
        path = "/register-member-certification";
        method = "POST";
    } else {
        path = `/members/${encodeURIComponent(state.editingMemberId)}`;
        method = "PUT";
    }

    let successMessage;
    setPending(form, true);
    try {
        await request(path, jsonOptions(method, payload));
        successMessage = state.editingMemberId === null
            ? "Member and certification registered successfully."
            : "Member updated successfully.";
        await Promise.all([loadMembers(), loadBorrowings()]);
    } catch (error) {
        showFormError(form, error, "Member");
    } finally {
        setPending(form, false);
    }
    if (successMessage) {
        resetMemberForm();
        form.querySelector(".form-status").textContent = successMessage;
    }
}

async function submitToolForm(event) {
    event.preventDefault();
    const form = event.currentTarget;
    if (form.dataset.pending === "true") return;

    const idField = form.elements.namedItem("toolId");
    const nameField = form.elements.namedItem("name");
    const categoryField = form.elements.namedItem("category");
    const dateField = form.elements.namedItem("purchaseDate");
    const locationField = form.elements.namedItem("locationCode");
    if (!validateForm(form, [idField, nameField, categoryField, dateField, locationField])) return;

    const payload = {
        name: formText(form, "name"),
        category: formText(form, "category"),
        purchaseDate: dateValue(form, "purchaseDate"),
        locationCode: formText(form, "locationCode")
    };
    const creating = state.editingToolId === null;
    let path = "/tools";
    let method = "POST";
    if (creating) {
        payload.toolId = Number(formText(form, "toolId"));
    } else {
        path = `/tools/${encodeURIComponent(state.editingToolId)}`;
        method = "PUT";
    }

    let successMessage;
    setPending(form, true);
    try {
        await request(path, jsonOptions(method, payload));
        successMessage = creating
            ? "Tool created successfully."
            : "Tool updated successfully.";
        await loadTools();
    } catch (error) {
        showFormError(form, error, "Tool");
    } finally {
        setPending(form, false);
    }
    if (successMessage) {
        resetToolForm();
        form.querySelector(".form-status").textContent = successMessage;
    }
}

async function deleteMember(member, button) {
    if (!window.confirm(`Delete member "${member.name}" (ID ${member.memberId})? Borrowing history will not be deleted.`)) {
        return;
    }

    button.disabled = true;
    try {
        await request(`/members/${encodeURIComponent(member.memberId)}`, { method: "DELETE" });
        const [membersLoaded] = await Promise.all([loadMembers(), loadBorrowings()]);
        if (membersLoaded) setMessage("member-status", `Member ${member.memberId} deleted.`);
    } catch (error) {
        setMessage("member-status", failureMessage(error, "Member"));
    } finally {
        button.disabled = false;
    }
}

async function deleteTool(tool, button) {
    if (!window.confirm(`Delete tool "${tool.name}" (ID ${tool.toolId})? Borrowing history will not be deleted.`)) {
        return;
    }

    button.disabled = true;
    try {
        await request(`/tools/${encodeURIComponent(tool.toolId)}`, { method: "DELETE" });
        const toolsLoaded = await loadTools();
        if (toolsLoaded) setMessage("tool-status", `Tool ${tool.toolId} deleted.`);
    } catch (error) {
        setMessage("tool-status", failureMessage(error, "Tool"));
    } finally {
        button.disabled = false;
    }
}

document.getElementById("member-form").addEventListener("submit", submitMemberForm);
document.getElementById("tool-form").addEventListener("submit", submitToolForm);
document.getElementById("cancel-member-edit").addEventListener("click", resetMemberForm);
document.getElementById("cancel-tool-edit").addEventListener("click", resetToolForm);
document.getElementById("refresh-all").addEventListener("click", initializeApplication);
document.getElementById("logout").addEventListener("click", logout);

document.querySelectorAll(".resource-form").forEach(form => {
    form.addEventListener("input", event => {
        const error = form.querySelector(`[data-error-for="${CSS.escape(event.target.name)}"]`);
        if (error) error.textContent = "";
        event.target.removeAttribute("aria-invalid");
    });
});

initializeApplication();
