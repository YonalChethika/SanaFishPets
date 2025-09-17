package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.Variety;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author yonal
 */
@WebServlet(name = "LoadSingleProduct", urlPatterns = {"/LoadSingleProduct"})
public class LoadSingleProduct extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        String productId = request.getParameter("id");
        if (Util.isInteger(productId)) {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();
            try {

                Product product = (Product) s.get(Product.class, Integer.valueOf(productId));
                if (product.getStatus_id().getValue().equals("Active")) {
                    product.getUser_id().setEmail(null);
                    product.getUser_id().setPassword(null);
                    product.getUser_id().setVerification(null);
                    product.getUser_id().setId(-1);
                    product.getUser_id().setCreated_at(null);

                  //  similer product-data
                    Criteria c1 = s.createCriteria(Variety.class);
                    c1.add(Restrictions.eq("category", product.getVariety_id().getCategory()));
                    List<Variety> varietyList = c1.list();

                    Criteria c2 = s.createCriteria(Product.class);
                    c2.add(Restrictions.in("variety_id", varietyList));
                    c2.add(Restrictions.ne("id", product.getId()));
                    c2.setMaxResults(6);
                    List<Product> productList = c2.list();
                    
                    for (Product pr : productList) {
                        pr.getUser_id().setEmail(null);
                        pr.getUser_id().setPassword(null);
                        pr.getUser_id().setVerification(null);
                        pr.getUser_id().setId(-1);
                        pr.getUser_id().setCreated_at(null);
                    }
                    //similer product-data

                    responseObject.add("product", gson.toJsonTree(product));
                  responseObject.add("productList", gson.toJsonTree(productList));
                    responseObject.addProperty("status", true);
                } else {
                    responseObject.addProperty("message", "Product Not Found!");
                }
            } catch (Exception e) {
                responseObject.addProperty("message", "Product Not Found!");
            }
        }

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
    }

}
