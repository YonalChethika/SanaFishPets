
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.Status;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author yonal
 */
@WebServlet(name = "ClientSellingProduct", urlPatterns = {"/ClientSellingProduct"})
public class ClientSellingProduct extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        Gson gson = new Gson();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session session = sf.openSession();

        try {
            User currentUser = (User) request.getSession().getAttribute("user");

            if (currentUser == null) {
                responseObject.addProperty("message", "Please sign in!");
            } else {
                Status activeStatus =(Status) session.get(Status.class, 2); // assuming 2 = active
                Criteria criteria = session.createCriteria(Product.class);
                criteria.add(Restrictions.eq("user_id", currentUser));
                criteria.add(Restrictions.eq("status_id", activeStatus));
                criteria.addOrder(Order.desc("id"));

                List<Product> productList = criteria.list();

                // Prevent circular reference (e.g. user, status objects)
                for (Product p : productList) {
                    p.setUser_id(null);
                    p.setStatus_id(null);
                }

                responseObject.add("productList", gson.toJsonTree(productList));
                responseObject.addProperty("status", true);
            }
        } catch (Exception e) {
            responseObject.addProperty("message", "Something went wrong!");
            e.printStackTrace();
        } finally {
            session.close();
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
    }
//        JsonObject jsonResponse = new JsonObject();
//        jsonResponse.addProperty("status", false);
//
//        HttpSession httpSession = request.getSession(false);
//        if (httpSession == null || httpSession.getAttribute("user") == null) {
//            jsonResponse.addProperty("message", "Please login first!");
//        } else {
//            User user = (User) httpSession.getAttribute("user");
//
//            SessionFactory sf = HibernateUtil.getSessionFactory();
//            Session s = sf.openSession();
//
//            Criteria criteria = s.createCriteria(Product.class);
//            criteria.add(Restrictions.eq("user_id", user));
//            List<Product> productList = criteria.list();
//
//            JsonArray productArray = new JsonArray();
//            for (Product p : productList) {
//                JsonObject pObj = new JsonObject();
//                pObj.addProperty("id", p.getId());
//                pObj.addProperty("title", p.getTitle());
//                pObj.addProperty("price", p.getPrice());
//                pObj.addProperty("qty", p.getQty());
//                pObj.addProperty("date", p.getCreated_at().toString());
//                productArray.add(pObj);
//            }
//
//            s.close();
//
//            jsonResponse.add("products", productArray);
//            jsonResponse.addProperty("status", true);
//        }
//
//        response.setContentType("application/json");
//        response.getWriter().write(new Gson().toJson(jsonResponse));
//    }

}
