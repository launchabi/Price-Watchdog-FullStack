import { apiFetch } from "./client";

export function listProducts() {
    return apiFetch("/api/products");
}

// product = { name, url, targetPrice }
export function createProduct(product) {
    return apiFetch("/api/products", { method: "POST", body: product });
}

export function updateProduct(id, product) {
    return apiFetch(`/api/products/${id}`, { method: "PUT", body: product });
}

export function deleteProduct(id) {
    return apiFetch(`/api/products/${id}`, { method: "DELETE" });
}
