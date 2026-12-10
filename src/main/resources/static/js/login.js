let csrfToken = null;

async function loadCsrfToken() {
    const response = await fetch("/api/auth/csrf", {
        credentials: "same-origin",
        headers: { Accept: "application/json" }
    });
    const contentType = response.headers.get("content-type") || "";
    const body = contentType.includes("application/json") ? await response.json() : null;
    if (!response.ok || !body) {
        throw new Error("Unable to initialize sign-in security. Reload and try again.");
    }
    csrfToken = body;
}

async function parseResponse(response) {
    const contentType = response.headers.get("content-type") || "";
    const body = contentType.includes("application/json")
        ? await response.json()
        : await response.text();
    if (!response.ok) {
        const message = typeof body === "object" && body !== null && typeof body.message === "string"
            ? body.message
            : `Sign in failed (${response.status}).`;
        throw new Error(message);
    }
    return body;
}

async function submitLogin(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const submit = form.querySelector("[type='submit']");
    const status = document.getElementById("login-status");
    submit.disabled = true;
    status.textContent = "";

    try {
        if (!csrfToken) await loadCsrfToken();
        const formData = new FormData(form);
        const response = await fetch("/api/auth/login", {
            method: "POST",
            credentials: "same-origin",
            headers: {
                Accept: "application/json",
                "Content-Type": "application/x-www-form-urlencoded",
                [csrfToken.headerName]: csrfToken.token
            },
            body: new URLSearchParams(formData).toString()
        });
        await parseResponse(response);
        await loadCsrfToken();
        window.location.assign("/");
    } catch (error) {
        status.textContent = error.message || "Unable to sign in. Check the connection and retry.";
    } finally {
        submit.disabled = false;
    }
}

async function initializeLogin() {
    try {
        const response = await fetch("/api/auth/me", {
            credentials: "same-origin",
            headers: { Accept: "application/json" }
        });
        if (response.ok) {
            window.location.replace("/");
            return;
        }
        await loadCsrfToken();
    } catch (error) {
        document.getElementById("login-status").textContent =
            error.message || "Unable to reach the sign-in service.";
    }
}

document.getElementById("login-form").addEventListener("submit", submitLogin);
initializeLogin();
