
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.OrderItems;
import hibernate.OrderStatus;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.FetchMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Order;

/**
 *
 * @author yonal
 */
@WebServlet(name = "AdminLoadOrders", urlPatterns = {"/AdminLoadOrders"})
public class AdminLoadOrders extends HttpServlet {

   
 @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

       JsonObject responseObject = new JsonObject();
        Gson gson = new Gson();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session session = sf.openSession();

        try {
            Criteria criteria = session.createCriteria(OrderItems.class);
            criteria.setFetchMode("orders", FetchMode.JOIN);
            criteria.setFetchMode("orders.user", FetchMode.JOIN);
            criteria.setFetchMode("product", FetchMode.JOIN);
            criteria.setFetchMode("deliveryTypes", FetchMode.JOIN);
            criteria.setFetchMode("orderStatus", FetchMode.JOIN);
            criteria.addOrder(Order.desc("id"));

            List<OrderItems> orderItems = criteria.list();
            responseObject.add("orderItems", gson.toJsonTree(orderItems));

            // Load available order statuses for dropdown
            List<OrderStatus> statuses = session.createCriteria(OrderStatus.class).list();
            responseObject.add("statuses", gson.toJsonTree(statuses));

            responseObject.addProperty("status", true);

        } catch (Exception e) {
            e.printStackTrace();
            responseObject.addProperty("status", false);
            responseObject.addProperty("message", "Error loading order data: " + e.getMessage());
        } finally {
            session.close();
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
    }
}    

//        JsonObject responseObject = new JsonObject();
//        responseObject.addProperty("status", false);
//
//        Gson gson = new Gson();
//
//        SessionFactory sf = HibernateUtil.getSessionFactory();
//        Session s = sf.openSession();
//
//        // Load order items with necessary joins
//        Criteria c1 = s.createCriteria(OrderItems.class);
//        c1.setFetchMode("orders", FetchMode.JOIN);
//        c1.setFetchMode("product", FetchMode.JOIN);
//        c1.setFetchMode("deliveryTypes", FetchMode.JOIN);
//        c1.setFetchMode("orderStatus", FetchMode.JOIN);
//        c1.addOrder(Order.desc("id"));
//
//        List<OrderItems> orderItemsList = c1.list();
//
//        for (OrderItems item : orderItemsList) {
//    if (item.getProduct() != null) {
//        // Clear references that might cause recursion or unnecessary data
//        item.getProduct().setUser_id(null);  // Assuming your Product has this method
//        item.getProduct().setStatus_id(null); // Assuming your Product has this method
//    }
//
//    if (item.getOrders() != null && item.getOrders().getUser() != null) {
//        // No user_type_id in your User entity, so skip this line
//        // But you can nullify other fields if needed to reduce JSON size
//    }
//
//    if (item.getOrders() != null && item.getOrders().getAddress() != null) {
//        item.getOrders().getAddress().setUser(null);
//    }
//}
//
//        responseObject.add("orderItemsList", gson.toJsonTree(orderItemsList));
//        responseObject.addProperty("status", true);
//
//        String toJson = gson.toJson(responseObject);
//        response.setContentType("application/json");
//        response.getWriter().write(toJson);
//        s.close();
//    }
//}
