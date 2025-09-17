package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Category;
import hibernate.HibernateUtil;
import java.io.BufferedReader;
import java.io.IOException;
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

import org.hibernate.criterion.Restrictions;

@WebServlet(name = "AddCategory", urlPatterns = {"/AddCategory"})
public class AddCategory extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }
        Gson gson = new Gson();
        JsonObject jsonObject = gson.fromJson(sb.toString(), JsonObject.class);
        String name = jsonObject.get("name").getAsString().trim();

        JsonObject responseJson = new JsonObject();
        responseJson.addProperty("status", false);

        if (name.isEmpty()) {
            responseJson.addProperty("message", "Category name cannot be empty");
        } else {
             SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();
            try {
                s.beginTransaction();
                Category category = new Category();
                category.setName(name);
                s.save(category);
                s.getTransaction().commit();
                responseJson.addProperty("status", true);
            } catch (Exception e) {
                responseJson.addProperty("message", "Failed to add category: " + e.getMessage());
            }
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseJson));
    }
}
//@WebServlet(name = "AddCategory", urlPatterns = {"/AddCategory"})
//public class AddCategory extends HttpServlet {
//
//    @Override
//    protected void doPost(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//
//        String categoryName = request.getParameter("categoryName");
//        JsonObject json = new JsonObject();
//        json.addProperty("status", false);
//
//        if (categoryName == null || categoryName.trim().isEmpty()) {
//            json.addProperty("message", "Category name is required");
//        } else {
//            SessionFactory sf = HibernateUtil.getSessionFactory();
//            Session s = sf.openSession();
//            Transaction t = null;
//
//            try {
//                t = s.beginTransaction();
//
//                // Check if category already exists
//                Criteria c = s.createCriteria(Category.class);
//                c.add(Restrictions.eq("name", categoryName.trim()));
//                List<Category> existing = c.list();
//
//                if (!existing.isEmpty()) {
//                    json.addProperty("message", "Category already exists");
//                } else {
//                    // Save new category
//                    Category category = new Category();
//                    category.setName(categoryName.trim());
//                    s.save(category);
//                    t.commit();
//
//                    json.addProperty("status", true);
//                    json.addProperty("message", "Category added successfully");
//                }
//            } catch (Exception e) {
//                if (t != null) t.rollback();
//                json.addProperty("message", "Error: " + e.getMessage());
//            } finally {
//                s.close();
//            }
//        }
//
//        response.setContentType("application/json");
//        response.getWriter().write(json.toString());
//    }
//}
//package controller;
//
//import com.google.gson.Gson;
//import com.google.gson.JsonObject;
//import hibernate.Category;
//import hibernate.HibernateUtil;
//import java.io.IOException;
//import java.util.List;
//import javax.servlet.ServletException;
//import javax.servlet.annotation.MultipartConfig;
//import javax.servlet.annotation.WebServlet;
//import javax.servlet.http.HttpServlet;
//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;
//import org.hibernate.Criteria;
//import org.hibernate.Session;
//import org.hibernate.SessionFactory;
//import org.hibernate.Transaction;
//import org.hibernate.criterion.Restrictions;
//
//@WebServlet(name = "AddCategory", urlPatterns = {"/AddCategory"})
//public class AddCategory extends HttpServlet {
//    protected void doPost(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//
//        String name = request.getParameter("name");
//        JsonObject json = new JsonObject();
//        json.addProperty("status", false);
//
//        if (name == null || name.trim().isEmpty()) {
//            json.addProperty("message", "Name is required");
//        } else {
//            Session session = HibernateUtil.getSessionFactory().openSession();
//            try {
//                session.beginTransaction();
//
//                // Check for duplicate
//               Criteria c = session.createCriteria(Category.class);
//                c.add(Restrictions.eq("name", name.trim()));
//                List<Category> existing = c.list();
//
//                if (!existing.isEmpty()) {
//                    json.addProperty("message", "Category already exists.");
//                } else {
//                    Category category = new Category();
//                    category.setName(name.trim());
//                    session.save(category);
//                    session.getTransaction().commit();
//                    json.addProperty("status", true);
//                }
//            } catch (Exception e) {
//                json.addProperty("message", "Error: " + e.getMessage());
//            } finally {
//                session.close();
//            }
//        }
//
//        response.setContentType("application/json");
//        response.getWriter().write(new Gson().toJson(json));
//    }
//}

//@WebServlet(name = "AddCategory", urlPatterns = {"/AddCategory"})
//public class AddCategory extends HttpServlet {
//
//    @Override
//    protected void doPost(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//
//         String name = request.getParameter("name");
//        JsonObject result = new JsonObject();
//        result.addProperty("status", false);
//
//        if (name == null || name.trim().isEmpty()) {
//            result.addProperty("message", "Category name is required.");
//        } else {
//            Session session = HibernateUtil.getSessionFactory().openSession();
//
//            try {
//                // check for duplicates
//                Criteria criteria = session.createCriteria(Category.class);
//                criteria.add(Restrictions.eq("name", name.trim()));
//                Category existing = (Category) criteria.uniqueResult();
//
//                if (existing != null) {
//                    result.addProperty("message", "Category already exists.");
//                } else {
//                    Category category = new Category();
//                    category.setName(name.trim());
//                    session.beginTransaction();
//                    session.save(category);
//                    session.getTransaction().commit();
//
//                    result.addProperty("status", true);
//                }
//            } catch (Exception e) {
//                result.addProperty("message", "Error: " + e.getMessage());
//            } finally {
//                session.close();
//            }
//        }
//
//        response.setContentType("application/json");
//        response.getWriter().write(new Gson().toJson(result));
//    }
//        JsonObject responseObject = new JsonObject();
//        responseObject.addProperty("status", false);
//
//        String name = request.getParameter("name");
//
//        // Simple validation
//        if (name == null || name.trim().isEmpty()) {
//            responseObject.addProperty("message", "Category name is required");
//        } else {
//            SessionFactory sf = HibernateUtil.getSessionFactory();
//            Session session = sf.openSession();
//            Transaction tx = null;
//            try {
//                tx = session.beginTransaction();
//
//                // Check if category with the same name exists (optional)
//                // You can add code here if needed
//
//                Category category = new Category();
//                category.setName(name.trim());
//
//                session.save(category);
//                tx.commit();
//
//                responseObject.addProperty("status", true);
//                responseObject.addProperty("message", "Category added successfully");
//            } catch (Exception e) {
//                if (tx != null) tx.rollback();
//                responseObject.addProperty("message", "Error saving category: " + e.getMessage());
//            } finally {
//                session.close();
//            }
//        }
//
//        response.setContentType("application/json");
//        response.getWriter().write(new Gson().toJson(responseObject));
//    }

