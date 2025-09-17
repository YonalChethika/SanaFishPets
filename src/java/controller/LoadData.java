package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Category;
import hibernate.Color;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.Quality;
import hibernate.Status;
import hibernate.Storage;
import hibernate.Variety;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author yonal
 */
@WebServlet(name = "LoadData", urlPatterns = {"/LoadData"})
public class LoadData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

     JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        
        Gson gson = new Gson();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        //get category
        Criteria c1 = s.createCriteria(Category.class);
        List<Category> categoryList = c1.list();
        //get category

        //get Variety
        Criteria c2 = s.createCriteria(Variety.class);
        List<Variety> varietyList = c2.list();
        //get Variety

        //get quality
        Criteria c3 = s.createCriteria(Quality.class);
        List<Quality> qualityList = c3.list();
        //get quality

        //get color
        Criteria c4 = s.createCriteria(Color.class);
        List<Color> colorList = c4.list();
        //get color

        //get storage 
        Criteria c5 = s.createCriteria(Storage.class);
        List<Storage> storageList = c5.list();

        //get storage 
        
        
        //load product data
        Status status = (Status) s.get(Status.class, 2);
        Criteria c6 = s.createCriteria(Product.class);
        c6.addOrder(Order.desc("id"));
        c6.add(Restrictions.eq("status_id", status));
        responseObject.addProperty("allProductCount", c6.list().size());
        c6.setFirstResult(0);
        c6.setMaxResults(6);
        
        List<Product> productList = c6.list();
        for (Product product : productList) {
            product.setUser_id(null);
        }
        
         //load product data


        responseObject.add("categoryList", gson.toJsonTree(categoryList));
        responseObject.add("varietyList", gson.toJsonTree(varietyList));
        responseObject.add("qualityList", gson.toJsonTree(qualityList));
        responseObject.add("colorList", gson.toJsonTree(colorList));
        responseObject.add("storageList", gson.toJsonTree(storageList));
         responseObject.add("productList", gson.toJsonTree(productList));
      
          

        responseObject.addProperty("status", true);

        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
        s.close();
    }

}
