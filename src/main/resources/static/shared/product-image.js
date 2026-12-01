const IMAGE_PATH = /^\/api\/v1\/productos\/imagenes\/[0-9a-f-]{36}\.(jpg|png|webp)$/;

function fallbackEmoji(container, art) {
  container.querySelector(".product-photo")?.remove();
  container.classList.remove("has-image");
  if (!container.querySelector(".product-emoji")) {
    const emoji = document.createElement("span");
    emoji.className = "product-emoji";
    emoji.textContent = art.emoji;
    container.append(emoji);
  }
}

export function renderProductImage(container, product, art) {
  container.style.background = art.bg;
  container.querySelector(".product-photo")?.remove();
  container.querySelector(".product-emoji")?.remove();
  const imageUrl = product.imagenUrl;
  if (typeof imageUrl !== "string" || !IMAGE_PATH.test(imageUrl)) {
    fallbackEmoji(container, art);
    return;
  }
  container.classList.add("has-image");
  const image = document.createElement("img");
  image.className = "product-photo";
  image.src = imageUrl;
  image.alt = `Foto de ${product.nombre || "producto"}`;
  image.addEventListener("error", () => fallbackEmoji(container, art), { once: true });
  container.append(image);
}

export function bindProductImagePreview(form) {
  const input = form.elements.imagen;
  const preview = form.querySelector("[data-image-preview]");
  const image = form.querySelector("[data-image-preview-image]");
  const clearButton = form.querySelector("[data-clear-image]");
  let previewUrl = null;

  const clear = () => {
    if (previewUrl) URL.revokeObjectURL(previewUrl);
    previewUrl = null;
    input.value = "";
    image.removeAttribute("src");
    preview.hidden = true;
  };

  input.addEventListener("change", () => {
    if (previewUrl) URL.revokeObjectURL(previewUrl);
    previewUrl = null;
    const file = input.files[0];
    if (!file) {
      preview.hidden = true;
      return;
    }
    previewUrl = URL.createObjectURL(file);
    image.src = previewUrl;
    preview.hidden = false;
  });
  clearButton.addEventListener("click", clear);

  return { clear };
}
