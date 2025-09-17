
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import hibernate.Category;
import hibernate.HibernateUtil;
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
@WebServlet(name = "DeleteCategory", urlPatterns = {"/DeleteCategory"})
public class DeleteCategory extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        JsonObject result = new JsonObject();
        result.addProperty("status", false);

        try {
            BufferedReader reader = request.getReader();
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            int id = json.get("id").getAsInt();

            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session session = sf.openSession();
            Transaction tr = session.beginTransaction();

            Category category =(Category) session.get(Category.class, id);
            if (category != null) {
                session.delete(category);
                tr.commit();
                result.addProperty("status", true);
            } else {
                result.addProperty("message", "Category not found.");
            }

            session.close();

        } catch (Exception e) {
            result.addProperty("message", "Error: " + e.getMessage());
        }

        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(result));
    }
}



//    @Override
//    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
//        JsonObject result = new JsonObject();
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
//            Category category = (Category)session.get(Category.class, id);
//            if (category != null) {
//                session.delete(category);
//                tr.commit();
//                result.addProperty("status", true);
//            } else {
//                result.addProperty("message", "Category not found.");
//            }
//
//            session.close();
//
//        } catch (Exception e) {
//            result.addProperty("message", "Error: " + e.getMessage());
//        }
//
//        response.setContentType("application/json");
//        response.getWriter().write(new Gson().toJson(result));
//    }
//}