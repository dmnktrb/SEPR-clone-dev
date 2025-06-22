package at.ac.tuwien.sepr.groupphase.backend.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "images")
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String filetype;

    @Lob
    @Column(nullable = false)
    private byte[] data;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "news_page_id", nullable = true)
    @JsonBackReference("newsPage-images")
    private NewsPage newsPage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merch_product_id", nullable = true)
    @JsonBackReference("merch-images")
    private MerchProduct merchProduct;

    // Getters and Setters

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getFiletype() {
        return filetype;
    }

    public void setFiletype(String filetype) {
        this.filetype = filetype;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }

    public NewsPage getNewsPage() {
        return newsPage;
    }

    public void setNewsPage(NewsPage newsPage) {
        this.newsPage = newsPage;
    }

    public MerchProduct getMerchProduct() {
        return merchProduct;
    }

    public void setMerchProduct(MerchProduct merchProduct) {
        this.merchProduct = merchProduct;
    }

    // Builder

    public static final class ImageBuilder {
        private String filetype;
        private byte[] data;
        private NewsPage newsPage;
        private MerchProduct merchProduct;

        private ImageBuilder() {}

        public static ImageBuilder anImage() {
            return new ImageBuilder();
        }

        public ImageBuilder withFiletype(String filetype) {
            this.filetype = filetype;
            return this;
        }

        public ImageBuilder withData(byte[] data) {
            this.data = data;
            return this;
        }

        public ImageBuilder withNewsPage(NewsPage newsPage) {
            this.newsPage = newsPage;
            return this;
        }

        public ImageBuilder withMerchProduct(MerchProduct merchProduct) {
            this.merchProduct = merchProduct;
            return this;
        }

        public Image build() {
            Image image = new Image();
            image.setFiletype(filetype);
            image.setData(data);
            image.setNewsPage(newsPage);
            image.setMerchProduct(merchProduct);
            return image;
        }
    }
}
