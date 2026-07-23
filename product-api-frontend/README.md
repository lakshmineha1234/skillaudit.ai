# Product Catalog — Frontend

A plain HTML + vanilla JavaScript frontend for the [Spring Boot Product
API](../java-spring-product-api). No framework, no build step — just
`fetch()` calls to a REST API.

## What it does

- Loads and displays every product from `GET /api/products` on page load
- Lets you create a new product via a form (`POST /api/products`)
- Lets you delete any listed product (`DELETE /api/products/{id}`)
- Shows loading/success/error status messages for every request

## Files

```
index.html   - page structure (form + table)
style.css    - styling
script.js    - all fetch() calls and DOM updates
```

## Running it

This needs the [Spring Boot API](../java-spring-product-api) running first
(which in turn needs MySQL running — see that project's README).

1. Start MySQL and the Spring Boot API (port 8080) as described in
   `../java-spring-product-api/README.md`.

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
`http://localhost:8080/api/products` — change `API_BASE` there if your API
runs somewhere else.

## CORS

The Spring Boot API has a CORS configuration
(`WebConfig.java`) that allows requests from any origin to `/api/**`, so
this frontend (served from a different port) can call it directly.
