package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Category;
import hibernate.City;
import hibernate.Color;
import hibernate.HibernateUtil;
import hibernate.Quality;
import hibernate.Storage;
import hibernate.Variety;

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

@WebServlet(name = "AdminDashboardData", urlPatterns = {"/AdminDashboardData"})
public class AdminDashboardData extends HttpServlet {

    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        
            JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);


        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        //get category
        Criteria c1 = s.createCriteria(Category.class);
        List<Category> categoryList = c1.list();
        //get category

        //get Variety
        Criteria c2 = s.createCriteria(Variety.class);
        List<Variety> varietyList = c2.list();
        //get Variety

        //get quality
        Criteria c3 = s.createCriteria(Quality.class);
        List<Quality> qualityList = c3.list();
        //get quality

        //get color
        Criteria c4 = s.createCriteria(Color.class);
        List<Color> colorList = c4.list();
        //get color

        //get storage 
        Criteria c5 = s.createCriteria(Storage.class);
        List<Storage> storageList = c5.list();

         Criteria c6 = s.createCriteria(City.class);
        List<City> cityList = c6.list();
        //get storage 
        
         s.close();
        
        Gson gson = new Gson();

        responseObject.add("categoryList", gson.toJsonTree(categoryList));
        responseObject.add("varietyList", gson.toJsonTree(varietyList));
        responseObject.add("qualityList", gson.toJsonTree(qualityList));
        responseObject.add("colorList", gson.toJsonTree(colorList));
        responseObject.add("storageList", gson.toJsonTree(storageList));
        responseObject.add("cityList", gson.toJsonTree(cityList));
        
          responseObject.addProperty("status", true);

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));

    }
}
