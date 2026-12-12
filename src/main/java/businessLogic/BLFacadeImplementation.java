package businessLogic;

import java.io.File;
import java.util.Date;
import java.util.List;

import dataAccess.HibernateDataAccess;
import domain.Purchase;
import domain.Sale;
import domain.Seller;
import exceptions.FavoriteAlreadyExistException;
import exceptions.FileNotUploadedException;
import exceptions.MustBeLaterThanTodayException;
import exceptions.NotInFavoritesException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import exceptions.SaleAlreadyPurchasedException;
import exceptions.SaleNotExistException;
import exceptions.UserAlreadyExistException;
import exceptions.UserNotExistException;

import java.awt.image.BufferedImage;
import java.awt.Image;
import javax.imageio.ImageIO;
import java.io.IOException;

/**
 * It implements the business logic as a web service.
 */
public class BLFacadeImplementation implements BLFacade {
	private static final int baseSize = 160;

	private static final String basePath = "src/main/resources/images/";
	HibernateDataAccess dbManager;

	public BLFacadeImplementation() {
		System.out.println("Creating BLFacadeImplementation instance");
		dbManager = new HibernateDataAccess();
	}

	public BLFacadeImplementation(HibernateDataAccess hda) {
		System.out.println("Creating BLFacadeImplementation instance with HibernateDataAccess parameter");
		dbManager = hda;
	}

	/**
	 * {@inheritDoc}
	 */
	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail,
			File file)
			throws ParamNullException, SaleAlreadyExistException, ParamNullException, FileNotUploadedException {
		Sale product = dbManager.createSale(title, description, status, price, pubDate, sellerEmail, file);
		return product;
	};

	/**
	 * {@inheritDoc}
	 */
	public List<Sale> getSales(String desc) {
		List<Sale> rides = dbManager.getSales(desc);
		return rides;
	}

	/**
	 * {@inheritDoc}
	 */
	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		List<Sale> rides = dbManager.getPublishedSales(desc, pubDate);
		return rides;
	}

	/**
	 * {@inheritDoc}
	 */
	public BufferedImage getFile(String fileName) {
		return dbManager.getFile(fileName);
	}

	/**
	 * {@inheritDoc}
	 */
	public void initializeBD() {
		dbManager.initializeDB();
	}

	/**
	 * {@inheritDoc}
	 */
	public Image downloadImage(String imageName) {
		File image = new File(basePath + imageName);
		try {
			return ImageIO.read(image);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}
	
	public Seller register(String email, String name, String password) throws UserAlreadyExistException{
		Seller sel = dbManager.register(email, name, password);
		return sel;
	}

	public Seller login(String email, String password) throws UserNotExistException{
		Seller sel = dbManager.login(email, password);
		return sel;
	}
	
	public Purchase buySale(String email, Integer saleNum) throws SaleNotExistException, UserNotExistException, SaleAlreadyPurchasedException {
		Purchase pur = dbManager.buySale(email, saleNum);
		return pur;
	}
	
	public List<Purchase> getPurchases(String buyerEmail, String title) {
		List<Purchase> rides = dbManager.getPurchases(buyerEmail, title);
		return rides;
	}
	
	public void addFavorite(String email, Integer saleNumber) throws UserNotExistException, SaleNotExistException, FavoriteAlreadyExistException, SaleAlreadyPurchasedException {
		dbManager.addFavorite(email, saleNumber);
	}
	
	public void removeFavorite(String email, Integer saleNumber) throws SaleNotExistException, UserNotExistException, NotInFavoritesException {
		dbManager.removeFavorite(email, saleNumber);
	}
	
	public List<Sale> getFavorites(String email) throws UserNotExistException {
		List<Sale> favorites = dbManager.getFavorites(email);
		return favorites;
	}

	public boolean isInFavorites(String email, Integer saleNumber) throws UserNotExistException {
		List<Sale> favorites = dbManager.getFavorites(email);
		for (Sale exist : favorites ) {
			if (exist.getSaleNumber().equals(saleNumber)) {
				return true;
			}
		}
		return false;		
	}
	
	public List<Sale> getSalesDate(Date data) {
		List<Sale> sales = dbManager.getSalesDate(data);
		return sales;
	}
}
