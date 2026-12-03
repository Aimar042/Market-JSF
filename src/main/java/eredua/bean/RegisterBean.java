package eredua.bean;

import java.io.Serializable;

import jakarta.faces.view.ViewScoped;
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
	
	public String atzeraEgin() {
		this.email = null;
		this.password = null;
		return "atzerareg";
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
