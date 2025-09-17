
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.DeliveryTypes;
import hibernate.HibernateUtil;
import hibernate.OrderItems;
import hibernate.OrderStatus;
import hibernate.Orders;
import hibernate.Product;
import hibernate.User;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Order;

/**
 *
 * @author yonal
 */
@WebServlet(name = "UpdateOrderStatus", urlPatterns = {"/UpdateOrderStatus"})
public class UpdateOrderStatus extends HttpServlet {

   
        
          private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }

        JsonObject json = gson.fromJson(sb.toString(), JsonObject.class);
        int orderItemId = json.get("orderItemId").getAsInt();
        int statusId = json.get("statusId").getAsInt();

        JsonObject result = new JsonObject();
        result.addProperty("status", false);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session session = sf.openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            OrderItems orderItem =(OrderItems) session.get(OrderItems.class, orderItemId);
            OrderStatus newStatus =(OrderStatus) session.get(OrderStatus.class, statusId);

            if (orderItem == null || newStatus == null) {
                result.addProperty("message", "Invalid order item or status");
            } else {
                orderItem.setOrderStatus(newStatus);
                session.update(orderItem);
                tx.commit();
                result.addProperty("status", true);
                result.addProperty("message", "Order status updated successfully");
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            result.addProperty("message", "Failed to update status: " + e.getMessage());
        } finally {
            session.close();
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(result));
    }
}
        
//           StringBuilder sb = new StringBuilder();
//        try (BufferedReader reader = request.getReader()) {
//            String line;
//            while ((line = reader.readLine()) != null) sb.append(line);
//        }
//
//        Gson gson = new Gson();
//        JsonObject jsonRequest = gson.fromJson(sb.toString(), JsonObject.class);
//
//        JsonObject jsonResponse = new JsonObject();
//        jsonResponse.addProperty("status", false);
//
//        try {
//            int orderItemId = jsonRequest.get("orderItemId").getAsInt();
//            int statusId = jsonRequest.get("statusId").getAsInt();
//
//            SessionFactory sf = HibernateUtil.getSessionFactory();
//            Session session = sf.openSession();
//            Transaction tx = session.beginTransaction();
//
//            OrderItems orderItem =(OrderItems) session.get(OrderItems.class, orderItemId);
//            if (orderItem == null) {
//                jsonResponse.addProperty("message", "Order item not found.");
//            } else {
//                OrderStatus newStatus =(OrderStatus) session.get(OrderStatus.class, statusId);
//                if (newStatus == null) {
//                    jsonResponse.addProperty("message", "Invalid status.");
//                } else {
//                    orderItem.setOrderStatus(newStatus);
//                    session.update(orderItem);
//                    tx.commit();
//
//                    jsonResponse.addProperty("status", true);
//                    jsonResponse.addProperty("message", "Order status updated successfully.");
//                }
//            }
//            session.close();
//        } catch (Exception e) {
//            jsonResponse.addProperty("message", "Error: " + e.getMessage());
//        }
//
//        response.setContentType("application/json");
//        response.getWriter().write(gson.toJson(jsonResponse));
//    }
//}
        
        
//         JsonObject jsonResponse = new JsonObject();
//        jsonResponse.addProperty("status", false);
//
//        String orderItemIdStr = request.getParameter("orderItemId");
//        String statusIdStr = request.getParameter("statusId");
//
//        if (orderItemIdStr == null || statusIdStr == null) {
//            jsonResponse.addProperty("message", "Missing parameters.");
//        } else {
//            try {
//                int orderItemId = Integer.parseInt(orderItemIdStr);
//                int statusId = Integer.parseInt(statusIdStr);
//
//                SessionFactory sf = HibernateUtil.getSessionFactory();
//                Session session = sf.openSession();
//                Transaction tx = session.beginTransaction();
//
//                OrderItems orderItem =(OrderItems) session.get(OrderItems.class, orderItemId);
//                if (orderItem == null) {
//                    jsonResponse.addProperty("message", "Order item not found.");
//                } else {
//                    OrderStatus newStatus =(OrderStatus) session.get(OrderStatus.class, statusId);
//                    if (newStatus == null) {
//                        jsonResponse.addProperty("message", "Invalid status.");
//                    } else {
//                        orderItem.setOrderStatus(newStatus);
//                        session.update(orderItem);
//                        tx.commit();
//
//                        jsonResponse.addProperty("status", true);
//                        jsonResponse.addProperty("message", "Order status updated successfully.");
//                    }
//                }
//                session.close();
//
//            } catch (NumberFormatException e) {
//                jsonResponse.addProperty("message", "Invalid parameter format.");
//            } catch (Exception e) {
//                jsonResponse.addProperty("message", "Error updating order status: " + e.getMessage());
//            }
//        }
//
//        response.setContentType("application/json");
//        response.getWriter().write(new Gson().toJson(jsonResponse));
//    }
//}





//        JsonObject responseObject = new JsonObject();
//        JsonArray ordersArray = new JsonArray();
//
//        SessionFactory sf = HibernateUtil.getSessionFactory();
//        Session session = sf.openSession();
//
//        Criteria criteria = session.createCriteria(OrderItems.class);
//        criteria.addOrder(Order.desc("id"));
//        List<OrderItems> orderItemsList = criteria.list();
//
//        for (OrderItems item : orderItemsList) {
//            JsonObject obj = new JsonObject();
//
//            Product product = item.getProduct();
//            Orders order = item.getOrders();
//            User user = order.getUser();
//            OrderStatus status = item.getOrderStatus();
//            DeliveryTypes delivery = item.getDeliveryTypes();
//
//            obj.addProperty("orderItemId", item.getId());
//            obj.addProperty("productTitle", product.getTitle());
//            obj.addProperty("productId", product.getId());
//            obj.addProperty("qty", item.getQty());
//            obj.addProperty("rating", item.getRating());
//            obj.addProperty("status", status.getValue());
//            obj.addProperty("statusId", status.getId());
//            obj.addProperty("deliveryType", delivery.getName());
//            obj.addProperty("deliveryPrice", delivery.getPrice());
//            obj.addProperty("orderId", order.getId());
//            obj.addProperty("userEmail", user.getEmail());
//            obj.addProperty("orderedDate", order.getCreatedAt().toString());
//
//            ordersArray.add(obj);
//        }
//
//        responseObject.add("orders", ordersArray);
//        responseObject.addProperty("status", true);
//
//        response.setContentType("application/json");
//        response.getWriter().write(new Gson().toJson(responseObject));
//        session.close();
//    }
//}
