package eredua.bean;

import java.io.Serializable;

import businessLogic.BLFacade;
import domain.Seller;
import exceptions.UserNotExistException;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("login")
@SessionScoped
public class LoginBean implements Serializable{
	
	private static final long serialVersionUID = 1L;
	private BLFacade facadeBL = FacadeBean.getBusinessLogic();
	private String email;
	private String password;
	private Seller seller;

	public String loginEgin() {
		try {
			this.seller = facadeBL.login(email, password);
			if (!seller.getPassword().equals(password)) {
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Pasahitza ez da zuzena", null));
				return null;
			}
			FacesContext context = FacesContext.getCurrentInstance();
			context.getExternalContext().getFlash().setKeepMessages(true);
			context.addMessage(null, new FacesMessage("Kaixo " + seller.getName()));	
			return "login"; //TODO: Hacer el faces config de este outcome
		} catch(UserNotExistException e ) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Korreoa ez da zuzena edo ez da erabiltzailerik existitzen", null));
			return null;
		}
		
	}
	public Seller getSeller() {
		return seller;
	}
	public void setSeller(Seller seller) {
		this.seller = seller;
	}
	public String atzeraEgin() {
		this.email = null;
		this.password = null;
		return "atzeralog";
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
}
