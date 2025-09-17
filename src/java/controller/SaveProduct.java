package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Category;
import hibernate.Color;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.Quality;
import hibernate.Status;
import hibernate.Storage;
import hibernate.User;
import hibernate.Variety;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author yonal
 */
@MultipartConfig
@WebServlet(name = "SaveProduct", urlPatterns = {"/SaveProduct"})
public class SaveProduct extends HttpServlet {

    private static final int PENDING_STAUTUS_ID = 1;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String categoryId = request.getParameter("categoryId");
        String varietyId = request.getParameter("varietyId");
        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String storageId = request.getParameter("storageId");
        String colorId = request.getParameter("colorId");
        String qualityId = request.getParameter("qualityId");
        String price = request.getParameter("price");
        String qty = request.getParameter("qty");

        Part part1 = request.getPart("image1");
        Part part2 = request.getPart("image2");
        Part part3 = request.getPart("image3");

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        //validation
//          if (request.getSession().getAttribute("user") == null) {
//                responseObject.addProperty("message", "Please sign in!");
//                
//          }else if(!Util.isInteger(varietyId)){
//               responseObject.addProperty("message", "Invalid Variety!");
//          }
        //validation
        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        if (request.getSession().getAttribute("user") == null) {
            responseObject.addProperty("message", "Please sign in!");
        } else if (!Util.isInteger(categoryId)) {
            responseObject.addProperty("message", "Invalid category!");
        } else if (Integer.parseInt(categoryId) == 0) {
            responseObject.addProperty("message", "Please select a category!");
        } else if (!Util.isInteger(varietyId)) {
            responseObject.addProperty("message", "Invalid variety!");
        } else if (Integer.parseInt(varietyId) == 0) {
            responseObject.addProperty("message", "Please select a variety!");
        } else if (title.isEmpty()) {
            responseObject.addProperty("message", "Product title can not be empty");
        } else if (description.isEmpty()) {
            responseObject.addProperty("message", "Product description can not be empty");
        } else if (!Util.isInteger(storageId)) {
            responseObject.addProperty("message", "Invalid storage");
        } else if (Integer.parseInt(storageId) == 0) {
            responseObject.addProperty("message", "Please select a valid storage");
        } else if (!Util.isInteger(colorId)) {
            responseObject.addProperty("message", "Invalid color");
        } else if (Integer.parseInt(colorId) == 0) {
            responseObject.addProperty("message", "Please select a valid color");
        } else if (!Util.isInteger(qualityId)) {
            responseObject.addProperty("message", "Invalid quality");
        } else if (Integer.parseInt(qualityId) == 0) {
            responseObject.addProperty("message", "Please select a valid quality");
        } else if (!Util.isDouble(price)) {
            responseObject.addProperty("message", "Invalid price");
        } else if (Double.parseDouble(price) <= 0) {
            responseObject.addProperty("message", "Price must be greater than 0");
        } else if (!Util.isInteger(qty)) {
            responseObject.addProperty("message", "Invalid quantity");
        } else if (Integer.parseInt(qty) <= 0) {
            responseObject.addProperty("message", "Quantity must be greater than 0");
        } else if (part1.getSubmittedFileName() == null) {
            responseObject.addProperty("message", "Product image one is required");
        } else if (part2.getSubmittedFileName() == null) {
            responseObject.addProperty("message", "Product image two is required");
        } else if (part3.getSubmittedFileName() == null) {
            responseObject.addProperty("message", "Product image three is required");
        } else {

            Category category = (Category) s.get(Category.class, Integer.valueOf(categoryId));
            if (category == null) {
                responseObject.addProperty("message", "Please select a valid category Name!");
            } else {

                Variety variety = (Variety) s.get(Variety.class, Integer.parseInt(varietyId));
                if (variety == null) {
                    responseObject.addProperty("message", "Please select a valid variety Name!");
                } else {
                    if (variety.getCategory().getId() != category.getId()) {
                        responseObject.addProperty("message", "Please select a suitable variety!");
                    } else {
                        Storage storage = (Storage) s.get(Storage.class, Integer.valueOf(storageId));
                        if (storage == null) {
                            responseObject.addProperty("message", "Please select a valid Storage!");
                        } else {
                            Color color = (Color) s.get(Color.class, Integer.valueOf(colorId));
                            if (color == null) {
                                responseObject.addProperty("message", "Please select a valid Color!");
                            } else {
                                Quality quality = (Quality) s.get(Quality.class, Integer.valueOf(qualityId));
                                if (quality == null) {
                                    responseObject.addProperty("message", "Please select a valid Quality!");
                                } else {

                                    Product p = new Product();
                                    p.setVariety_id(variety);
                                    p.setTitle(title);
                                    p.setDescription(description);
                                    p.setStorage_id(storage);
                                    p.setColor_id(color);
                                    p.setQuality_id(quality);
                                    p.setPrice(Double.parseDouble(price));
                                    p.setQty(Integer.parseInt(qty));

                                    Status status = (Status) s.get(Status.class, SaveProduct.PENDING_STAUTUS_ID);
                                    p.setStatus_id(status);
                                    User user = (User) request.getSession().getAttribute("user");

                                    Criteria c1 = s.createCriteria(User.class);
                                    c1.add(Restrictions.eq("email", user.getEmail()));
                                    User u1 = (User) c1.uniqueResult();
                                    p.setUser_id(u1);
                                    p.setCreated_at(new Date());

                                    int id = (int) s.save(p);
                                    s.beginTransaction().commit();
                                    s.close();

                                    //image uploading
                                    String appPath = getServletContext().getRealPath("");

                                    String newPath = appPath.replace("build" + File.separator + "web", "web" + File.separator + "product-images");

                                    File productFolder = new File(newPath, String.valueOf(id));
                                    productFolder.mkdir();

                                    File file1 = new File(productFolder, "image1.png");
                                    Files.copy(part1.getInputStream(), file1.toPath(), StandardCopyOption.REPLACE_EXISTING);

                                    File file2 = new File(productFolder, "image2.png");
                                    Files.copy(part2.getInputStream(), file2.toPath(), StandardCopyOption.REPLACE_EXISTING);

                                    File file3 = new File(productFolder, "image3.png");
                                    Files.copy(part3.getInputStream(), file3.toPath(), StandardCopyOption.REPLACE_EXISTING);

                                    responseObject.addProperty("status", true);
                                }
                            }
                        }
                    }
                }

            }
        }

        //image uploading
        Gson gson = new Gson();
        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
    }

}
