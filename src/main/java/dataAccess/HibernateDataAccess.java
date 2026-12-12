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
import domain.Purchase;
import domain.Sale;
import domain.Seller;
import exceptions.FavoriteAlreadyExistException;
import exceptions.FileNotUploadedException;
import exceptions.NotInFavoritesException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import exceptions.SaleAlreadyPurchasedException;
import exceptions.SaleNotExistException;
import exceptions.UserAlreadyExistException;
import exceptions.UserNotExistException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

public class HibernateDataAccess {
	private static final int baseSize = 160;
	private static final String basePath = "src/main/resources/images/";

	public HibernateDataAccess() {
	}

	public void initializeDB() {
		EntityManager em = JPAUtil.getEntityManager();
		em.getTransaction().begin();

		try {

			// Create sellers
			Seller seller1 = new Seller("seller1@gmail.com", "Aitor Fernandez", "1234");
			Seller seller2 = new Seller("seller2@gmail.com", "Ane Gaztañaga", "1234");
			Seller seller3 = new Seller("seller3@gmail.com", "Jon Iturrioz", "1234");

			// Create products
			Date today = UtilDate.trim(new Date());

			seller1.addSale("futbol baloia", "oso polita, gutxi erabilita", 2, 10, today, null);
			seller1.addSale("salomon mendiko botak", "44 zenbakia, 3 ateraldi", 2, 20, today, null);
			seller1.addSale("samsung 42\" telebista", "berria, erabili gabe", 1, 175, today, null);

			seller2.addSale("imac 27", "7 urte, dena ondo dabil", 1, 200, today, null);
			seller2.addSale("iphone 17", "oso gutxi erabilita", 2, 400, today, null);
			seller2.addSale("orbea mendiko bizikleta", "29\" 10 urte, mantenua behar du", 3, 225, today, null);
			seller2.addSale("polar kilor erlojua", "Vantage M, ondo dago", 3, 30, today, null);

			seller3.addSale("sukaldeko mahaia", "1.8*0.8, 4 aulkiekin. Prezio finkoa", 3, 45, today, null);

			em.persist(seller1);
			em.persist(seller2);
			em.persist(seller3);

			em.getTransaction().commit();
			System.out.println("Db initialized");
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			em.close();
		}
	}

	// Dataren salbuespena kendu dut, data aukeratzeko kalendarioak ez baitu uzten
	// data hauek aukeratzen
	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail,
			File file)
			throws ParamNullException, SaleAlreadyExistException, ParamNullException, FileNotUploadedException {
		EntityManager em = JPAUtil.getEntityManager();
		System.out.println(">> DataAccess: createSale=> title= " + title + " seller=" + sellerEmail);
		if (title == null || description == null || pubDate == null || sellerEmail == null)
			throw new ParamNullException("ERROR, inongo parametrorik ezin da null izan");
		if (file == null)
			throw new FileNotUploadedException("ERROR, argazkia bat igo behar da");

		try {
			em.getTransaction().begin();

			Seller seller = em.find(Seller.class, sellerEmail);

			if (seller == null) {
				em.getTransaction().rollback();
				return null;
			}

			if (seller.doesSaleExists(title)) {
				em.getTransaction().rollback();
				throw new SaleAlreadyExistException("ERROR, Eskaintza jada existizen da");
			}

			Sale sale = seller.addSale(title, description, status, price, pubDate, file);

			em.getTransaction().commit();
			System.out.println("sale stored " + sale + " " + seller);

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
		System.out.println(">> DataAccess: getProducts=> from= " + desc);
		EntityManager em = JPAUtil.getEntityManager();
		try {
			String parametroa;
			if (desc == null || desc.isBlank()) {
				parametroa = "%";
			} else {
				parametroa = "%" + desc.trim() + "%";
			}

			TypedQuery<Sale> query = em.createQuery("SELECT s FROM Sale s WHERE s.title LIKE :parametroa", Sale.class);
			query.setParameter("parametroa", parametroa);
			return query.getResultList();
		} catch (Exception e) {
			e.printStackTrace();
			return new ArrayList<>();
		} finally {
			em.close();
		}
	}

	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		System.out.println(">> DataAccess: getProducts=> from= " + desc);
		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Sale> query = em.createQuery("SELECT s FROM Sale s WHERE s.title LIKE ?1 AND s.pubDate <=?2",
					Sale.class);
			query.setParameter(1, "%" + desc + "%");
			query.setParameter(2, pubDate);
			return query.getResultList();
		} catch (Exception e) {
			e.printStackTrace();
			return new ArrayList<>();
		} finally {
			em.close();
		}
	}

	public BufferedImage getFile(String fileName) {
		File file = new File(basePath + fileName);
		BufferedImage targetImg = null;
		try {
			targetImg = rescale(ImageIO.read(file));
		} catch (IOException ex) {
			// Logger.getLogger(MainAppFrame.class.getName()).log(Level.SEVERE, null, ex);
		}
		return targetImg;

	}

	public BufferedImage rescale(BufferedImage originalImage) {
		System.out.println("rescale " + originalImage);
		BufferedImage resizedImage = new BufferedImage(baseSize, baseSize, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = resizedImage.createGraphics();
		g.drawImage(originalImage, 0, 0, baseSize, baseSize, null);
		g.dispose();
		return resizedImage;
	}

	public Seller register(String email, String name, String password) throws UserAlreadyExistException {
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
		} catch (UserAlreadyExistException e) {
			throw e;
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

	public Seller login(String email, String password) throws UserNotExistException {
		System.out.println(">> DataAccess: login=> email= " + email);
		EntityManager em = JPAUtil.getEntityManager();

		try {
			Seller sel = em.find(Seller.class, email);
			if (sel != null) {
				return sel;
			}
			throw new UserNotExistException();
		} catch (UserNotExistException e) {
			throw e;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		} finally {
			em.close();
		}
	}

	public Purchase buySale(String email, Integer saleNum)
			throws SaleNotExistException, UserNotExistException, SaleAlreadyPurchasedException {
		System.out.println(">> DataAccess: buy=> email= " + email + " saleNum= " + saleNum);
		EntityManager em = JPAUtil.getEntityManager();

		try {
			em.getTransaction().begin();
			Seller buyer = em.find(Seller.class, email);
			if (buyer == null) {
				throw new UserNotExistException();
			}

			Sale sale = em.find(Sale.class, saleNum);
			if (sale == null) {
				throw new SaleNotExistException();
			}

			if (sale.isPurchased()) {
				throw new SaleAlreadyPurchasedException();
			}

			List<Seller> SellerWithFavorites = em.createQuery(
					"SELECT DISTINCT s FROM Seller s JOIN s.favorites f " + "WHERE f.saleNumber = :saleNumber",
					Seller.class).setParameter("saleNumber", saleNum).getResultList();

			for (Seller seller : SellerWithFavorites) {
				seller.removeFavorite(sale);
			}
			
			sale.setPurchased(true);
			Purchase pur = new Purchase(buyer, sale, new Date());
			em.persist(pur);
			em.getTransaction().commit();
			return pur;

		} catch (SaleAlreadyPurchasedException e) {
			throw e;
		} catch (SaleNotExistException e) {
			throw e;
		} catch (UserNotExistException e) {
			throw e;
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			em.close();
		}
		return null;
	}

	public List<Purchase> getPurchases(String buyerEmail, String title) {
		System.out.println(">> DataAccess: getPurchases=> from= " + buyerEmail + " title= " + title);
		EntityManager em = JPAUtil.getEntityManager();
		try {
			String text;
			if (title == null || title.isBlank()) {
				text = "%";
			} else {
				text = "%" + title.trim().toLowerCase() + "%";
			}

			TypedQuery<Purchase> query = em.createQuery("SELECT p FROM Purchase p WHERE p.buyer.email = :buyerEmail "
					+ "AND LOWER(p.sale.title) LIKE :title", Purchase.class);

			query.setParameter("buyerEmail", buyerEmail);
			query.setParameter("title", text);
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	public void addFavorite(String email, Integer saleNumber)
			throws UserNotExistException, SaleNotExistException, FavoriteAlreadyExistException, SaleAlreadyPurchasedException {
		System.out.println(">> DataAccess: addFavorite=> from= " + email + " saleNumber= " + saleNumber);
		EntityManager em = JPAUtil.getEntityManager();

		try {
			em.getTransaction().begin();
			Seller seller = em.find(Seller.class, email);
			if (seller == null) {
				throw new UserNotExistException();
			}

			Sale favorite = em.find(Sale.class, saleNumber);
			if (favorite == null) {
				throw new SaleNotExistException();
			}
			
			if (favorite.isPurchased()) {
			    throw new SaleAlreadyPurchasedException();
			}

			if (!seller.addFavorite(favorite)) {
				throw new FavoriteAlreadyExistException();
			}
			em.getTransaction().commit();
		} finally {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			em.close();
		}
	}

	public void removeFavorite(String email, Integer saleNumber)
			throws SaleNotExistException, UserNotExistException, NotInFavoritesException {
		System.out.println(">> DataAccess: removeFavorite=> from= " + email + " saleNumber= " + saleNumber);
		EntityManager em = JPAUtil.getEntityManager();

		try {
			em.getTransaction().begin();
			Seller seller = em.find(Seller.class, email);
			if (seller == null) {
				throw new UserNotExistException();
			}

			Sale favorite = em.find(Sale.class, saleNumber);
			if (favorite == null) {
				throw new SaleNotExistException();
			}

			if (!seller.removeFavorite(favorite)) {
				throw new NotInFavoritesException();
			}
			em.getTransaction().commit();
		} finally {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			em.close();
		}
	}

	public List<Sale> getFavorites(String email) throws UserNotExistException {
		System.out.println(">> DataAccess: getFavorites=> from= " + email);
		EntityManager em = JPAUtil.getEntityManager();

		try {
			Seller seller = em.find(Seller.class, email);
			if (seller == null) {
				throw new UserNotExistException();
			}

			return new ArrayList<Sale>(seller.getFavorites());
		} finally {
			em.close();
		}
	}
	
	public List<Sale> getSalesDate(Date data) {
		System.out.println(">> DataAccess: getProducts=> from= " + data);
		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Sale> query = em.createQuery("SELECT s FROM Sale s WHERE s.pubDate = :parametroa", Sale.class);
			query.setParameter("parametroa", data);
			return query.getResultList();
		} catch (Exception e) {
			e.printStackTrace();
			return new ArrayList<>();
		} finally {
			em.close();
		}
	}
}
