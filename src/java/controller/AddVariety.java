
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Category;
import hibernate.HibernateUtil;
import hibernate.Variety;
import java.io.BufferedReader;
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
@WebServlet(name = "AddVariety", urlPatterns = {"/AddVariety"})
public class AddVariety extends HttpServlet {

    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        
          StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }

        Gson gson = new Gson();
        JsonObject json = gson.fromJson(sb.toString(), JsonObject.class);

        // Expecting JSON like: { "categoryId": 1, "name": "Some Variety" }
        int categoryId = json.get("categoryId").getAsInt();
        String name = json.get("name").getAsString().trim();

        JsonObject result = new JsonObject();
        result.addProperty("status", false);

        if (name.isEmpty()) {
            result.addProperty("message", "Variety name cannot be empty");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session session = sf.openSession();

            try {
                session.beginTransaction();

                // Load category by ID (assuming Category entity exists)
                Category category = (Category) session.get(Category.class, categoryId);
                if (category == null) {
                    result.addProperty("message", "Category not found");
                } else {
                    Variety variety = new Variety();
                    variety.setCategory(category);
                    variety.setName(name);
                    session.save(variety);
                    session.getTransaction().commit();
                    result.addProperty("status", true);
                }
            } catch (Exception e) {
                if (session.getTransaction() != null) session.getTransaction().rollback();
                result.addProperty("message", "Failed to add variety: " + e.getMessage());
            } finally {
                session.close();
            }
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(result));
    }
    }
//        String varietyName = request.getParameter("name");
//        String categoryIdStr = request.getParameter("categoryId");
//
//        response.setContentType("application/json");
//        PrintWriter out = response.getWriter();
//
//        if (varietyName == null || varietyName.trim().isEmpty() || categoryIdStr == null) {
//            out.print("{\"status\":false, \"message\":\"Variety name and category are required.\"}");
//            return;
//        }
//
//        int categoryId;
//        try {
//            categoryId = Integer.parseInt(categoryIdStr);
//        } catch (NumberFormatException e) {
//            out.print("{\"status\":false, \"message\":\"Invalid category ID.\"}");
//            return;
//        }
//
//        Transaction transaction = null;
//
//        SessionFactory sf = HibernateUtil.getSessionFactory();
//        Session session = sf.openSession();
//
//        try {
//            Category category =(Category) session.get(Category.class, categoryId);
//            if (category == null) {
//                out.print("{\"status\":false, \"message\":\"Category not found.\"}");
//                return;
//            }
//
//            Variety variety = new Variety();
//            variety.setName(varietyName.trim());
//            variety.setCategory(category);
//
//            transaction = session.beginTransaction();
//            session.save(variety);
//            transaction.commit();
//
//            out.print("{\"status\":true, \"message\":\"Variety added successfully.\"}");
//        } catch (Exception e) {
//            if (transaction != null) transaction.rollback();
//            e.printStackTrace();
//            out.print("{\"status\":false, \"message\":\"Error adding variety.\"}");
//        } finally {
//            session.close();
//        }
//    }


