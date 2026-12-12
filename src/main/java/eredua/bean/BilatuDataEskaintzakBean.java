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
import domain.Sale;
import exceptions.FavoriteAlreadyExistException;
import exceptions.SaleAlreadyPurchasedException;
import exceptions.SaleNotExistException;
import exceptions.UserNotExistException;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("databila")
@SessionScoped
public class BilatuDataEskaintzakBean implements Serializable {

	private static final long serialVersionUID = 1L;
	private BLFacade facadeBL = FacadeBean.getBusinessLogic();
	private String eskaintzIzena;
	private List<Sale> eskaintzak = new ArrayList<>();
	private int eskaintzaKop;
	private String tituloa;
	private Date pubdate;
	private boolean bilatua = false;
	private boolean erosia = false;
	private boolean favorito = false;
	private Sale aukeratutakoEskaintza;
	private String file64;
	private Integer azkenEskaintzaId;

	@Inject
	private LoginBean loginbean;

	public String egoeraToString() {
		if (aukeratutakoEskaintza.getStatus() == 0) {
			return "Berria";
		} else if (aukeratutakoEskaintza.getStatus() == 1) {
			return "Oso ona";
		} else if (aukeratutakoEskaintza.getStatus() == 2) {
			return "Egokia";
		} else {
			return "Txarra";
		}
	}

	public String atzeraEgin() {
		this.eskaintzak = new ArrayList<>();
		this.bilatua = false;
		this.tituloa = "";
		return "atzera";
	}

	public String bistaratutikAtzera() {
		this.bilatu();
		this.erosia = false;
		return "atzera";
	}

	public String bilatu() {
		eskaintzak = new ArrayList<>();
		if (pubdate == null) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Data bat aukeratu mesedez", null));
			return null;
		}
		List<Sale> esk = facadeBL.getSales(tituloa);
		for (Sale sale : esk) {
			if (!sale.getSeller().getEmail().equals(loginbean.getSeller().getEmail()) && !sale.isPurchased() && (sale.getPublicationDate()).equals(pubdate)) {
				eskaintzak.add(sale);
			}
		}

		eskaintzaKop = eskaintzak.size();
		this.bilatua = true;
		return "bilatudat";
	}

	public String bistaratuEskaintza(Sale eskaintza) {
		this.aukeratutakoEskaintza = eskaintza;
		this.erosia = eskaintza.isPurchased();
		this.favorito = false;
		if (!this.erosia) {
			try {
				this.favorito = facadeBL.isInFavorites(loginbean.getSeller().getEmail(), eskaintza.getSaleNumber());
			} catch (UserNotExistException e) {
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ez duzu sesiorik hasi", null));
			}
		}
		return "bistaratu";
	}

	public void erosiEskaintza() {
		try {
			facadeBL.buySale(loginbean.getSeller().getEmail(), aukeratutakoEskaintza.getSaleNumber());
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage("Eskaintza ongi erosia izan da!", null));
			erosia = true;
			favorito = false;
		} catch (SaleNotExistException e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Barkatu, baina eskaintza ez da existitzen", null));
		} catch (UserNotExistException e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ez duzu sesiorik hasi", null));
		} catch (SaleAlreadyPurchasedException e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Norbaitek eskaintza hau jada erosi du", null));
		}
	}

	public void gustokoetaraGehitu() {
		try {
			facadeBL.addFavorite(loginbean.getSeller().getEmail(), aukeratutakoEskaintza.getSaleNumber());
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
					"Eskaintza ongi gehitu da gustokoen zerrendara", null));
			favorito = true;
		} catch (UserNotExistException e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ez duzu sesiorik hasi", null));
		} catch (SaleNotExistException e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Barkatu, baina eskaintza ez da existitzen", null));
		} catch (FavoriteAlreadyExistException e) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Eskaintza jada zure gustokoen zerrendan dago", null));
		} catch (SaleAlreadyPurchasedException e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Eskaintza jada beste norbaitek erosi du", null));
		}
	}

	public boolean isInFavorites() {
		return favorito;
	}

	public String getFile64() {
		if (aukeratutakoEskaintza == null || aukeratutakoEskaintza.getFile() == null) {
			return null;
		}
		try {
			if (!aukeratutakoEskaintza.getSaleNumber().equals(azkenEskaintzaId)) {
				azkenEskaintzaId = aukeratutakoEskaintza.getSaleNumber();
				file64 = null;
			}
			BufferedImage img = (BufferedImage) facadeBL.downloadImage(aukeratutakoEskaintza.getFile());
			if (img == null) {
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

	public Date getMinDate() {
		return new Date();
	}

	public boolean getBilatua() {
		return this.bilatua;
	}

	public List<Sale> getEskaintzak() {
		return this.eskaintzak;
	}

	public int getEskaintzaKop() {
		return this.eskaintzaKop;
	}

	public void setEskaintzaKop(int kop) {
		this.eskaintzaKop = kop;
	}

	public String getEskaintzIzena() {
		return this.eskaintzIzena;
	}

	public String getTituloa() {
		return this.tituloa;
	}

	public void setTituloa(String tituloa) {
		this.tituloa = tituloa;
	}

	public Date getPubdate() {
		System.out.println(pubdate + "get");
		return pubdate;
	}

	public void setPubdate(Date pubdate) {
		System.out.println(pubdate + "set");
		this.pubdate = pubdate;
	}

	public Sale getAukeratutakoEskaintza() {
		return aukeratutakoEskaintza;
	}

	public void setAukeratutakoEskaintza(Sale aukeratutakoEskaintza) {
		this.aukeratutakoEskaintza = aukeratutakoEskaintza;
	}

	public boolean isErosia() {
		return this.erosia;
	}

	public void setErosia(boolean erosia) {
		this.erosia = erosia;
	}
}
