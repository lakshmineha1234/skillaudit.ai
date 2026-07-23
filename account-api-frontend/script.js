const API_BASE = "http://localhost:8080/api/accounts";

const accountRows = document.getElementById("accountRows");
const listStatus = document.getElementById("listStatus");
const createForm = document.getElementById("createForm");
const createStatus = document.getElementById("createStatus");
const refreshBtn = document.getElementById("refreshBtn");
const formHeading = document.getElementById("formHeading");
const submitBtn = document.getElementById("submitBtn");
const cancelEditBtn = document.getElementById("cancelEditBtn");
const accountHolderNameInput = document.getElementById("accountHolderName");
const accountTypeInput = document.getElementById("accountType");
const balanceInput = document.getElementById("balance");

let editingId = null;
let accountsById = new Map();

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
    accountsById = new Map(accounts.map((account) => [String(account.id), account]));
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
      <td>
        <button class="edit" data-id="${account.id}">Edit</button>
        <button class="danger" data-id="${account.id}">Delete</button>
      </td>
    `;
    accountRows.appendChild(tr);
  }
}

function escapeHtml(value) {
  const div = document.createElement("div");
  div.textContent = value;
  return div.innerHTML;
}

function enterEditMode(account) {
  editingId = account.id;
  accountHolderNameInput.value = account.accountHolderName;
  accountTypeInput.value = account.accountType;
  balanceInput.value = account.balance;
  formHeading.textContent = `Edit account #${account.id}`;
  submitBtn.textContent = "Update";
  cancelEditBtn.hidden = false;
}

function exitEditMode() {
  editingId = null;
  createForm.reset();
  formHeading.textContent = "Open a new account";
  submitBtn.textContent = "Create";
  cancelEditBtn.hidden = true;
}

createForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const accountHolderName = accountHolderNameInput.value.trim();
  const accountType = accountTypeInput.value;
  const balance = parseFloat(balanceInput.value);
  const body = JSON.stringify({ accountHolderName, accountType, balance });

  if (editingId === null) {
    setStatus(createStatus, "Creating...", "");
    try {
      const response = await fetch(API_BASE, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body,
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
  } else {
    setStatus(createStatus, "Updating...", "");
    try {
      const response = await fetch(`${API_BASE}/${editingId}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body,
      });
      if (!response.ok) {
        throw new Error(`Server responded with ${response.status}`);
      }
      const updated = await response.json();
      setStatus(createStatus, `Updated account for "${updated.accountHolderName}" (id ${updated.id}).`, "success");
      exitEditMode();
      await loadAccounts();
    } catch (err) {
      setStatus(createStatus, `Failed to update account: ${err.message}`, "error");
    }
  }
});

cancelEditBtn.addEventListener("click", () => {
  exitEditMode();
  setStatus(createStatus, "", "");
});

accountRows.addEventListener("click", async (event) => {
  const editButton = event.target.closest("button.edit");
  if (editButton) {
    const account = accountsById.get(editButton.dataset.id);
    if (account) {
      enterEditMode(account);
    }
    return;
  }

  const deleteButton = event.target.closest("button.danger");
  if (deleteButton) {
    const id = deleteButton.dataset.id;
    setStatus(listStatus, `Deleting account ${id}...`, "");
    try {
      const response = await fetch(`${API_BASE}/${id}`, { method: "DELETE" });
      if (!response.ok && response.status !== 204) {
        throw new Error(`Server responded with ${response.status}`);
      }
      if (editingId === id) {
        exitEditMode();
      }
      await loadAccounts();
    } catch (err) {
      setStatus(listStatus, `Failed to delete account: ${err.message}`, "error");
    }
  }
});

refreshBtn.addEventListener("click", loadAccounts);

loadAccounts();
