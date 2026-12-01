const API = "/api/v1/auth";
const query = new URLSearchParams(window.location.search);
let pending = false;
const form = document.getElementById("login-form");
const message = document.getElementById("access-message");

function showMessage(text, error = false) {
    message.textContent = text;
    message.className = "access-message show" + (error ? " error" : "");
}

form.addEventListener("submit", async event => {
    event.preventDefault();
    if (pending || !form.reportValidity()) return;
    pending = true;

    const button = form.querySelector("button[type='submit']");
    button.disabled = true;

    try {
        const data = Object.fromEntries(new FormData(form));
        const response = await fetch(`${API}/login`, {
            method: "POST",
            credentials: "same-origin",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ ...data, tipo: "VENDEDOR" })
        });

        const result = await response.json().catch(() => ({}));
        if (!response.ok) throw new Error(result.message || "Usuario o contraseña incorrectos.");

        if (result.tipo !== "VENDEDOR") {
            throw new Error("Esta área es exclusiva para vendedores. Usa el acceso correspondiente.");
        }

        const next = query.get("next");
        window.location.assign(next || "/vendedor/panel.html");
    } catch (error) {
        showMessage(error.message, true);
    } finally {
        pending = false;
        button.disabled = false;
    }
});