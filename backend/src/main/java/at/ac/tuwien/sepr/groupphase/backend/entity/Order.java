package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.List;

/**
 * Represents an order placed by a user, with details such as price, user ID, and order type.
 */
@Entity
@Table(name = "user_order")
public class Order {

    /**
     * A unique ID to identify a specific order.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The total price of the order.
     */
    @Column(nullable = false)
    private float price;

    /**
     * The user who placed the order.
     */
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id", nullable = false)
    private ApplicationUser user;

    /**
     * The type of the order.
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private OrderType orderType;

    @ManyToMany(cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinTable(
        name = "merchProducts_of_order",
        joinColumns = @JoinColumn(name = "order_id"),
        inverseJoinColumns = @JoinColumn(name = "merchProduct_id")
    )
    private List<MerchProduct> merchProducts;

    /**
     * The default constructor for an order.
     */
    public Order() {}

    /**
     * A getter for the order's ID.
     *
     * @return the ID of this order
     */
    public Long getId() {
        return id;
    }

    /**
     * A getter for the order's price.
     *
     * @return the price of this order
     */
    public float getPrice() {
        return price;
    }

    /**
     * A setter for the order's price.
     *
     * @param price the new price of this order
     */
    public void setPrice(float price) {
        this.price = price;
    }

    /**
     * A getter for the user who placed the order.
     *
     * @return the user who placed the order
     */
    public ApplicationUser getUser() {
        return user;
    }

    /**
     * A getter for the order's type.
     *
     * @return the type of the order
     */
    public OrderType getOrderType() {
        return orderType;
    }

    /**
     * A setter for the orders id.
     *
     * @param id the new id of the order
     */
    public void setId(long id) {
        this.id = id;
    }

    /**
     * A setter for this orders user.
     *
     * @param user the new user that is linked to this order
     */
    public void setUser(ApplicationUser user) {
        this.user = user;
    }

    /**
     * A setter for this orders orderType.
     *
     * @param orderType the new orderType of this order
     */
    public void setOrderType(OrderType orderType) {
        this.orderType = orderType;
    }

    /**
     * A setter for this orders merchProducts.
     *
     * @param merchProducts the new list of merch products that are in this order
     */
    public void setMerchProducts(List<MerchProduct> merchProducts) {
        this.merchProducts = merchProducts;
    }

    /**
     * A getter for this Orders included merch products.
     *
     * @return the merch products that were bought in this order
     */
    public List<MerchProduct> getMerchProducts() {
        return merchProducts;
    }

    @Override
    public String toString() {
        return "Order{"
            + "id=" + id
            + ", price=" + price
            + ", user=" + user
            + ", orderType=" + orderType
            + ", merchProducts=" + merchProducts
            + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Order order = (Order) o;

        if (Float.compare(order.price, price) != 0) {
            return false;
        }
        if (!id.equals(order.id)) {
            return false;
        }
        if (!user.equals(order.user)) {
            return false;
        }
        if (orderType != order.orderType) {
            return false;
        }

        return merchProducts.equals(order.merchProducts);
    }

    @Override
    public int hashCode() {
        int result = id.hashCode();
        result = 31 * result + Float.hashCode(price);
        result = 31 * result + user.hashCode();
        result = 31 * result + orderType.hashCode();
        result = 31 * result + merchProducts.hashCode();
        return result;
    }

    public static final class OrderBuilder {
        private Long id;
        private float price;
        private ApplicationUser user;
        private OrderType orderType;
        private List<MerchProduct> merchProduct;

        private OrderBuilder() {
        }

        public static OrderBuilder anOrder() {
            return new OrderBuilder();
        }

        public OrderBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public OrderBuilder withPrice(float price) {
            this.price = price;
            return this;
        }

        public OrderBuilder withUser(ApplicationUser user) {
            this.user = user;
            return this;
        }

        public OrderBuilder withOrderType(OrderType orderType) {
            this.orderType = orderType;
            return this;
        }

        public OrderBuilder withMerchProduct(List<MerchProduct> merchProduct) {
            this.merchProduct = merchProduct;
            return this;
        }

        public Order build() {
            Order order = new Order();
            order.setId(id);
            order.setPrice(price);
            order.setUser(user);
            order.setOrderType(orderType);
            order.setMerchProducts(merchProduct);
            return order;
        }
    }
}
