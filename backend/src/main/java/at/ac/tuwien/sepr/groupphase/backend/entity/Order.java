package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.Objects;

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
     * The date of the order.
     */
    @Column(nullable = false)
    private LocalDateTime orderDate;

    /**
     * The user who placed the order.
     */
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = true)
    private ApplicationUser user;

    /**
     * The type of the order.
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private OrderType orderType;


    /**
     * The first name of the user who made the order.
     */
    @Column(nullable = false, length = 100)
    private String firstName;

    /**
     * The last name of of the user who made the order represented as a string.
     */
    @Column(nullable = false, length = 100)
    private String lastName;

    /**
     * The cityof the user who made the order lives in represented as a string.
     */
    @Column(nullable = true, length = 100)
    private String city;

    /**
     * The street of the user who made the order lives in represented as a string.
     */
    @Column(nullable = true, length = 100)
    private String street;

    /**
     * The house number of the user who made the order place of residence.
     */
    @Column(nullable = true)
    private String houseNr;

    /**
     * The zip code of  the user who made the order place of residence.
     */
    @Column(nullable = true)
    private Integer zipCode;


    /**
     * The country of the user who made the order place of residence.
     */
    @Column(nullable = true, length = 100)
    private String country;


    /**
     * The default constructor for an order.
     */
    public Order() {
    }

    /**
     * A getter for the order's ID.
     *
     * @return the ID of this order
     */
    public Long getId() {
        return id;
    }

    /**
     * A getter for this orders date.
     *
     * @return the date of this oder
     */
    public LocalDateTime getOrderDate() {
        return this.orderDate;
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
    public void setId(Long id) {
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
     * Returns the first name of the user who made the order.
     *
     * @return the first name of the user
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Sets the first name of the user who made the order.
     *
     * @param firstName the first name to set
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Returns the last name of the user who made the order.
     *
     * @return the last name of the user
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Sets the last name of the user who made the order.
     *
     * @param lastName the last name to set
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Returns the city of the user's residence.
     *
     * @return the city of residence
     */
    public String getCity() {
        return city;
    }

    /**
     * Sets the city of the user's residence.
     *
     * @param city the city to set
     */
    public void setCity(String city) {
        this.city = city;
    }

    /**
     * Returns the street of the user's residence.
     *
     * @return the street name
     */
    public String getStreet() {
        return street;
    }

    /**
     * Sets the street of the user's residence.
     *
     * @param street the street to set
     */
    public void setStreet(String street) {
        this.street = street;
    }

    /**
     * Returns the house number of the user's residence.
     *
     * @return the house number
     */
    public String getHouseNr() {
        return houseNr;
    }

    /**
     * Sets the house number of the user's residence.
     *
     * @param houseNr the house number to set
     */
    public void setHouseNr(String houseNr) {
        this.houseNr = houseNr;
    }

    /**
     * Returns the zip code of the user's residence.
     *
     * @return the zip code
     */
    public Integer getZipCode() {
        return zipCode;
    }

    /**
     * Sets the zip code of the user's residence.
     *
     * @param zipCode the zip code to set
     */
    public void setZipCode(Integer zipCode) {
        this.zipCode = zipCode;
    }

    /**
     * Returns the country of the user's residence.
     *
     * @return the country
     */
    public String getCountry() {
        return country;
    }

    /**
     * Sets the country of the user's residence.
     *
     * @param country the country to set
     */
    public void setCountry(String country) {
        this.country = country;
    }

    /**
     * Sets the order date.
     *
     * @param orderDate the order date to set
     * @return the updated order date
     */
    public LocalDateTime setOrderDate(LocalDateTime orderDate) {
        return this.orderDate = orderDate;
    }


    @Override
    public String toString() {
        return "Order{"
            + "id=" + id
            + ", price=" + price
            + ", user=" + user
            + ", orderType=" + orderType
            + ", Firstname=" + firstName
            + ", Lastname=" + lastName
            + ", City=" + city
            + ", Street=" + street
            + ", HouseNr=" + houseNr
            + ", ZipCode=" + zipCode
            + ", Country=" + country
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
        if (id != null && order.id != null) {
            return Objects.equals(id, order.id);
        }

        if (!user.equals(order.user)) {
            return false;
        }
        if (orderType != order.orderType) {
            return false;
        }

        if (!firstName.equals(order.firstName)) {
            return false;
        }
        if (!lastName.equals(order.lastName)) {
            return false;
        }
        if (!city.equals(order.city)) {
            return false;
        }
        if (!street.equals(order.street)) {
            return false;
        }
        if (!houseNr.equals(order.houseNr)) {
            return false;
        }
        if (!zipCode.equals(order.zipCode)) {
            return false;
        }
        if (!country.equals(order.country)) {
            return false;
        }

        return true;
    }

    @Override
    public int hashCode() {
        int result = id.hashCode();
        result = 31 * result + Float.hashCode(price);
        result = 31 * result + user.hashCode();
        result = 31 * result + orderType.hashCode();
        return result;
    }

    public static final class OrderBuilder {
        private Long id;
        private float price;
        private ApplicationUser user;
        private OrderType orderType;
        private LocalDateTime orderDate;
        private String firstName;
        private String lastName;
        private String city;
        private String street;
        private String houseNr;
        private Integer zipCode;
        private String country;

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

        public OrderBuilder withOrderDate(LocalDateTime orderDate) {
            this.orderDate = orderDate;
            return this;
        }

        public OrderBuilder withFirstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public OrderBuilder withLastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public OrderBuilder withCity(String city) {
            this.city = city;
            return this;
        }

        public OrderBuilder withStreet(String street) {
            this.street = street;
            return this;
        }

        public OrderBuilder withHouseNr(String houseNr) {
            this.houseNr = houseNr;
            return this;
        }

        public OrderBuilder withZipCode(Integer zipCode) {
            this.zipCode = zipCode;
            return this;
        }

        public OrderBuilder withCountry(String country) {
            this.country = country;
            return this;
        }



        public Order build() {
            Order order = new Order();
            order.setId(id);
            order.setPrice(price);
            order.setUser(user);
            order.setOrderType(orderType);
            order.setOrderDate(orderDate);
            order.setFirstName(firstName);
            order.setLastName(lastName);
            order.setCity(city);
            order.setStreet(street);
            order.setHouseNr(houseNr);
            order.setZipCode(zipCode);
            order.setCountry(country);
            return order;
        }
    }
}
