# Bank Accounts — Frontend

A plain HTML + vanilla JavaScript frontend for the [Spring Boot Bank Account
API](../java-spring-account-api). No framework, no build step — just
`fetch()` calls to a REST API.

## What it does

- Loads and displays every account from `GET /api/accounts` on page load
- Lets you open a new account via a form (`POST /api/accounts`)
- Lets you edit any listed account — clicking "Edit" populates the form and
  switches it to update mode (`PUT /api/accounts/{id}`); "Cancel" backs out
  without saving
- Lets you delete any listed account (`DELETE /api/accounts/{id}`)
- Shows loading/success/error status messages for every request

## Files

```
index.html   - page structure (form + table)
style.css    - styling
script.js    - all fetch() calls and DOM updates
```

## Running it

This needs the [Spring Boot API](../java-spring-account-api) running first
(which in turn needs MySQL running — see that project's README).

1. Start MySQL and the Spring Boot API (port 8080) as described in
   `../java-spring-account-api/README.md`.

2. Serve this folder over HTTP — you can't just double-click `index.html`,
   because the browser needs a real origin (not `file://`) for `fetch()` to
   work reliably. The JDK itself ships a built-in static file server
   (`jwebserver`, since JDK 18) — no extra install needed. From this folder:

   ```
   jwebserver -p 5500 -d .
   ```

   (If `jwebserver` isn't on your PATH, use the full path to it inside your
   JDK's `bin` folder instead.)

3. Open `http://localhost:5500` in your browser.

The API's base URL is hardcoded in `script.js` as
`http://localhost:8080/api/accounts` — change `API_BASE` there if your API
runs somewhere else.

## CORS

The Spring Boot API has a CORS configuration
(`WebConfig.java`) that allows requests from any origin to `/api/**`, so
this frontend (served from a different port) can call it directly.
