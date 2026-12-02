import "../styling/ProductCard.css";

export default function ProductCard({ product, onDelete }) {
    const { id, name, currentPrice, targetPrice } = product;
    const isTargetReached =
        typeof targetPrice === "number" && currentPrice <= targetPrice;

    return (
        <div
            className={`product-card${isTargetReached ? " target-reached" : ""}`}
        >
            <div className="product-card-header">
                <p>{name}</p>
                {isTargetReached && (
                    <span className="target-badge">Target price reached!</span>
                )}
                <p>
                    Target Price:{" "}
                    {typeof targetPrice === "number"
                        ? `$${targetPrice.toFixed(2)}`
                        : "-"}
                </p>

                <p>
                    Current Price:{" "}
                    {typeof currentPrice === "number"
                        ? `$${currentPrice.toFixed(2)}`
                        : "-"}
                </p>
            </div>

            <div className="product-card-footer">
                <LinkButton productURL={product.url}/>

                <button
                    className="click-button icon-button"
                    type="button"
                    onClick={() => {
                        onDelete(id);
                    }}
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
        <a 
            href={productURL} 
            target="_blank"
            rel="noopener noreferrer"
            className="click-button"
        >
            Product URL
        </a>
    );
}
