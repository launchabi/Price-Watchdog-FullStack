import { useEffect, useState } from "react";
import ProductList from "./ProductList";
import { createProduct, deleteProduct, listProducts, updateProduct } from "../api/products";
import "../styling/Dashboard.css";

const EMPTY_FORM = { name: "", targetPrice: "", currentPrice: "", url: "" };

export default function Dashboard() {
    const [products, setProducts] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const [isFormOpen, setIsFormOpen] = useState(false);
    const [editingId, setEditingId] = useState(null); // null = adding, a number = editing that product
    const [form, setForm] = useState(EMPTY_FORM);
    const [formError, setFormError] = useState("");
    const [fieldErrors, setFieldErrors] = useState({});
    const [saving, setSaving] = useState(false);

    // load user products once, when the page opens
    useEffect(() => {
        let ignore = false;

        listProducts()
            .then((data) => {
                if (!ignore) setProducts(data);
            })
            .catch((err) => {
                if (!ignore) setError(err.message);
            })
            .finally(() => {
                if (!ignore) setLoading(false);
            });

        return () => {
            ignore = true;
        };
    }, []);

    const updateField = (field) => (e) => setForm({ ...form, [field]: e.target.value });

    const openAddForm = () => {
        setEditingId(null);
        setForm(EMPTY_FORM);
        setIsFormOpen(true);
    };

    const openEditForm = (product) => {
        setEditingId(product.id);
        setForm({
            name: product.name,
            targetPrice: String(product.targetPrice),
            currentPrice: "", // not editable: only the scheduler updates it after creation
            url: product.url,
        });
        setIsFormOpen(true);
    };

    const closeForm = () => {
        setForm(EMPTY_FORM);
        setEditingId(null);
        setFormError("");
        setFieldErrors({});
        setIsFormOpen(false);
    };

    // this is one submit handler for both POST and GET request
    const handleSubmit = async (e) => {
        e.preventDefault();
        setFormError("");
        setFieldErrors({});
        setSaving(true);

        const body = {
            name: form.name.trim(),
            url: form.url.trim(),
            targetPrice: Number(form.targetPrice),
            // Optional: blank -> null, so the card shows "-" until the first check
            currentPrice: form.currentPrice === "" ? null : Number(form.currentPrice),
        };

        try {
            if (editingId === null) {
                const created = await createProduct(body);
                setProducts((list) => [...list, created]);
            } else {
                const updated = await updateProduct(editingId, body);
                setProducts((list) => list.map((p) => (p.id === updated.id ? updated : p)));
            }
            closeForm();
        } catch (err) {
            setFormError(err.message);
            setFieldErrors(err.fieldErrors ?? {});
        } finally {
            setSaving(false);
        }
    };

    const handleDelete = async (id) => {
        setError("");
        try {
            await deleteProduct(id);
            setProducts((list) => list.filter((p) => p.id !== id));
        } catch (err) {
            if (err.status === 404) {
                // Already gone on the server, so drop it from the screen too
                setProducts((list) => list.filter((p) => p.id !== id));
            } else {
                setError(err.message);
            }
        }
    };

    return (
        <>
            <div className="dashboard">
                {error && <p className="form-error">{error}</p>}

                {loading ? (
                    <p>Loading products...</p>
                ) : (
                    <ProductList products={products} onDelete={handleDelete} onEdit={openEditForm} />
                )}
            </div>

            {isFormOpen && (
                <div className="modal-overlay">
                    <form className="modal-content" onSubmit={handleSubmit}>
                        <h2>{editingId === null ? "Add a Product" : "Edit Product"}</h2>

                        {formError && <p className="form-error">{formError}</p>}

                        <input
                            type="text"
                            placeholder="Product Name"
                            value={form.name}
                            onChange={updateField("name")}
                            required
                        />
                        {fieldErrors.name && <p className="field-error">{fieldErrors.name}</p>}

                        <input
                            type="number"
                            placeholder="Target Price"
                            value={form.targetPrice}
                            onChange={updateField("targetPrice")}
                            step="0.01"
                            min="0.01"
                            required
                        />
                        {fieldErrors.targetPrice && (
                            <p className="field-error">{fieldErrors.targetPrice}</p>
                        )}

                        {/* Only when adding: after that, the scheduler keeps the price up to date */}
                        {editingId === null && (
                            <>
                                <input
                                    type="number"
                                    placeholder="Current Price (optional)"
                                    value={form.currentPrice}
                                    onChange={updateField("currentPrice")}
                                    step="0.01"
                                    min="0.01"
                                />
                                {fieldErrors.currentPrice && (
                                    <p className="field-error">{fieldErrors.currentPrice}</p>
                                )}
                            </>
                        )}

                        <input
                            type="url"
                            placeholder="Product URL | include https://"
                            value={form.url}
                            onChange={updateField("url")}
                            required
                        />
                        {fieldErrors.url && <p className="field-error">{fieldErrors.url}</p>}

                        <button type="submit" disabled={saving}>
                            {saving ? "Saving..." : "Done"}
                        </button>

                        <button type="button" className="cancel-button" onClick={closeForm}>
                            Cancel
                        </button>
                    </form>
                </div>
            )}

            <button className="add-items-button" onClick={openAddForm}>
                + Add Items
            </button>
        </>
    );
}
