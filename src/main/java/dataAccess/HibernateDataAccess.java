package dataAccess;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.imageio.ImageIO;

import configuration.UtilDate;
import domain.Sale;
import domain.Seller;
import exceptions.FileNotUploadedException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import exceptions.UserAlreadyExistException;
import exceptions.UserNotExistException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

public class HibernateDataAccess {
    private static final int baseSize = 160;
    private static final String basePath="src/main/resources/images/";
    
    public HibernateDataAccess() {
    	initializeDB();
    }

    public void initializeDB(){
		EntityManager em = JPAUtil.getEntityManager();
		em.getTransaction().begin();

		try { 
	       
		    //Create sellers 
			Seller seller1=new Seller("seller1@gmail.com","Aitor Fernandez", "1234");
			Seller seller2=new Seller("seller22@gmail.com","Ane Gaztañaga", "1234");
			Seller seller3=new Seller("seller3@gmail.com","Test Seller", "1234");

			
			//Create products
			Date today = UtilDate.trim(new Date());
		
			
			seller1.addSale("futbol baloia", "oso polita, gutxi erabilita", 10, 2,  today, null);
			seller1.addSale("salomon mendiko botak", "44 zenbakia, 3 ateraldi",20,  2,  today, null);
			seller1.addSale("samsung 42\" telebista", "berria, erabili gabe", 175, 1,  today, null);


			seller2.addSale("imac 27", "7 urte, dena ondo dabil", 1, 200,today, null);
			seller2.addSale("iphone 17", "oso gutxi erabilita", 2, 400, today, null);
			seller2.addSale("orbea mendiko bizikleta", "29\" 10 urte, mantenua behar du", 3,225, today, null);
			seller2.addSale("polar kilor erlojua", "Vantage M, ondo dago", 3, 30, today, null);

			seller3.addSale("sukaldeko mahaia", "1.8*0.8, 4 aulkiekin. Prezio finkoa", 3,45, today, null);

			
			em.persist(seller1);
			em.persist(seller2);
			em.persist(seller3);

	
			em.getTransaction().commit();
			System.out.println("Db initialized");
		}
		catch (Exception e){
			e.printStackTrace();
		} finally {
			em.close();
		}
	}
    
    //Dataren salbuespena kendu dut, data aukeratzeko kalendarioak ez baitu uzten data hauek aukeratzen
	public Sale createSale(String title, String description, int status, float price,  Date pubDate, String sellerEmail, File file) throws  ParamNullException, SaleAlreadyExistException, ParamNullException, FileNotUploadedException {
		EntityManager em = JPAUtil.getEntityManager();
		System.out.println(">> DataAccess: createSale=> title= "+title+" seller="+sellerEmail);
		if (title==null || description==null || pubDate==null || sellerEmail==null)
			throw new ParamNullException("ERROR, inongo parametrorik ezin da null izan");
		if (file==null)
			throw new FileNotUploadedException("ERROR, argazkia bat igo behar da");
		
		try {
			em.getTransaction().begin();
			
			Seller seller = em.find(Seller.class, sellerEmail);
			
			if (seller == null) {
				em.getTransaction().rollback();
				return null;
			}
			
			if (seller.doesSaleExists( title)) {
				em.getTransaction().rollback();
				throw new SaleAlreadyExistException("ERROR, Eskaintza jada existizen da");
			}

			Sale sale = seller.addSale(title, description, status, price, pubDate, file);

			em.getTransaction().commit();
			System.out.println("sale stored "+sale+ " "+seller);

			return sale;
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
		        em.getTransaction().rollback();
		    }
			e.printStackTrace();
			return null;
		} finally {
			em.close();
		}
	}
	
	public List<Sale> getSales(String desc) {
		System.out.println(">> DataAccess: getProducts=> from= "+desc);
		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Sale> query = em.createQuery("SELECT s FROM Sale s WHERE s.title LIKE ?1",Sale.class);   
			query.setParameter(1, "%"+desc+"%");
		 	return query.getResultList();
		} catch(Exception e) {
			e.printStackTrace();
			return new ArrayList<>();
		} finally {
			em.close();
		}
	}
	
	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		System.out.println(">> DataAccess: getProducts=> from= "+desc);
		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Sale> query = em.createQuery("SELECT s FROM Sale s WHERE s.title LIKE ?1 AND s.pubDate <=?2",Sale.class);   
			query.setParameter(1, "%"+desc+"%");
			query.setParameter(2,pubDate);
		 	return query.getResultList();
		} catch (Exception e) {
			e.printStackTrace();
			return new ArrayList<>();
		} finally {
			em.close();
		}
	}
	
	public BufferedImage getFile(String fileName) {
		File file=new File(basePath+fileName);
		BufferedImage targetImg=null;
		try {
             targetImg = rescale(ImageIO.read(file));
        } catch (IOException ex) {
            //Logger.getLogger(MainAppFrame.class.getName()).log(Level.SEVERE, null, ex);
        }
		return targetImg;

	}
	
	public BufferedImage rescale(BufferedImage originalImage) {
		System.out.println("rescale "+originalImage);
        BufferedImage resizedImage = new BufferedImage(baseSize, baseSize, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resizedImage.createGraphics();
        g.drawImage(originalImage, 0, 0, baseSize, baseSize, null);
        g.dispose();
        return resizedImage;
    }
	
	public Seller register(String email, String name, String password) throws UserAlreadyExistException{
		System.out.println(">> DataAccess: register=> email= " + email + " name= " + name);
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Seller exist = em.find(Seller.class, email);
			
			if (exist != null) {
				em.getTransaction().rollback();
				throw new UserAlreadyExistException();
			}
			
			Seller sel = new Seller(email, name, password);
			em.persist(sel);
			em.getTransaction().commit();
			return sel;
		} catch(Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			e.printStackTrace();
			return null;
		} finally {
			em.close();
		}
	}
	
	public Seller login(String email, String password) throws UserNotExistException {
		System.out.println(">> DataAccess: login=> email= " + email);
		EntityManager em = JPAUtil.getEntityManager();
		
		try {
			Seller sel = em.find(Seller.class, email);
			if (sel != null) {
				return sel;
			}
			throw new UserNotExistException();
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		} finally {
			em.close();
		}
	}
	
	public Seller registerEgin(String email, String name, String password) throws UserAlreadyExistException {
		System.out.println(">> DataAccess: register=> email= " + email + "name= " + name);
		EntityManager em = JPAUtil.getEntityManager();
		
		try {
			em.getTransaction().begin();
			Seller sel = em.find(Seller.class, email);
			if (sel != null) {
				throw new UserAlreadyExistException();
			}
			sel = new Seller(email, name, password);
		} catch (Exception e) {
			e.printStackTrace();
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			return null;
		} finally {
			em.close();
		}
		return null;
	}
}
