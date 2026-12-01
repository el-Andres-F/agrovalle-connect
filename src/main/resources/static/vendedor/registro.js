const form = document.getElementById("register-form");
const message = document.getElementById("register-message");
let pending = false;

function showMessage(text, error = false) {
  message.textContent = text;
  message.className = `access-message show${error ? " error" : ""}`;
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  if (pending || !form.reportValidity()) return;

  pending = true;
  const button = form.querySelector("button[type='submit']");
  button.disabled = true;
  try {
    const data = Object.fromEntries(new FormData(form));
    const response = await fetch("/api/v1/auth/register", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ ...data, tipo: "VENDEDOR" })
    });
    const result = await response.json().catch(() => ({}));
    if (!response.ok) {
      throw new Error(result.error || result.message || "No fue posible enviar la solicitud.");
    }

    form.reset();
    showMessage("Solicitud enviada. Podrás iniciar sesión cuando el administrador apruebe tu cuenta.");
  } catch (error) {
    showMessage(error.message, true);
  } finally {
    pending = false;
    button.disabled = false;
  }
});
