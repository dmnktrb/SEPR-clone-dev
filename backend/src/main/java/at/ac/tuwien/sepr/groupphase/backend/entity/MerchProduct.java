package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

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
    private float price;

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
    public float getPrice() {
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
    public void setPrice(float price) {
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

    @Override
    public String toString() {
        return "MerchProduct{" +
            "id=" + id +
            ", price=" + price +
            ", reward=" + reward +
            ", name='" + name + '\'' +
            ", description='" + description + '\'' +
            '}';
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
        private float price;
        private boolean reward;
        private String name;
        private String description;

        private MerchProductBuilder() {}

        public static MerchProductBuilder aMerchProduct() {
            return new MerchProductBuilder();
        }

        public MerchProductBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public MerchProductBuilder withPrice(float price) {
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

        public MerchProduct build() {
            MerchProduct merchProduct = new MerchProduct();
            merchProduct.id = id;
            merchProduct.price = price;
            merchProduct.reward = reward;
            merchProduct.name = name;
            merchProduct.description = description;
            return merchProduct;
        }
    }
}
