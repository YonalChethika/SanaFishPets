
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Category;
import hibernate.HibernateUtil;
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

/**
 *
 * @author yonal
 */
@WebServlet(name = "Test1", urlPatterns = {"/Testd"})
public class Test1 extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
   
        System.out.println("working well");
        
//         JsonObject responseObject = new JsonObject();
//         responseObject.addProperty("status", false);
        
//        SessionFactory sf = HibernateUtil.getSessionFactory();
//        Session s = sf.openSession();
        
//        Criteria c1 = s.createCriteria(Category.class);
//        List<Category> categoryList = c1.list();
//        
//        for (Category category : categoryList) {
//            System.out.println(category.getId());
//            System.out.println(category.getName());
//        }
//        
//        s.close();
        
        Gson gson = new Gson();
        
       
//        responseObject.add("categoryList", gson.toJsonTree(categoryList));
//        
//         responseObject.addProperty("status", true);
        
        response.setContentType("application/json");
//        response.getWriter().write(gson.toJson(responseObject));

response.getWriter().write(gson.toJson("{name:'ssss'}")); 
    }

  
}
