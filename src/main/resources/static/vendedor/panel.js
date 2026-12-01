import { CATEGORIAS, arteDe, claveCategoria, etiquetaCategoria, iniciales, municipioDe, ubicacionDe } from "/shared/producto-art.js";
import { bindProductImagePreview, renderProductImage } from "/shared/product-image.js";

const API = "/api/v1";
const state = { productos: [], resumen: null, categoria: "TODAS", toastTimer: null, orders: [] };
let adminSoloInterfaz = false;

const byId = (id) => document.getElementById(id);
const money = new Intl.NumberFormat("es-CO", { style: "currency", currency: "COP", maximumFractionDigits: 0 });
const percent = new Intl.NumberFormat("es-CO", { minimumFractionDigits: 1, maximumFractionDigits: 1 });
const monthName = (offset = 0) => {
  const date = new Date(); date.setDate(1); date.setMonth(date.getMonth() + offset);
  return new Intl.DateTimeFormat("es-CO", { month: "long" }).format(date);
};
const compactMoney = (value) => (Number(value) >= 1_000_000 ? `$ ${new Intl.NumberFormat("es-CO", { minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(Number(value) / 1_000_000)} M` : money.format(Number(value) || 0));
const ORDER_STATES = {
  PAGO_PENDIENTE: ["Pendiente", ""], PAGO_INICIADO: ["Pago iniciado", "status-way"], CONFIRMADO: ["Confirmado", "status-way"],
  PAGADO: ["Pagado", "status-way"], PREPARANDO: ["Preparando", "status-way"], EN_CAMINO: ["En camino", "status-way"], ENTREGADO: ["Entregado", "status-ok"],
};

function showToast(message, type = "success") {
  const toast = byId("toast");
  toast.textContent = message;
  toast.className = `toast show ${type}`;
  window.clearTimeout(state.toastTimer);
  state.toastTimer = window.setTimeout(() => { toast.className = "toast"; }, 4200);
}

async function request(url, options = {}) {
  const headers = { ...options.headers };
  if (!(options.body instanceof FormData)) headers["Content-Type"] = "application/json";
  const response = await fetch(url, { ...options, headers });
  const text = await response.text();
  let result = null;
  if (text) {
    try { result = JSON.parse(text); } catch { result = text; }
  }
  if (!response.ok) {
    const message = typeof result === "string" ? result : result?.message || result?.detail;
    throw new Error(message || `La solicitud falló (${response.status}).`);
  }
  return result;
}

function makeElement(tag, className, text) {
  const element = document.createElement(tag);
  if (className) element.className = className;
  if (text !== undefined) element.textContent = text;
  return element;
}

function navigate(viewName) {
  document.querySelectorAll(".view").forEach((view) => view.classList.toggle("active", view.id === `view-${viewName}`));
  document.querySelectorAll(".nav-item").forEach((button) => button.classList.toggle("active", button.dataset.view === viewName));
  const activeButton = document.querySelector(`.nav-item[data-view="${viewName}"]`);
  byId("breadcrumb-current").textContent = activeButton?.textContent.trim() || "Resumen";
  window.scrollTo({ top: 0, behavior: "smooth" });
}

const productTown = (product) => municipioDe(ubicacionDe(product));

/* ---------- Resumen ---------- */
function renderSummary() {
  const summary = state.resumen;
  byId("product-count").textContent = summary?.totalProductos || 0;
  byId("kpi-products-foot").textContent = summary?.totalProductos ? `${summary.totalProductos} productos` : "Sin publicaciones";
  byId("sales-eyebrow").textContent = `VENTAS DEL MES · ${monthName().toUpperCase()}`;
  if (!summary) return;

  byId("sales-total").textContent = money.format(summary.ventasMes || 0);
  byId("kpi-sales").textContent = compactMoney(summary.ventasMes);
  const delta = byId("sales-delta");
  delta.replaceChildren();
  const orders = `${summary.pedidosMes} ${summary.pedidosMes === 1 ? "pedido" : "pedidos"}`;
  const kpiFoot = byId("kpi-sales-foot");
  if (summary.variacionMes === null || summary.variacionMes === undefined) {
    delta.append(`Sin ventas en ${monthName(-1)} para comparar · ${orders}`);
    kpiFoot.textContent = "Sin mes anterior"; kpiFoot.className = "stat-foot";
  } else {
    const down = summary.variacionMes < 0;
    const badge = makeElement("b", down ? "down" : "", `${down ? "▼" : "▲"} ${percent.format(Math.abs(summary.variacionMes))}%`);
    delta.append(badge, ` frente a ${monthName(-1)} · ${orders}`);
    kpiFoot.textContent = `${down ? "▼" : "▲"} ${percent.format(Math.abs(summary.variacionMes))}% vs. mes anterior`;
    kpiFoot.className = `stat-foot ${down ? "down" : "up"}`;
  }
  byId("kpi-orders").textContent = summary.pedidosActivos;
  byId("kpi-orders-foot").textContent = summary.pedidosSinPago ? `${summary.pedidosSinPago} pendientes de pago` : "Todo al día";

  const week = (summary.ventasSemana || []).map(Number);
  const max = Math.max(...week, 0);
  byId("week-bars").replaceChildren(...["L", "M", "M", "J", "V", "S", "D"].map((letter, index) => {
    const bar = makeElement("div", `week-bar${max > 0 && week[index] === max ? " top" : ""}`);
    const fill = makeElement("i"); fill.style.height = `${max ? Math.max(4, (week[index] / max) * 100) : 4}%`;
    bar.title = `${money.format(week[index] || 0)}`;
    bar.append(fill, makeElement("span", "", letter));
    return bar;
  }));

  byId("top-list").replaceChildren(...(summary.topProductos || []).map((item) => {
    const art = arteDe({ nombre: item.nombre });
    const row = makeElement("article", "top-item");
    const tile = makeElement("span", "art-tile", art.emoji); tile.style.background = art.bg;
    const unidades = Number(item.unidades) || 0;
    const info = makeElement("div"); info.append(makeElement("strong", "", item.nombre), makeElement("span", "", `${unidades} u vendidas`));
    row.append(tile, info, makeElement("span", "qty", `${unidades} u`));
    return row;
  }));
  byId("top-empty").hidden = (summary.topProductos || []).length > 0;

  byId("tienda-name").textContent = summary.nombreTienda || "Mi tienda";
  byId("kpi-tienda-foot").textContent = summary.ubicacionTienda || "Sin ubicación";
}

/* ---------- Productos ---------- */
function renderCategoryOptions() {
  const select = byId("product-category");
  if (select.options.length > 1) return;
  Object.entries(CATEGORIAS).forEach(([key, label]) => { const option = makeElement("option", "", label); option.value = key; select.append(option); });
}

function renderProducts() {
  const list = byId("product-list");
  const present = [...new Set(state.productos.map((product) => claveCategoria(product.categoria)))];
  const keys = [...Object.keys(CATEGORIAS).filter((key) => present.includes(key)), ...present.filter((key) => !CATEGORIAS[key])];
  if (state.categoria !== "TODAS" && !keys.includes(state.categoria)) state.categoria = "TODAS";
  byId("product-filters").replaceChildren(...[["TODAS", "Todos"], ...keys.map((key) => [key, etiquetaCategoria(key)])].map(([key, label]) => {
    const chip = makeElement("button", state.categoria === key ? "active" : "", label);
    chip.type = "button"; chip.dataset.category = key;
    return chip;
  }));

  const products = [...state.productos].reverse().filter((product) => state.categoria === "TODAS" || claveCategoria(product.categoria) === state.categoria);
  list.replaceChildren(...products.map((product) => {
    const art = arteDe(product);
    const card = makeElement("article", "product-card");
    const tile = makeElement("div", "art");
    renderProductImage(tile, product, art);
    const body = makeElement("div", "body");
    const place = productTown(product);
    body.append(makeElement("span", "cat", etiquetaCategoria(product.categoria)), makeElement("h3", "", product.nombre),
      makeElement("p", "meta", `${product.vendedor?.nombreTienda || "Mi tienda"}${place ? ` · ${place}` : ""} · ${product.cantidad} u`));
    const row = makeElement("div", "price-row");
    const price = makeElement("strong", "", money.format(product.precio || 0)); price.append(makeElement("small", "", " / unidad"));
    const repeat = makeElement("button", "repeat", "+");
    repeat.type = "button"; repeat.title = "Publicar otra cosecha de este producto"; repeat.setAttribute("aria-label", `Publicar otra cosecha de ${product.nombre}`);
    repeat.addEventListener("click", () => prefillProduct(product));
    row.append(price, repeat); body.append(row); card.append(tile, body);
    return card;
  }));

  byId("product-list-count").textContent = state.productos.length;
  byId("product-empty").hidden = state.productos.length > 0;
}

function prefillProduct(product) {
  const form = byId("product-form");
  form.elements.nombre.value = product.nombre || "";
  form.elements.categoria.value = claveCategoria(product.categoria);
  form.elements.precio.value = product.precio ?? "";
  form.elements.cantidad.value = "";
  form.elements.fechaCosecha.value = new Date().toISOString().slice(0, 10);
  form.scrollIntoView({ behavior: "smooth", block: "start" });
  form.elements.cantidad.focus({ preventScroll: true });
  showToast("Cargamos los datos del producto. Indica la cantidad y la fecha de cosecha.");
}

/* ---------- Pedidos ---------- */
function renderOrders() {
  const body = byId("orders-body");
  body.replaceChildren();
  if (!state.orders || state.orders.length === 0) {
    byId("orders-empty").hidden = false;
    return;
  }
  byId("orders-empty").hidden = true;
  state.orders.forEach((order) => {
    const row = document.createElement("tr");
    const [label, style] = ORDER_STATES[order.estado] || [String(order.estado || "").replaceAll("_", " "), ""];
    const status = document.createElement("td"); status.append(makeElement("span", `status-badge ${style}`.trim(), label));
    const productoNombres = order.detalles?.map(d => `${d.nombreProducto || "Producto"} ×${d.cantidad || 0}`).join(", ") || "Productos";
    row.append(makeElement("td", "", `#${order.referencia || order.id}`), makeElement("td", "", order.comprador || "Cliente"), makeElement("td", "", productoNombres), makeElement("td", "", money.format(Number(order.total) || 0)), status);
    body.append(row);
  });
}

async function refreshData(showMessage = false) {
  if (adminSoloInterfaz) return;
  try {
    const [resumen, productos, pedidos] = await Promise.all([
      request(`${API}/vendedor/resumen`),
      request(`${API}/vendedor/productos`),
      request(`${API}/vendedor/pedidos`)
    ]);
    state.resumen = resumen;
    state.productos = Array.isArray(productos) ? productos : [];
    state.orders = Array.isArray(pedidos) ? pedidos : [];
    renderSummary();
    renderProducts();
    renderOrders();
    if (showMessage) showToast("Datos actualizados correctamente.");
  } catch (error) {
    showToast(`No fue posible cargar los datos: ${error.message}`, "error");
  }
}

document.querySelectorAll("[data-view]").forEach((button) => button.addEventListener("click", () => navigate(button.dataset.view)));
document.querySelectorAll("[data-go]").forEach((button) => button.addEventListener("click", () => navigate(button.dataset.go)));
byId("refresh-button").addEventListener("click", () => refreshData(true));
byId("product-filters").addEventListener("click", (event) => {
  const chip = event.target.closest("[data-category]");
  if (!chip) return;
  state.categoria = chip.dataset.category;
  renderProducts();
});

async function loadVendedorIdentity() {
  try {
    const session = await request(`${API}/auth/session`);
    if (!session.autenticado || !["VENDEDOR", "ADMIN"].includes(session.tipo)) {
      window.location.replace("/vendedor/index.html?next=%2Fvendedor%2Fpanel.html");
      return;
    }
    adminSoloInterfaz = session.tipo === "ADMIN";
    const name = String(session.nombre || "Cuenta").trim();
    const parts = name.split(/\s+/);
    byId("vendedor-initials").textContent = parts.length > 1 ? iniciales(name) : name.slice(0, 2).toUpperCase();
    byId("vendedor-account").setAttribute("aria-label", `Mi cuenta, ${parts[0]}`);
    byId("vendedor-account").title = `Mi cuenta, ${parts[0]}`;
    if (adminSoloInterfaz) {
      byId("admin-readonly-notice").hidden = false;
      byId("sales-delta").textContent = "Vista previa: los datos y acciones de vendedor están desactivados.";
      byId("refresh-button").disabled = true;
      byId("product-form").querySelectorAll("input, select, button").forEach((control) => { control.disabled = true; });
      document.querySelectorAll("[data-go='productos']").forEach((button) => { button.disabled = true; });
      return;
    }
    refreshData();
  } catch {
    window.location.replace("/vendedor/index.html?next=%2Fvendedor%2Fpanel.html");
  }
}
loadVendedorIdentity();

byId("vendedor-logout").addEventListener("click", async () => {
  try {
    await fetch(`${API}/auth/logout`, { method: "POST", credentials: "same-origin" });
  } finally {
    window.location.replace("/clientes/index.html");
  }
});

byId("product-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  if (adminSoloInterfaz) return;
  const form = event.currentTarget;
  if (!form.reportValidity()) return;
  const button = form.querySelector("button[type='submit']");
  button.disabled = true;
  try {
    const imageFile = form.elements.imagen.files[0] || null;
    const values = Object.fromEntries(new FormData(form));
    delete values.imagen;
    const data = { ...values, cantidad: Number(values.cantidad), precio: Number(values.precio) };
    const product = await request(`${API}/vendedor/productos`, { method: "POST", body: JSON.stringify(data) });
    form.reset();
    form.elements.fechaCosecha.value = new Date().toISOString().slice(0, 10);
    productImagePreview.clear();
    let imageError = null;
    if (imageFile) {
      const imageData = new FormData();
      imageData.append("imagen", imageFile);
      try {
        await request(`${API}/vendedor/productos/${product.id}/imagen`, { method: "POST", body: imageData });
      } catch (error) {
        imageError = error;
      }
    }
    await refreshData();
    if (imageError) {
      showToast(`Producto publicado; no se pudo cargar la foto (${imageError.message}). Se mostrará el emoji.`, "error");
    } else {
      showToast(`Producto ${product.nombre} publicado correctamente.`);
    }
  } catch (error) {
    showToast(`No se pudo publicar el producto: ${error.message}`, "error");
  } finally {
    button.disabled = false;
  }
});

byId("today-label").textContent = new Intl.DateTimeFormat("es-CO", { dateStyle: "full" }).format(new Date());
byId("product-form").elements.fechaCosecha.value = new Date().toISOString().slice(0, 10);
const productImagePreview = bindProductImagePreview(byId("product-form"));
renderCategoryOptions();