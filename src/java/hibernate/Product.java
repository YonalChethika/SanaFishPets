
package hibernate;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "product")
public class Product implements Serializable{
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;
    @Column(name = "title" , nullable = false)
    private String title;
      @Column(name = "description" , nullable = false)
    private String description;
      @Column(name = "price" , nullable = false)
    private double price;
      @Column(name = "qty" , nullable = false)
    private int qty;
       @Column(name = "created_at")
    private Date created_at;
       @ManyToOne
       @JoinColumn(name = "user_id")
    private User user_id;
        @ManyToOne
       @JoinColumn(name = "color_id")
    private Color color_id;
         @ManyToOne
       @JoinColumn(name = "status_id")
    private Status status_id;
          @ManyToOne
       @JoinColumn(name = "quality_id")
    private Quality quality_id;
           @ManyToOne
       @JoinColumn(name = "storage_id")
    private Storage storage_id;
            @ManyToOne
       @JoinColumn(name = "variety_id")
    private Variety variety_id;

    public Product() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public Date getCreated_at() {
        return created_at;
    }

    public void setCreated_at(Date created_at) {
        this.created_at = created_at;
    }

    public User getUser_id() {
        return user_id;
    }

    public void setUser_id(User user_id) {
        this.user_id = user_id;
    }

    public Color getColor_id() {
        return color_id;
    }

    public void setColor_id(Color color_id) {
        this.color_id = color_id;
    }

    public Status getStatus_id() {
        return status_id;
    }

    public void setStatus_id(Status status_id) {
        this.status_id = status_id;
    }

    public Quality getQuality_id() {
        return quality_id;
    }

    public void setQuality_id(Quality quality_id) {
        this.quality_id = quality_id;
    }

    public Storage getStorage_id() {
        return storage_id;
    }

    public void setStorage_id(Storage storage_id) {
        this.storage_id = storage_id;
    }

    public Variety getVariety_id() {
        return variety_id;
    }

    public void setVariety_id(Variety variety_id) {
        this.variety_id = variety_id;
    }
    
    
}
