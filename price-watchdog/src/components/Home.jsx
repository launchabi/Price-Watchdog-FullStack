import { Link } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import "../styling/Home.css";

export default function Home() {
    const { isLoggedIn } = useAuth();

    return (
        <div className="home">
            <h2>We watch. You wait. You win</h2>

            <section className="home-heading">
                <p>
                    Price Watchdog tracks the products you are waiting to buy,
                    so you don't have to.
                </p>

                <p>
                    {isLoggedIn ? (
                        <>Head to your <Link to="/dashboard">dashboard</Link></>
                    ) : (
                        <>
                            <Link to="/register">Create an account</Link> or{" "}
                            <Link to="/login">log in</Link>
                        </>
                    )}
                    , add a product with the price you want to pay, and we will
                    do the heavy lifting.
                </p>
            </section>

            <section className="features-list">
                <div>
                    <p className="features-list-item">
                        Prices are checked automatically every 4 hours -- set it once, forget about it.
                    </p>
                </div>

                <div>
                    <p className="features-list-item">
                        Track products from Amazon, Target, Walmart and eBay.
                    </p>
                </div>

                <div>
                    <p className="features-list-item">
                        Your dashboard highlights every product that has dropped to your target price.
                    </p>
                </div>
            </section>

            <section>
                <p className="bottom-footer">
                    Built as a project to find real deals, not the ones big
                    corporations tell you are a good deal.
                </p>
            </section>
        </div>
    );
}
