/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.OrderItems;
import hibernate.Product;
import hibernate.User;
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
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author yonal
 */
@WebServlet(name = "ClientViewOrders", urlPatterns = {"/ClientViewOrders"})
public class ClientViewOrders extends HttpServlet {

@Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        
        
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
                Criteria criteria = session.createCriteria(OrderItems.class, "oi")
                        .createAlias("orders", "o")
                        .add(Restrictions.eq("o.user", currentUser))
                        .addOrder(Order.desc("oi.id"));

                List<OrderItems> orderItems = criteria.list();

                JsonArray jsonOrders = new JsonArray();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm a");

                for (OrderItems item : orderItems) {
                    JsonObject obj = new JsonObject();
                    obj.addProperty("orderId", item.getOrders().getId());
                    obj.addProperty("productTitle", item.getProduct().getTitle());
                    obj.addProperty("qty", item.getQty());
                    obj.addProperty("price", item.getProduct().getPrice());
                    obj.addProperty("deliveryType", item.getDeliveryTypes() != null ? item.getDeliveryTypes().getName() : "");
                    obj.addProperty("status", item.getOrderStatus() != null ? item.getOrderStatus().getValue() : "");
                    obj.addProperty("createdAt", sdf.format(item.getOrders().getCreatedAt()));
                    jsonOrders.add(obj);
                }

                responseObject.add("orders", jsonOrders);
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
        
    }
//        JsonObject jsonResponse = new JsonObject();
//        jsonResponse.addProperty("status", false);
//
//        SessionFactory sf = HibernateUtil.getSessionFactory();
//        Session session = sf.openSession();
//
//        try {
//            User user = (User) request.getSession().getAttribute("user");
//            if (user == null) {
//                jsonResponse.addProperty("message", "User not logged in.");
//                response.getWriter().write(new Gson().toJson(jsonResponse));
//                return;
//            }
//
//            Criteria ordersCriteria = session.createCriteria(OrderItems.class)
//                .createAlias("orders", "o")
//                .add(Restrictions.eq("o.user", user))
//                .addOrder(Order.desc("id"));
//
//            List<OrderItems> orderItemsList = ordersCriteria.list();
//            JsonArray ordersArray = new JsonArray();
//
//            for (OrderItems item : orderItemsList) {
//                JsonObject orderJson = new JsonObject();
//                Product product = item.getProduct();
//
//                orderJson.addProperty("orderItemId", item.getId());
//                orderJson.addProperty("orderId", item.getOrders().getId());
//                orderJson.addProperty("productTitle", product.getTitle());
//                orderJson.addProperty("qty", item.getQty());
//                orderJson.addProperty("price", product.getPrice());
//                orderJson.addProperty("deliveryType", item.getDeliveryTypes().getName());
//                orderJson.addProperty("orderStatus", item.getOrderStatus().getValue());
//                orderJson.addProperty("orderedAt", item.getOrders().getCreatedAt().toString());
//
//                ordersArray.add(orderJson);
//            }
//
//            jsonResponse.add("orders", ordersArray);
//            jsonResponse.addProperty("status", true);
//
//        } catch (Exception e) {
//            jsonResponse.addProperty("message", "Error: " + e.getMessage());
//        } finally {
//            session.close();
//        }
//
//        response.setContentType("application/json");
//        response.getWriter().write(new Gson().toJson(jsonResponse));
//    }


