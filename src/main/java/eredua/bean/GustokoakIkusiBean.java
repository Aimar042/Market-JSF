package eredua.bean;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import javax.imageio.ImageIO;

import businessLogic.BLFacade;
import domain.Sale;
import exceptions.NotInFavoritesException;
import exceptions.SaleAlreadyPurchasedException;
import exceptions.SaleNotExistException;
import exceptions.UserNotExistException;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("fav")
@SessionScoped
public class GustokoakIkusiBean implements Serializable {

	private static final long serialVersionUID = 1L;
	private BLFacade facadeBL = FacadeBean.getBusinessLogic();
	private List<Sale> gustokoak;
	private Integer gustokoKop;
	private boolean bilatua;
	private float price;
	private String title;
	@Inject
	private LoginBean loginbean;
	private Sale aukeratutakoGustokoa;
	private String file64;
	private Integer azkenGustokoaId;
	private boolean erosia;
	private boolean favorito;
	
	public String atzeraEgin() {
		this.gustokoak = new ArrayList<Sale>();
		this.setBilatua(false);
		this.title = "";
		return "atzeraGus";
	}
	
	public String bilatu() {
		try {
			gustokoak = facadeBL.getFavorites(loginbean.getSeller().getEmail());
			gustokoKop = gustokoak.size();
			setBilatua(true);
			return "gustokoak";
		} catch (UserNotExistException e) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Ez duzu saiorik hasi hau egiteko", null));
		}
		return null;
	}
	
	public boolean isInFavorites() {
		return favorito;
	}
	
	public void erosiEskaintza() {
		try {
			facadeBL.buySale(loginbean.getSeller().getEmail(), aukeratutakoGustokoa.getSaleNumber());
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage("Eskaintza ongi erosia izan da!", null));
			setErosia(true);
			setFavorito(false);
		} catch (SaleNotExistException e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Barkatu, baina eskaintza ez da existitzen", null));
		} catch (UserNotExistException e)  {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ez duzu sesiorik hasi", null));
		} catch (SaleAlreadyPurchasedException e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Norbaitek eskaintza hau jada erosi du", null));
		}
	}
	
	public void gustokoetatikEzabatu() {
		try {
			facadeBL.removeFavorite(loginbean.getSeller().getEmail(), aukeratutakoGustokoa.getSaleNumber());
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Ongi ezabatua zerrendatik", null));
			setFavorito(false);
		} catch (SaleNotExistException e) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Eskaintza hau ez da existitzen edota erosia izan da", null));
		} catch (UserNotExistException e) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Ez duzu saiorik hasi hau egiteko", null));
		} catch (NotInFavoritesException e) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Eskaintza ez dago gustokoen zerrendan", null));
		}
	}
	
	public String bistaratuGustokoa(Sale gustokoa) {
		this.aukeratutakoGustokoa = gustokoa;
		this.erosia = gustokoa.isPurchased();
		this.favorito = true;
		return "bistaratuGus";
	}
	
	public String bistaratutikAtzera() {
		this.bilatu();
		return "atzera";
	}
	
	public String egoeraToString() {
		if(aukeratutakoGustokoa.getStatus() == 0) {
			return "Berria";
		} else if(aukeratutakoGustokoa.getStatus() == 1) {
			return "Oso ona";
		} else if(aukeratutakoGustokoa.getStatus() == 2) {
			return "Egokia";
		} else {
			return "Txarra";
		}
	}
	
	public String getFile64() {
		if (aukeratutakoGustokoa == null || aukeratutakoGustokoa.getFile() == null) {
			return null;
		}
		try {
			if (!aukeratutakoGustokoa.getSaleNumber().equals(azkenGustokoaId)) {
				azkenGustokoaId = aukeratutakoGustokoa.getSaleNumber();
				file64 = null;
			}
			BufferedImage img = (BufferedImage) facadeBL.downloadImage(aukeratutakoGustokoa.getFile());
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


	public List<Sale> getGustokoak() {
		return gustokoak;
	}


	public void setGustokoak(List<Sale> gustokoak) {
		this.gustokoak = gustokoak;
	}


	public Integer getGustokoKop() {
		return gustokoKop;
	}


	public void setGustokoKop(Integer gustokoKop) {
		this.gustokoKop = gustokoKop;
	}


	public boolean isBilatua() {
		return bilatua;
	}


	public void setBilatua(boolean bilatua) {
		this.bilatua = bilatua;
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


	public Sale getAukeratutakoGustokoa() {
		return aukeratutakoGustokoa;
	}


	public void setAukeratutakoGustokoa(Sale aukeratutakoGustokoa) {
		this.aukeratutakoGustokoa = aukeratutakoGustokoa;
	}

	public boolean isErosia() {
		return erosia;
	}

	public void setErosia(boolean erosia) {
		this.erosia = erosia;
	}

	public boolean isFavorito() {
		return favorito;
	}

	public void setFavorito(boolean favorito) {
		this.favorito = favorito;
	}
}
