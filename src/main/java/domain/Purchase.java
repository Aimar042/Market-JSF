package domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

import java.io.Serializable;
import java.util.Date;

@SuppressWarnings("serial")
@Entity
public class Purchase implements Serializable {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer purchaseNumber;
	private Date purchaseDate;
	
	@ManyToOne
	private Seller buyer;

	@OneToOne
	private Sale sale;
	private String title = sale.getTitle();

	public Purchase() {
		super();
	}

	public Purchase(Seller buyer, Sale sale, Date purchaseDate) {
		this.buyer = buyer;
		this.purchaseDate = purchaseDate;
		this.sale = sale;
	}

	public Date getPurchaseDate() {
		return purchaseDate;
	}

	public void setPurchaseDate(Date purchaseDate) {
		this.purchaseDate = purchaseDate;
	}

	public Seller getBuyer() {
		return buyer;
	}

	public void setBuyer(Seller buyer) {
		this.buyer = buyer;
	}

	public Sale getSale() {
		return sale;
	}

	public void setSale(Sale sale) {
		this.sale = sale;
	}
}
