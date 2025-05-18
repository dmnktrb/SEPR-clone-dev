package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.util.List;

/**
 * Represents a User of this web application.
 */
@Entity
@Table(name = "application_user")
public class ApplicationUser {

    /**
     * a unique id to identify a specific user.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The first name of a user represented as a string.
     */
    @Column(nullable = false, length = 100)
    private String firstName;

    /**
     * The last name of a user represented as a string.
     */
    @Column(nullable = false, length = 100)
    private String lastName;


    /**
     * The city of the user.
     */
    @Column(nullable = true, length = 100)
    private String city;


    /**
     * The unique email of a user.
     */
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    /**
     * the password as a user stored as a salted string.
     */
    @Column(nullable = false, length = 255)
    private String password;

    /**
     * The amount of loyalty points a user has.
     */
    private int loyaltyPoints;


    /**
     * The city a user lives in represented as a string.
     */
    @Column(nullable = true, length = 100)
    private String city;

    /**
     * The street a user lives in represented as a string.
     */
    @Column(nullable = true, length = 100)
    private String street;

    /**
     * The house number of the users place of residence.
     */
    @Column(nullable = true)
    private String houseNr;

    /**
     * The zip code of the users place of residence.
     */
    @Column(nullable = true)
    private Integer zipCode;


    /**
     * The country of the users place of residence.
     */
    @Column(nullable = true, length = 100)
    private String country;

    @Column(nullable = false, name = "failed_login_attempts", columnDefinition = "int default 0")
    private int failedLoginAttempts = 0;

    /**
     * determines whether a user is an admin.
     */
    private boolean admin;

    /**
     * determines whether a user is banned.
     */
    private boolean banned;

    /**
     * A list of all newsPages that this user has read.
     */
    @ManyToMany(cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH}, fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_read_news",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "news_id")
    )
    private List<NewsPage> readNews;

    @OneToOne(cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinColumn(name = "order_id")
    private Order cart;

    /**
     * The default constructor of a user.
     */
    public ApplicationUser() {}

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void setLoyaltyPoints(int loyaltyPoints) {
        this.loyaltyPoints = loyaltyPoints;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getHouseNr() {
        return houseNr;
    }

    public void setHouseNr(String houseNr) {
        this.houseNr = houseNr;
    }

    public Integer getZipCode() {
        return zipCode;
    }

    public void setZipCode(Integer zipCode) {
        this.zipCode = zipCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public void setFailedLoginAttempts(int failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }

    public boolean isBanned() {
        return banned;
    }

    public void setBanned(boolean banned) {
        this.banned = banned;
    }

    public List<NewsPage> getReadNews() {
        return readNews;
    }

    public void setReadNews(List<NewsPage> readNews) {
        this.readNews = readNews;
    }

    public Order getCart() {
        return cart;
    }

    public void setCart(Order cart) {
        this.cart = cart;
    }

    @Override
    public String toString() {
        return "ApplicationUser{"
            + "id=" + id
            + ", firstName='" + firstName + '\''
            + ", lastName='" + lastName + '\''
            + ", email='" + email + '\''
            + ", password='" + "[PROTECTED]" + '\''
            + ", loyaltyPoints=" + loyaltyPoints
            + ", city='" + city + '\''
            + ", street='" + street + '\''
            + ", houseNr=" + houseNr
            + ", zipCode=" + zipCode
            + ", country='" + country + '\''
            + ", failedLoginAttempts='" + failedLoginAttempts + '\''
            + ", admin=" + admin
            + ", banned=" + banned
            + ", readNews=" + readNews
            + ", cart=" + cart
            + '}';
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        ApplicationUser that = (ApplicationUser) o;

        return id != null ? id.equals(that.id) : that.id == null;
    }

    public static class Builder {

        private Long id;
        private String firstName;
        private String lastName;
        private String email;
        private String password;
        private int loyaltyPoints;
        private String city;
        private String street;
        private String houseNr;
        private Integer zipCode;
        private String country;
        private int failedLoginAttempts;
        private boolean admin;
        private boolean banned;
        private List<NewsPage> readNews;
        private Order cart;

        public  static Builder anApplicationUser() {
            return new Builder();
        }

        public Builder withId(Long id) {
            this.id = id;
            return this;
        }

        public Builder withFirstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public Builder withLastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public Builder withEmail(String email) {
            this.email = email;
            return this;
        }

        public Builder withPassword(String password) {
            this.password = password;
            return this;
        }

        public Builder withLoyaltyPoints(int loyaltyPoints) {
            this.loyaltyPoints = loyaltyPoints;
            return this;
        }

        public Builder withCity(String city) {
            this.city = city;
            return this;
        }

        public Builder withStreet(String street) {
            this.street = street;
            return this;
        }

        public Builder withHouseNr(String houseNr) {
            this.houseNr = houseNr;
            return this;
        }

        public Builder withZipCode(Integer zipCode) {
            this.zipCode = zipCode;
            return this;
        }

        public Builder withCountry(String country) {
            this.country = country;
            return this;
        }

        public Builder withFailedLoginAttempts(int failedLoginAttempts) {
            this.failedLoginAttempts = failedLoginAttempts;
            return this;
        }

        public Builder withAdmin(boolean admin) {
            this.admin = admin;
            return this;
        }

        public Builder withBanned(boolean banned) {
            this.banned = banned;
            return this;
        }

        public Builder withReadNews(List<NewsPage> readNews) {
            this.readNews = readNews;
            return this;
        }

        public Builder withCart(Order cart) {
            this.cart = cart;
            return this;
        }


        public ApplicationUser build() {
            ApplicationUser user = new ApplicationUser();
            user.id = this.id;
            user.firstName = this.firstName;
            user.lastName = this.lastName;
            user.email = this.email;
            user.password = this.password;
            user.loyaltyPoints = this.loyaltyPoints;
            user.city = this.city;
            user.street = this.street;
            user.houseNr = this.houseNr;
            user.zipCode = this.zipCode;
            user.country = this.country;
            user.failedLoginAttempts = this.failedLoginAttempts;
            user.admin = this.admin;
            user.banned = this.banned;
            user.readNews = this.readNews;
            user.cart = this.cart;
            return user;
        }
    }
}