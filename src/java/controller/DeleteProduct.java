
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.Status;
import hibernate.User;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author yonal
 */
@WebServlet(name = "DeleteProduct", urlPatterns = {"/DeleteProduct"})
public class DeleteProduct extends HttpServlet {



    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

            JsonObject result = new JsonObject();
        result.addProperty("status", false);

        try {
            BufferedReader reader = request.getReader();
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            int id = json.get("id").getAsInt();

            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session session = sf.openSession();
            Transaction tr = session.beginTransaction();

            Product product = (Product) session.get(Product.class, id);
            User currentUser = (User) request.getSession().getAttribute("user");

            if (product != null && product.getUser_id().getId() == currentUser.getId()) {

                // Use Criteria API to load "Deleted" status
                Criteria statusCriteria = session.createCriteria(Status.class);
                statusCriteria.add(Restrictions.eq("value", "Deleted"));
                Status deletedStatus = (Status) statusCriteria.uniqueResult();

                if (deletedStatus != null) {
                    product.setStatus_id(deletedStatus);
                    session.update(product);
                    tr.commit();
                    result.addProperty("status", true);
                } else {
                    result.addProperty("message", "Deleted status not found in database.");
                }

            } else {
                result.addProperty("message", "Product not found or access denied.");
            }

            session.close();

        } catch (Exception e) {
            result.addProperty("message", "Error: " + e.getMessage());
        }

        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(result));
    }
//        
//          JsonObject result = new JsonObject();
//        result.addProperty("status", false);
//
//        try {
//            BufferedReader reader = request.getReader();
//            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
//            int id = json.get("id").getAsInt();
//
//            SessionFactory sf = HibernateUtil.getSessionFactory();
//            Session session = sf.openSession();
//            Transaction tr = session.beginTransaction();
//
//            Product product =(Product) session.get(Product.class, id);
//            User currentUser = (User) request.getSession().getAttribute("user");
//
//            if (product == null) {
//                result.addProperty("message", "Product not found.");
//            } else if (currentUser == null) {
//                result.addProperty("message", "User not authenticated.");
//            } else if (product.getUser_id() == null) {
//                result.addProperty("message", "Product owner info missing.");
//            } else if (product.getUser_id().getId() != currentUser.getId()) {
//                result.addProperty("message", "You do not have permission to delete this product.");
//            } else {
//                Status deletedStatus =(Status) session.get(Status.class, 3); // Make sure '3' exists!
//                if (deletedStatus == null) {
//                    result.addProperty("message", "Deleted status not found in database.");
//                } else {
//                    product.setStatus_id(deletedStatus);
//                    session.update(product);
//                    tr.commit();
//                    result.addProperty("status", true);
//                    result.addProperty("message", "Product deleted successfully.");
//                }
//            }
//
//            session.close();
//
//        } catch (Exception e) {
//            e.printStackTrace(); // Important to debug errors
//            result.addProperty("message", "Error: " + e.getMessage());
//        }
//
//        response.setContentType("application/json");
//        response.getWriter().write(new Gson().toJson(result));
//    }
//        
//         JsonObject result = new JsonObject();
//        result.addProperty("status", false);
//
//        try {
//            BufferedReader reader = request.getReader();
//            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
//            int id = json.get("id").getAsInt();
//
//            SessionFactory sf = HibernateUtil.getSessionFactory();
//            Session session = sf.openSession();
//            Transaction tr = session.beginTransaction();
//
//            Product product =(Product) session.get(Product.class, id);
//            User currentUser = (User) request.getSession().getAttribute("user");
//
//            if (product != null && product.getUser_id().getId() == currentUser.getId()) {
//                // Soft delete: set status to 'Deleted' (id = 3)
//                Status deletedStatus =(Status) session.get(Status.class, 3);
//                product.setStatus_id(deletedStatus);
//                session.update(product);
//                tr.commit();
//                result.addProperty("status", true);
//            } else {
//                result.addProperty("message", "Product not found or access denied.");
//            }
//
//            session.close();
//        } catch (Exception e) {
//            result.addProperty("message", "Error: " + e.getMessage());
//        }
//
//        response.setContentType("application/json");
//        response.getWriter().write(new Gson().toJson(result));
//    }
//        JsonObject responseObject = new JsonObject();
//        responseObject.addProperty("status", false);
//        Gson gson = new Gson();
//
//        int productId = Integer.parseInt(request.getParameter("productId"));
//
//        SessionFactory sf = HibernateUtil.getSessionFactory();
//        Session session = sf.openSession();
//        org.hibernate.Transaction tx = session.beginTransaction();
//
//        try {
//            User currentUser = (User) request.getSession().getAttribute("user");
//            if (currentUser == null) {
//                responseObject.addProperty("message", "Please sign in first!");
//            } else {
//                Product product =(Product) session.get(Product.class, productId);
//                if (product != null && product.getUser_id().getId() == currentUser.getId()) {
//
//                    // Option 1: Soft delete (change status)
//                    Status deletedStatus =(Status) session.get(Status.class, 3); // assuming 3 = Deleted
//                    product.setStatus_id(deletedStatus);
//                    session.update(product);
//
//                    // Option 2: Hard delete
//                    // session.delete(product);
//
//                    tx.commit();
//                    responseObject.addProperty("status", true);
//                    responseObject.addProperty("message", "Product deleted successfully");
//                } else {
//                    responseObject.addProperty("message", "Product not found or access denied.");
//                }
//            }
//        } catch (Exception e) {
//            if (tx != null) tx.rollback();
//            e.printStackTrace();
//            responseObject.addProperty("message", "Error deleting product.");
//        } finally {
//            session.close();
//        }
//
//        response.setContentType("application/json");
//        response.getWriter().write(gson.toJson(responseObject));
//    }
}
