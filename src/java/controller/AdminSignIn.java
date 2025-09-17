
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Admin;
import hibernate.HibernateUtil;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Criterion;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author yonal
 */
@WebServlet(name = "AdminSignIn", urlPatterns = {"/AdminSignIn"})
public class AdminSignIn extends HttpServlet {

   
   @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
     
        
        
          Gson gson = new Gson();
        JsonObject json = gson.fromJson(request.getReader(), JsonObject.class);

        String email = json.get("email").getAsString();
        String password = json.get("password").getAsString();

        JsonObject responseJson = new JsonObject();
        responseJson.addProperty("status", false);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        Criteria c = s.createCriteria(Admin.class);
        c.add(Restrictions.eq("email", email));
        c.add(Restrictions.eq("password", password)); // In production, compare hashed password

        Admin admin = (Admin) c.uniqueResult();

        if (admin != null) {
            HttpSession session = request.getSession();
            session.setAttribute("admin", admin);
            responseJson.addProperty("status", true);
        } else {
            responseJson.addProperty("message", "Invalid credentials");
        }

        s.close();

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseJson));
    }
}

