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
import java.io.PrintWriter;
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
@WebServlet(name = "SearchProducts", urlPatterns = {"/SearchProducts"})
public class SearchProducts extends HttpServlet {
    
private static final int MAX_VALUE = 6;
private static final int ACTIVE_ID = 2;
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        JsonObject requestJsonObject = gson.fromJson(request.getReader(), JsonObject.class);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        Criteria c1 = s.createCriteria(Product.class);

        if (requestJsonObject.has("categoryName")) {
            String categoryName = requestJsonObject.get("categoryName").getAsString();

            Criteria c2 = s.createCriteria(Category.class);
            c2.add(Restrictions.eq("name", categoryName));
            Category category = (Category) c2.uniqueResult();

            Criteria c3 = s.createCriteria(Variety.class);
            c3.add(Restrictions.eq("category", category));
            List<Variety> varietyList = c3.list();

            c1.add(Restrictions.in("variety_id", varietyList));

        }

        if (requestJsonObject.has("qualityName")) {
            //quality
            String qualityValue = requestJsonObject.get("qualityName").getAsString();

            Criteria c4 = s.createCriteria(Quality.class);
            c4.add(Restrictions.eq("value", qualityValue));
            Quality quality = (Quality) c4.uniqueResult();

            c1.add(Restrictions.eq("quality_id", quality));
            //quality end
        }

        if (requestJsonObject.has("colorName")) {
            //color
            String colorName = requestJsonObject.get("colorName").getAsString();

            Criteria c5 = s.createCriteria(Color.class);
            c5.add(Restrictions.eq("value", colorName));
            Color color = (Color) c5.uniqueResult();

            c1.add(Restrictions.eq("color_id", color));
            //color end
        }
        if (requestJsonObject.has("storageValue")) {
            //storage
            String storageValue = requestJsonObject.get("storageValue").getAsString();

            Criteria c6 = s.createCriteria(Storage.class);
            c6.add(Restrictions.eq("value", storageValue));
            Storage storage = (Storage) c6.uniqueResult();

            c1.add(Restrictions.eq("storage_id", storage));
            //storage end

        }

        if (requestJsonObject.has("priceStart") && requestJsonObject.has("priceEnd")) {
            double priceStart = requestJsonObject.get("priceStart").getAsDouble();
            double priceEnd = requestJsonObject.get("priceEnd").getAsDouble();
            
            c1.add(Restrictions.ge("price", priceStart));
            c1.add(Restrictions.le("price", priceEnd));
        }
        
        if(requestJsonObject.has("sortValue")){
         String sortValue = requestJsonObject.get("sortValue").getAsString();
         if(sortValue.equals("Sort by Latest")){
             c1.addOrder(Order.desc("id"));
         }else if(sortValue.equals("Sort by Oldest")){ 
             c1.addOrder(Order.asc("id"));
         }else if(sortValue.equals("Sort by Name")){  
             c1.addOrder(Order.asc("title"));
         }else if(sortValue.equals("Sort by Price")){  
             c1.addOrder(Order.desc("price"));
         }
            
        }
        
        responseObject.addProperty("allProductCount", c1.list().size());
        
        if(requestJsonObject.has("firsrResult")){
            int firsrResult = requestJsonObject.get("firsrResult").getAsInt();
            c1.setFirstResult(firsrResult);
            c1.setMaxResults(SearchProducts.MAX_VALUE);
        }
        
        
//        Status status =(Status)s.get(Status.class, SearchProducts.ACTIVE_ID);
//        c1.add(Restrictions.eq("status", status));
        List<Product> productList = c1.list();
        for (Product product : productList) {
            product.setUser_id(null);
        }

        s.close();

        responseObject.add("productList", gson.toJsonTree(productList));
        responseObject.addProperty("status", true);
        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
    }

}
