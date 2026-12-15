import "../styling/ProductCard.css";

function formatPrice(value) {
    return typeof value === "number" ? `$${value.toFixed(2)}` : "-";
}

export default function ProductCard({ product, onDelete, onEdit }) {
    const { id, name, currentPrice, targetPrice, lastCheckedAt } = product;

    const isTargetReached =
        typeof currentPrice === "number" &&
        typeof targetPrice === "number" &&
        currentPrice <= targetPrice;

    const lastChecked = lastCheckedAt
        ? new Date(lastCheckedAt).toLocaleString()
        : "Not checked yet";

    return (
        <div className={`product-card${isTargetReached ? " target-reached" : ""}`}>
            <div className="product-card-header">
                <p>{name}</p>
                {isTargetReached && <span className="target-badge">Target price reached!</span>}
                <p>Target Price: {formatPrice(targetPrice)}</p>
                <p>Current Price: {formatPrice(currentPrice)}</p>
                <p className="last-checked">Last checked: {lastChecked}</p>
            </div>

            <div className="product-card-footer">
                <LinkButton productURL={product.url} />

                <button
                    className="click-button"
                    type="button"
                    onClick={() => onEdit(product)}
                    aria-label={`Edit ${name}`}
                >
                    Edit
                </button>

                <button
                    className="click-button icon-button"
                    type="button"
                    onClick={() => onDelete(id)}
                    aria-label={`Remove ${name} from Product List`}
                >
                    Delete
                </button>
            </div>
        </div>
    );
}

function LinkButton({ productURL }) {
    return (
        <a href={productURL} target="_blank" rel="noopener noreferrer" className="click-button">
            Product URL
        </a>
    );
}
