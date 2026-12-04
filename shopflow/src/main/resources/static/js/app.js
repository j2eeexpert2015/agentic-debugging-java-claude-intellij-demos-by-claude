(() => {
    "use strict";

    const MAX_QUANTITY = 5;
    const CHECKOUT_TIMEOUT_MILLIS = 2500;
    const RETRY_TIMEOUT_MILLIS = 15000;
    const TILE_COLOURS = ["#e8ecf8", "#e3f4ef", "#e6edf6", "#f6ece6", "#eceef3", "#eef0f4", "#f8e8ed", "#e9ecf3"];
    const money = new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR" });

    const state = {
        customers: [],
        regions: [],
        products: [],
        cart: new Map(),
        customerId: readSaved("shopflow.customer"),
        region: readSaved("shopflow.region") || "NORTH",
        view: "shop"
    };

    const el = (id) => document.getElementById(id);

    function readSaved(key) {
        try {
            return localStorage.getItem(key);
        } catch (e) {
            return null;
        }
    }

    function save(key, value) {
        try {
            localStorage.setItem(key, value);
        } catch (e) {
            // Storage is optional; the page works without it.
        }
    }

    async function api(method, url, body, options) {
        const settings = options || {};
        const headers = Object.assign(body ? { "Content-Type": "application/json" } : {}, settings.headers || {});
        const response = await fetch(url, {
            method,
            headers,
            body: body ? JSON.stringify(body) : undefined,
            signal: settings.signal
        });
        if (!response.ok) {
            let message = "Request failed (" + response.status + ")";
            try {
                const error = await response.json();
                if (error && error.message) {
                    message = error.message;
                }
            } catch (e) {
                // Keep the generic message.
            }
            throw new Error(message);
        }
        return response.status === 204 ? null : response.json();
    }

    function toast(message, kind) {
        const node = document.createElement("div");
        node.className = "toast toast-" + kind;
        node.dataset.testid = "toast-" + kind;
        node.textContent = (kind === "error" ? "✖ " : kind === "success" ? "✔ " : "") + message;
        el("toasts").appendChild(node);
        setTimeout(() => node.remove(), kind === "error" ? 7000 : 4500);
    }

    function escapeHtml(text) {
        const div = document.createElement("div");
        div.textContent = text;
        return div.innerHTML;
    }

    function imageUrl(image) {
        return "images/products/" + image;
    }

    function newIdempotencyKey() {
        if (window.crypto && typeof window.crypto.randomUUID === "function") {
            return window.crypto.randomUUID();
        }
        return "key-" + Date.now() + "-" + Math.random().toString(16).slice(2);
    }

    /* ---------- Customers and regions ---------- */

    function renderCustomers() {
        const select = el("customer-select");
        select.innerHTML = state.customers
            .map(c => `<option value="${c.id}">${escapeHtml(c.name)}</option>`)
            .join("");
        if (!state.customers.some(c => c.id === state.customerId)) {
            state.customerId = state.customers.length ? state.customers[0].id : null;
        }
        select.value = state.customerId;
    }

    function renderRegions() {
        const select = el("region-select");
        select.innerHTML = state.regions
            .map(r => `<option value="${r.id}">${escapeHtml(r.name)}</option>`)
            .join("");
        if (!state.regions.some(r => r.id === state.region)) {
            state.region = "NORTH";
        }
        select.value = state.region;
    }

    /* ---------- Catalog ---------- */

    function stockBadge(stock) {
        if (stock <= 0) {
            return `<span class="badge badge-out" data-testid="stock-badge">Out of stock</span>`;
        }
        if (stock <= 3) {
            return `<span class="badge badge-low" data-testid="stock-badge">Only ${stock} left</span>`;
        }
        return `<span class="badge badge-ok" data-testid="stock-badge">${stock} in stock</span>`;
    }

    function renderProducts() {
        el("product-grid").innerHTML = state.products.map((p, i) => `
            <article class="product" data-testid="product-${p.id}">
                <div class="product-image" style="background:${TILE_COLOURS[i % TILE_COLOURS.length]}">
                    <img src="${imageUrl(p.image)}" alt="${escapeHtml(p.name)}">
                </div>
                <div class="product-name">${escapeHtml(p.name)}</div>
                <div class="product-desc">${escapeHtml(p.description)}</div>
                <div>${stockBadge(p.stock)}</div>
                <div class="product-row">
                    <span class="price" data-testid="price">${money.format(p.price)}</span>
                </div>
                <div class="product-actions">
                    <button class="btn btn-light" data-add="${p.id}" data-testid="add-to-cart">Add to cart</button>
                    <button class="btn btn-outline" data-buy="${p.id}" data-testid="buy-now" title="Pay now with your saved card">Buy now</button>
                </div>
            </article>`).join("");
    }

    async function refreshProducts() {
        state.products = await api("GET", "/api/products?region=" + encodeURIComponent(state.region));
        renderProducts();
    }

    /* ---------- Cart and checkout ---------- */

    function productById(id) {
        return state.products.find(p => p.id === id);
    }

    function addToCart(productId) {
        const quantity = state.cart.get(productId) || 0;
        if (quantity >= MAX_QUANTITY) {
            toast("You can add at most " + MAX_QUANTITY + " of one product", "info");
            return;
        }
        state.cart.set(productId, quantity + 1);
        renderCart();
    }

    function changeQuantity(productId, delta) {
        const quantity = (state.cart.get(productId) || 0) + delta;
        if (quantity <= 0) {
            state.cart.delete(productId);
        } else if (quantity <= MAX_QUANTITY) {
            state.cart.set(productId, quantity);
        }
        renderCart();
    }

    function renderCart() {
        const lines = [...state.cart.entries()]
            .map(([id, quantity]) => ({ product: productById(id), quantity }))
            .filter(line => line.product);

        el("cart-lines").innerHTML = lines.length === 0
            ? `<div class="cart-empty">Your cart is empty.</div>`
            : lines.map(({ product, quantity }) => `
                <div class="cart-line" data-testid="cart-line-${product.id}">
                    <img src="${imageUrl(product.image)}" alt="">
                    <div>
                        <div class="cart-line-name">${escapeHtml(product.name)}</div>
                        <div class="cart-line-price">${money.format(product.price)}</div>
                    </div>
                    <div class="qty">
                        <button data-qty="${product.id}" data-delta="-1" aria-label="Fewer">−</button>
                        <span data-testid="cart-quantity">${quantity}</span>
                        <button data-qty="${product.id}" data-delta="1" aria-label="More">+</button>
                    </div>
                </div>`).join("");

        const total = lines.reduce((sum, line) => sum + line.product.price * line.quantity, 0);
        el("cart-total").textContent = money.format(total);
        el("cart-count").textContent = lines.reduce((sum, line) => sum + line.quantity, 0);
        el("place-order").disabled = lines.length === 0;
    }

    async function postCheckout(body, idempotencyKey, timeoutMillis) {
        const controller = new AbortController();
        const timer = setTimeout(() => controller.abort(), timeoutMillis);
        try {
            return await api("POST", "/api/orders", body,
                { headers: { "Idempotency-Key": idempotencyKey }, signal: controller.signal });
        } finally {
            clearTimeout(timer);
        }
    }

    async function placeOrder() {
        const body = {
            customerId: state.customerId,
            region: state.region,
            items: [...state.cart.entries()].map(([productId, quantity]) => ({ productId, quantity }))
        };
        const idempotencyKey = newIdempotencyKey();
        el("place-order").disabled = true;
        try {
            let result;
            try {
                result = await postCheckout(body, idempotencyKey, CHECKOUT_TIMEOUT_MILLIS);
            } catch (e) {
                if (e.name !== "AbortError") {
                    throw e;
                }
                toast("This is taking longer than usual, retrying…", "info");
                result = await postCheckout(body, idempotencyKey, RETRY_TIMEOUT_MILLIS);
            }
            toast("Order #" + result.orderId + " placed", "success");
            state.cart.clear();
        } catch (e) {
            toast("Checkout failed: " + e.message, "error");
        }
        await refreshProducts();
        renderCart();
    }

    async function buyNow(productId) {
        try {
            const result = await api("POST", "/api/orders/buy-now",
                { customerId: state.customerId, productId, quantity: 1, region: state.region });
            toast("Order #" + result.orderId + " placed and paid", "success");
        } catch (e) {
            toast("Buy now failed: " + e.message, "error");
        }
        await refreshProducts();
    }

    /* ---------- Orders ---------- */

    async function renderOrders() {
        const list = el("order-list");
        const orders = await api("GET", "/api/customers/" + encodeURIComponent(state.customerId) + "/orders");
        if (orders.length === 0) {
            list.innerHTML = `<p class="orders-empty">No orders yet.</p>`;
            return;
        }
        list.innerHTML = orders.map(o => `
            <div class="order" data-testid="order-${o.id}">
                <div>
                    <div class="order-number">#${o.id}</div>
                    <div class="order-date">${escapeHtml(o.placedAt)}</div>
                </div>
                <div class="order-items">
                    ${o.lines.map(l => `
                        <span class="order-item">
                            <img src="${imageUrl(l.image)}" alt="">
                            ${escapeHtml(l.productName)} × ${l.quantity}
                        </span>`).join("")}
                </div>
                <div>
                    <div class="order-total">${money.format(o.total)}</div>
                    <div class="order-points" data-testid="order-points">+${o.loyaltyPoints} points</div>
                </div>
                <a class="invoice-link" href="/api/orders/${o.id}/invoice" target="_blank" rel="noopener" data-testid="invoice-link">Invoice</a>
                <span class="chip chip-${o.status}" data-testid="order-status">${o.status.charAt(0) + o.status.slice(1).toLowerCase()}</span>
            </div>`).join("");
    }

    /* ---------- Notifications ---------- */

    async function renderNotifications() {
        const list = el("email-list");
        const emails = await api("GET", "/api/customers/" + encodeURIComponent(state.customerId) + "/notifications");
        if (emails.length === 0) {
            list.innerHTML = `<p class="orders-empty">No emails yet.</p>`;
            return;
        }
        list.innerHTML = emails.map(e => `
            <div class="email" data-testid="email">
                <div class="email-subject" data-testid="email-subject">${escapeHtml(e.subject)}</div>
                <div class="email-meta">To ${escapeHtml(e.to)} · ${escapeHtml(e.sentAt)}</div>
                <div class="email-body">${escapeHtml(e.body)}</div>
            </div>`).join("");
    }

    /* ---------- Navigation and actions ---------- */

    async function renderCurrentView() {
        if (state.view === "orders") {
            await renderOrders();
        } else if (state.view === "notifications") {
            await renderNotifications();
        } else {
            await refreshProducts();
        }
    }

    async function showView(view) {
        state.view = view;
        document.querySelectorAll(".nav-link").forEach(b => b.classList.toggle("active", b.dataset.view === view));
        ["shop", "orders", "notifications"].forEach(v => el("view-" + v).classList.toggle("hidden", v !== view));
        await renderCurrentView();
    }

    async function resetDemoData() {
        await api("POST", "/api/demo/reset");
        state.cart.clear();
        await load();
        toast("Demo data reset", "info");
    }

    async function load() {
        const [customers, regions] = await Promise.all([api("GET", "/api/customers"), api("GET", "/api/regions")]);
        state.customers = customers;
        state.regions = regions;
        renderCustomers();
        renderRegions();
        await refreshProducts();
        renderCart();
        if (state.view !== "shop") {
            await renderCurrentView();
        }
    }

    function report(promise) {
        promise.catch(e => toast(e.message, "error"));
    }

    document.addEventListener("click", (event) => {
        const target = event.target.closest("button");
        if (!target) {
            return;
        }
        if (target.dataset.add) {
            addToCart(target.dataset.add);
        } else if (target.dataset.buy) {
            report(buyNow(target.dataset.buy));
        } else if (target.dataset.qty) {
            changeQuantity(target.dataset.qty, Number(target.dataset.delta));
        } else if (target.dataset.view) {
            report(showView(target.dataset.view));
        }
    });

    el("place-order").addEventListener("click", () => report(placeOrder()));
    el("reset-button").addEventListener("click", () => report(resetDemoData()));
    el("cart-pill").addEventListener("click", () => report(showView("shop")));
    el("customer-select").addEventListener("change", (event) => {
        state.customerId = event.target.value;
        save("shopflow.customer", state.customerId);
        state.cart.clear();
        renderCart();
        if (state.view !== "shop") {
            report(renderCurrentView());
        }
    });
    el("region-select").addEventListener("change", (event) => {
        state.region = event.target.value;
        save("shopflow.region", state.region);
        report(refreshProducts().then(renderCart));
    });

    report(load());
})();
