package eredua.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import businessLogic.BLFacade;
import domain.Purchase;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("erositakoak")
@SessionScoped
public class ErositakoakIkusi implements Serializable {

	private static final long serialVersionUID = 1L;
	private BLFacade facadeBL = FacadeBean.getBusinessLogic();
	private List<Purchase> erosiak;
	private Date purchaseDate;
	private Integer erositakoKop;
	private boolean bilatua;
	private float price;
	private String title;
	@Inject
	private LoginBean loginbean;
	private Purchase aukeratutakoErosketa;

	public void bilatu() {
		erosiak = facadeBL.getPurchases(loginbean.getEmail(), title);

		erositakoKop = erosiak.size();
		setBilatua(true);
	}

	public String atzeraEgin() {
		this.erosiak = new ArrayList<Purchase>();
		this.setBilatua(false);
		this.title = "";
		return "atzeraEros";
	}

	public String bistaratuErosketa(Purchase erosia) {
		this.aukeratutakoErosketa = erosia;
		return "bistaratuEros";
	}

	public Date getPurchaseDate() {
		return purchaseDate;
	}

	public void setPurchaseDate(Date purchaseDate) {
		this.purchaseDate = purchaseDate;
	}

	public Integer getErositakoKop() {
		return erositakoKop;
	}

	public void setErositakoKop(Integer erositakoKop) {
		this.erositakoKop = erositakoKop;
	}

	public float getPrice() {
		return price;
	}

	public void setPrice(float price) {
		this.price = price;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public Purchase getAukeratutakoErosketa() {
		return aukeratutakoErosketa;
	}

	public void setAukeratutakoErosketa(Purchase aukeratutakoErosketa) {
		this.aukeratutakoErosketa = aukeratutakoErosketa;
	}

	public boolean isBilatua() {
		return bilatua;
	}

	public void setBilatua(boolean bilatua) {
		this.bilatua = bilatua;
	}

	public List<Purchase> getErosiak() {
		return erosiak;
	}

	public void setErosiak(List<Purchase> erosiak) {
		this.erosiak = erosiak;
	}
}
