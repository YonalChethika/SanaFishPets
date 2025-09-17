/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.Status;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 *
 * @author yonal
 */
@WebServlet(name = "UpdateProductStatus", urlPatterns = {"/UpdateProductStatus"})
public class UpdateProductStatus extends HttpServlet {

  @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
       
      response.setContentType("application/json");
    PrintWriter out = response.getWriter();
    JsonObject json = new JsonObject();

    try {
        int productId = Integer.parseInt(request.getParameter("id"));
        int statusId = Integer.parseInt(request.getParameter("status")); // e.g., 1 or 2

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session session = sf.openSession();
        Transaction tx = session.beginTransaction();

        Product product = (Product) session.get(Product.class, productId);
        Status newStatus = (Status) session.get(Status.class, statusId); // Fetch the status entity

        if (product != null && newStatus != null) {
            product.setStatus_id(newStatus); // Set status entity, not boolean
            session.update(product);
            tx.commit();

            json.addProperty("status", true);
            json.addProperty("message", "Product status updated.");
        } else {
            json.addProperty("status", false);
            json.addProperty("message", "Product or status not found.");
        }

        session.close();

    } catch (Exception e) {
        e.printStackTrace();
        json.addProperty("status", false);
        json.addProperty("message", "Error updating product status.");
    }

    out.print(json.toString());
    out.flush();
}
}