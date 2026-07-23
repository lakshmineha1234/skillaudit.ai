const API_BASE = "http://localhost:8080/api/products";
document.getElementById("apiBase").textContent = API_BASE;

const productRows = document.getElementById("productRows");
const listStatus = document.getElementById("listStatus");
const createForm = document.getElementById("createForm");
const createStatus = document.getElementById("createStatus");
const refreshBtn = document.getElementById("refreshBtn");

function setStatus(el, message, kind) {
  el.textContent = message;
  el.className = "status" + (kind ? " " + kind : "");
}

async function loadProducts() {
  setStatus(listStatus, "Loading...", "");
  try {
    const response = await fetch(API_BASE);
    if (!response.ok) {
      throw new Error(`Server responded with ${response.status}`);
    }
    const products = await response.json();
    renderProducts(products);
    setStatus(listStatus, `${products.length} product(s) loaded.`, "success");
  } catch (err) {
    setStatus(listStatus, `Failed to load products: ${err.message}`, "error");
  }
}

function renderProducts(products) {
  productRows.innerHTML = "";
  for (const product of products) {
    const tr = document.createElement("tr");
    tr.innerHTML = `
      <td>${product.id}</td>
      <td>${escapeHtml(product.name)}</td>
      <td>$${Number(product.price).toFixed(2)}</td>
      <td>${product.quantity}</td>
      <td><button class="danger" data-id="${product.id}">Delete</button></td>
    `;
    productRows.appendChild(tr);
  }
}

function escapeHtml(value) {
  const div = document.createElement("div");
  div.textContent = value;
  return div.innerHTML;
}

createForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const name = document.getElementById("name").value.trim();
  const price = parseFloat(document.getElementById("price").value);
  const quantity = parseInt(document.getElementById("quantity").value, 10);

  setStatus(createStatus, "Creating...", "");
  try {
    const response = await fetch(API_BASE, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ name, price, quantity }),
    });
    if (!response.ok) {
      throw new Error(`Server responded with ${response.status}`);
    }
    const created = await response.json();
    setStatus(createStatus, `Created "${created.name}" (id ${created.id}).`, "success");
    createForm.reset();
    await loadProducts();
  } catch (err) {
    setStatus(createStatus, `Failed to create product: ${err.message}`, "error");
  }
});

productRows.addEventListener("click", async (event) => {
  const button = event.target.closest("button.danger");
  if (!button) return;
  const id = button.dataset.id;
  setStatus(listStatus, `Deleting product ${id}...`, "");
  try {
    const response = await fetch(`${API_BASE}/${id}`, { method: "DELETE" });
    if (!response.ok && response.status !== 204) {
      throw new Error(`Server responded with ${response.status}`);
    }
    await loadProducts();
  } catch (err) {
    setStatus(listStatus, `Failed to delete product: ${err.message}`, "error");
  }
});

refreshBtn.addEventListener("click", loadProducts);

loadProducts();
