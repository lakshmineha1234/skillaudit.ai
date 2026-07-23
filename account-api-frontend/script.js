const API_BASE = "http://localhost:8080/api/accounts";
document.getElementById("apiBase").textContent = API_BASE;

const accountRows = document.getElementById("accountRows");
const listStatus = document.getElementById("listStatus");
const createForm = document.getElementById("createForm");
const createStatus = document.getElementById("createStatus");
const refreshBtn = document.getElementById("refreshBtn");

function setStatus(el, message, kind) {
  el.textContent = message;
  el.className = "status" + (kind ? " " + kind : "");
}

async function loadAccounts() {
  setStatus(listStatus, "Loading...", "");
  try {
    const response = await fetch(API_BASE);
    if (!response.ok) {
      throw new Error(`Server responded with ${response.status}`);
    }
    const accounts = await response.json();
    renderAccounts(accounts);
    setStatus(listStatus, `${accounts.length} account(s) loaded.`, "success");
  } catch (err) {
    setStatus(listStatus, `Failed to load accounts: ${err.message}`, "error");
  }
}

function renderAccounts(accounts) {
  accountRows.innerHTML = "";
  for (const account of accounts) {
    const tr = document.createElement("tr");
    tr.innerHTML = `
      <td>${account.id}</td>
      <td>${escapeHtml(account.accountHolderName)}</td>
      <td>${escapeHtml(account.accountType)}</td>
      <td>₹${Number(account.balance).toFixed(2)}</td>
      <td><button class="danger" data-id="${account.id}">Delete</button></td>
    `;
    accountRows.appendChild(tr);
  }
}

function escapeHtml(value) {
  const div = document.createElement("div");
  div.textContent = value;
  return div.innerHTML;
}

createForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const accountHolderName = document.getElementById("accountHolderName").value.trim();
  const accountType = document.getElementById("accountType").value;
  const balance = parseFloat(document.getElementById("balance").value);

  setStatus(createStatus, "Creating...", "");
  try {
    const response = await fetch(API_BASE, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ accountHolderName, accountType, balance }),
    });
    if (!response.ok) {
      throw new Error(`Server responded with ${response.status}`);
    }
    const created = await response.json();
    setStatus(createStatus, `Created account for "${created.accountHolderName}" (id ${created.id}).`, "success");
    createForm.reset();
    await loadAccounts();
  } catch (err) {
    setStatus(createStatus, `Failed to create account: ${err.message}`, "error");
  }
});

accountRows.addEventListener("click", async (event) => {
  const button = event.target.closest("button.danger");
  if (!button) return;
  const id = button.dataset.id;
  setStatus(listStatus, `Deleting account ${id}...`, "");
  try {
    const response = await fetch(`${API_BASE}/${id}`, { method: "DELETE" });
    if (!response.ok && response.status !== 204) {
      throw new Error(`Server responded with ${response.status}`);
    }
    await loadAccounts();
  } catch (err) {
    setStatus(listStatus, `Failed to delete account: ${err.message}`, "error");
  }
});

refreshBtn.addEventListener("click", loadAccounts);

loadAccounts();
