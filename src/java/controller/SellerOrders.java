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
import hibernate.User;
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
@WebServlet(name = "SellerOrders", urlPatterns = {"/SellerOrders"})
public class SellerOrders extends HttpServlet {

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
                responseObject.addProperty("message", "Please login first.");
            } else {
                Criteria criteria = session.createCriteria(OrderItems.class, "oi");
                criteria.createAlias("product", "p");
                criteria.createAlias("orders", "o");
                criteria.createAlias("o.user", "clientUser");
                criteria.createAlias("deliveryTypes", "dt");
                criteria.createAlias("orderStatus", "os");

                // Filter order items where the product belongs to the logged-in seller
                criteria.add(Restrictions.eq("p.user_id", currentUser));
                criteria.addOrder(Order.desc("oi.id"));

                List<OrderItems> orderItemsList = criteria.list();

                JsonArray ordersArray = new JsonArray();

                for (OrderItems oi : orderItemsList) {
                    JsonObject orderJson = new JsonObject();

                    orderJson.addProperty("orderId", oi.getOrders().getId());

                    // Combine client's first and last name
                    String clientName = oi.getOrders().getUser().getFirst_name() + " " + oi.getOrders().getUser().getLast_name();
                    orderJson.addProperty("clientName", clientName);

                    orderJson.addProperty("productTitle", oi.getProduct().getTitle());
                    orderJson.addProperty("quantity", oi.getQty());

                    if (oi.getDeliveryTypes() != null) {
                        orderJson.addProperty("deliveryType", oi.getDeliveryTypes().getName());
                    } else {
                        orderJson.addProperty("deliveryType", "N/A");
                    }

                    if (oi.getOrderStatus() != null) {
                        orderJson.addProperty("status", oi.getOrderStatus().getValue());
                    } else {
                        orderJson.addProperty("status", "N/A");
                    }

                    ordersArray.add(orderJson);
                }

                responseObject.add("orders", ordersArray);
                responseObject.addProperty("status", true);
            }

        } catch (Exception e) {
            e.printStackTrace();
            responseObject.addProperty("message", "Something went wrong.");
        } finally {
            session.close();
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
    }

}
