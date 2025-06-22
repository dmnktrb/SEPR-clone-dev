package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a merchandise product that can be purchased or redeemed.
 */
@Entity
@Table(name = "merch_product")
public class MerchProduct {

    /**
     * The unique identifier of the merchandise product.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The price of the merchandise product in cents.
     */
    @Column(nullable = false)
    private Long price;

    /**
     * Indicates whether the product can be obtained via a reward.
     */
    @Column(nullable = false)
    private boolean reward;

    /**
     * The name of the merchandise product.
     */
    @Column(nullable = false)
    private String name;

    /**
     * The description of the merchandise product.
     */
    @Column(nullable = false)
    private String description;

    /**
     * The number of items of the merch article that are still left.
     */
    @Column(nullable = false)
    private int itemsLeft;

    /**
     * Wheather a merch product is signed or not.
     */
    @Column(nullable = false)
    private boolean signed;

    @OneToMany(mappedBy = "merchProduct", cascade = {CascadeType.ALL}, orphanRemoval = true)
    @JsonManagedReference("merch-images")
    private List<Image> images = new ArrayList<>();

    /**
     * The order to which this ticket belongs.
     */
    @ManyToMany(cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinTable(
        name = "merch_product_orders",
        joinColumns = @JoinColumn(name = "merch_product_id"),
        inverseJoinColumns = @JoinColumn(name = "order_id")
    )
    private List<Order> orders = new ArrayList<>();

    /**
     * The category of this product.
     */
    private MerchCategory category;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "item_sizing", joinColumns = @JoinColumn(name = "item_id"))
    @Column(name = "size")
    private List<String> sizing = new ArrayList<>();

    @ManyToOne(optional = true, cascade = CascadeType.MERGE)
    private Artist artist;

    /**
     * Gets the unique identifier of the product.
     *
     * @return the product id
     */
    public Long getId() {
        return id;
    }

    /**
     * Gets the price of the product in cents.
     *
     * @return the product price in cents
     */
    public Long getPrice() {
        return price;
    }

    /**
     * Checks whether the product is available as a reward.
     *
     * @return true if the product is a reward, false otherwise
     */
    public boolean isReward() {
        return reward;
    }

    /**
     * Gets the name of the product.
     *
     * @return the product name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the description of the product.
     *
     * @return the product description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gets the number of items that are left of the product.
     *
     * @return the number of items list
     */
    public int getItemsLeft() {
        return itemsLeft;
    }

    /*
     * Gets the images of a merch product.
     *
     * @return the images of the merch
     */
    public List<Image> getImages() {
        return images;
    }

    /**
     * Sets the images of the product.
     *
     * @param images images of the merch Product
     */
    public void setImages(List<Image> images) {
        this.images = images;
    }

    /*
     * Returns wheather a merch product is signed or not.
     *
     * @return the variable wheather the product is signed or not
     */
    public boolean isSigned() {
        return signed;
    }

    /**
     * Sets the signed attribute of a merch product.
     *
     * @param signed product is signed or not
     */
    public void setSigned(boolean signed) {
        this.signed = signed;
    }

    /**
     * Sets the unique identifier of the product.
     *
     * @param id the new product id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Sets the price of the product in cents.
     *
     * @param price the new price of the product in cents
     */
    public void setPrice(Long price) {
        this.price = price;
    }

    /**
     * Sets whether the product is available as a reward.
     *
     * @param reward true if the product is a reward, false otherwise
     */
    public void setReward(boolean reward) {
        this.reward = reward;
    }

    /**
     * Sets the name of the product.
     *
     * @param name the new name of the product
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Sets the description of the product.
     *
     * @param description the new description of the product
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Set the number of items that are left of the product.
     *
     * @param itemsLeft the number of items that are left
     */
    public void setItemsLeft(int itemsLeft) {
        this.itemsLeft = itemsLeft;
    }

    /**
     * Sets the order of the product.
     *
     * @param orders the new order to be set
     */
    public void setOrders(List<Order> orders) {
        if (this.orders == null) {
            this.orders = new ArrayList<>();
        } else {
            this.orders.clear(); // Hibernate bleibt Besitzer der Collection
        }
        this.orders.addAll(orders); // Statt: this.orders = new ArrayList<>(...)
    }

    public void addToOrders(Order order) {
        if (this.orders == null) {
            this.orders = new ArrayList<>();
        }
        this.orders.add(order);
    }

    /**
     * Returns the order of the product.
     *
     * @return the order of this product
     */
    public List<Order> getOrders() {
        return orders;
    }

    /**
     * Sets the category og this product.
     *
     * @param category the new category of this product
     */
    public void setCategory(MerchCategory category) {
        this.category = category;
    }

    /**
     * a getter for this products category.
     *
     * @return this products category
     */
    public MerchCategory getCategory() {
        return category;
    }

    /**
     * Sets all available sizes for this item.
     *
     * @param sizing all available sizes of this item
     */
    public void setSizing(List<String> sizing) {
        this.sizing = sizing;
    }

    /**
     * Retunrs all available sizes for this item.
     *
     * @return all sizes of this item
     */
    public List<String> getSizing() {
        return sizing;
    }

    public Artist getArtist() {
        return artist;
    }

    public void setArtist(Artist artist) {
        this.artist = artist;
    }

    @Override
    public String toString() {
        return "MerchProduct{"
            + "id=" + id
            + ", price=" + price
            + ", reward=" + reward
            + ", name='" + name + '\''
            + ", description='" + description + '\''
            + ", itemsLeft='" + itemsLeft + '\''
            + '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        MerchProduct that = (MerchProduct) obj;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    public static final class MerchProductBuilder {
        private Long id;
        private Long price;
        private boolean reward;
        private String name;
        private String description;
        private int itemsLeft;
        private List<Order> orders;
        private Artist artist;
        private List<Image> images;
        private boolean signed;
        private MerchCategory category;
        private List<String> sizing;

        private MerchProductBuilder() {}

        public static MerchProductBuilder aMerchProduct() {
            return new MerchProductBuilder();
        }

        public MerchProductBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public MerchProductBuilder withCategory(MerchCategory category) {
            this.category = category;
            return this;
        }

        public MerchProductBuilder withPrice(Long price) {
            this.price = price;
            return this;
        }

        public MerchProductBuilder withReward(boolean reward) {
            this.reward = reward;
            return this;
        }

        public MerchProductBuilder withName(String name) {
            this.name = name;
            return this;
        }

        public MerchProductBuilder withDescription(String description) {
            this.description = description;
            return this;
        }

        public MerchProductBuilder withItemsLeft(int itemsLeft) {
            this.itemsLeft = itemsLeft;
            return this;
        }

        public MerchProductBuilder withOrders(List<Order> orders) {
            this.orders = orders;
            return this;
        }

        public MerchProductBuilder withArtist(Artist artist) {
            this.artist = artist;
            return this;
        }

        public MerchProductBuilder withSizing(List<String> sizing) {
            this.sizing = sizing;
            return this;
        }

        public MerchProductBuilder withImages(List<Image> images) {
            this.images = images;
            return this;
        }

        public MerchProductBuilder withSigned(boolean signed) {
            this.signed = signed;
            return this;
        }

        public MerchProduct build() {
            MerchProduct merchProduct = new MerchProduct();
            merchProduct.id = id;
            merchProduct.price = price;
            merchProduct.reward = reward;
            merchProduct.name = name;
            merchProduct.description = description;
            merchProduct.itemsLeft = itemsLeft;
            merchProduct.orders = orders;
            merchProduct.artist = artist;
            merchProduct.images = images;
            merchProduct.signed = signed;
            merchProduct.sizing = sizing;

            return merchProduct;
        }
    }
}
