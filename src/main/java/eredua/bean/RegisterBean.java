package eredua.bean;

import java.io.Serializable;

import businessLogic.BLFacade;
import domain.Seller;
import exceptions.UserAlreadyExistException;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("register")
@ViewScoped
public class RegisterBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private String email;
	private String name;
	private String password;
	private String password2;
	private boolean passBerdinak;
	private boolean passDesberdinak;
	private BLFacade facadeBL = FacadeBean.getBusinessLogic();
	
	@Inject 
	private LoginBean loginbean;
	
	
	public String atzeraEgin() {
		this.email = null;
		this.password = null;
		return "atzerareg";
	}
	
	public String registerEgin() {
		
		try {
			Seller sel = facadeBL.register(email, name, password);
			loginbean.setSeller(sel);
			FacesContext context = FacesContext.getCurrentInstance();
			context.getExternalContext().getFlash().setKeepMessages(true);
			context.addMessage(null, new FacesMessage("Erregistratua, ongi etorri " + sel.getName() + "!"));	
			return "register";
		} catch (UserAlreadyExistException e) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Email honekin erabiltzaile bat existitzen da jada", null));
		}
		
		return null;
	}
	public boolean getPassBerdinak() {
		return password != null && !password.isEmpty() && password.equals(password2);
	}
	
	public boolean getPassDesberdinak() {
		return password2 != null && !password2.isEmpty() && !password2.equals(password);
	}
	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getPassword2() {
		return password2;
	}

	public void setPassword2(String password2) {
		this.password2 = password2;
	}
}
