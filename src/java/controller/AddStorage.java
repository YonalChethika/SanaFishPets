
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Storage;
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

/**
 *
 * @author yonal
 */
@WebServlet(name = "AddStorage", urlPatterns = {"/AddStorage"})
public class AddStorage extends HttpServlet {

   @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }

        Gson gson = new Gson();
        JsonObject json = gson.fromJson(sb.toString(), JsonObject.class);
        String value = json.get("value").getAsString().trim();

        JsonObject result = new JsonObject();
        result.addProperty("status", false);

        if (value.isEmpty()) {
            result.addProperty("message", "Storage option cannot be empty");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session session = sf.openSession();
            try {
                session.beginTransaction();
                Storage storage = new Storage();
                storage.setValue(value);
                session.save(storage);
                session.getTransaction().commit();
                result.addProperty("status", true);
            } catch (Exception e) {
                result.addProperty("message", "Failed to add storage: " + e.getMessage());
            } finally {
                session.close();
            }
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(result));
    }

}
