package eredua.bean;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import javax.imageio.ImageIO;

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
	private String file64;
	private Integer azkenEskaintzaId;

	public String bilatu() {
		erosiak = facadeBL.getPurchases(loginbean.getSeller().getEmail(), title);

		erositakoKop = erosiak.size();
		setBilatua(true);
		return "erositakoak";
	}

	public String atzeraEgin() {
		this.erosiak = new ArrayList<Purchase>();
		this.setBilatua(false);
		this.title = "";
		return "atzeraEros";
	}
	
	public String bistaratutikAtzera() {
		this.bilatu();
		return "atzera";
	}
	
	public String egoeraToString() {
		if(aukeratutakoErosketa.getSale().getStatus() == 0) {
			return "Berria";
		} else if(aukeratutakoErosketa.getSale().getStatus() == 1) {
			return "Oso ona";
		} else if(aukeratutakoErosketa.getSale().getStatus() == 2) {
			return "Egokia";
		} else {
			return "Txarra";
		}
	}
	
	public String getFile64() {
		if (aukeratutakoErosketa == null || aukeratutakoErosketa.getSale().getFile() == null) {
			return null;
		}
		try {
			if (!aukeratutakoErosketa.getSale().getSaleNumber().equals(azkenEskaintzaId)) {
				azkenEskaintzaId = aukeratutakoErosketa.getSale().getSaleNumber();
				file64 = null;
			}
			BufferedImage img = (BufferedImage) facadeBL.downloadImage(aukeratutakoErosketa.getSale().getFile());
			if(img == null) {
				return null;
			}
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			ImageIO.write(img, "png", baos);
			return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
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
