package ru.job4j.dream.servlet;

import org.apache.commons.fileupload2.core.DiskFileItem;
import org.apache.commons.fileupload2.core.DiskFileItemFactory;
import org.apache.commons.fileupload2.core.FileUploadException;
import org.apache.commons.fileupload2.jakarta.servlet6.JakartaServletFileUpload;
import ru.job4j.dream.model.Photo;
import ru.job4j.dream.store.PsqlStore;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * ru.job4j.dream.servlet
 *
 * @author romanvohmin
 * @since 01.08.2020
 */
public class UploadServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String redirect = "";
        if (req.getAttribute("photoId") == null) {
            List<String> images = new ArrayList<>();
            for (File name : new File("images").listFiles()) {
                images.add(name.getName());
            }
            req.setAttribute("images", images);
            redirect = "/upload.jsp";
        } else {
            redirect = "/candidate/edit.jsp";
        }
        RequestDispatcher dispatcher = req.getRequestDispatcher(redirect);
        dispatcher.forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Photo photo = null;
        ServletContext servletContext = this.getServletConfig().getServletContext();
        File repository = (File) servletContext.getAttribute("jakarta.servlet.context.tempdir");
        DiskFileItemFactory.Builder factoryBuilder = DiskFileItemFactory.builder();
        if (repository != null) {
            factoryBuilder.setPath(repository.toPath());
        }
        DiskFileItemFactory factory = factoryBuilder.get();
        JakartaServletFileUpload<DiskFileItem, DiskFileItemFactory> upload = new JakartaServletFileUpload<>(factory);
        try {
            List<DiskFileItem> items = upload.parseRequest(req);
            File folder = new File("images");
            if (!folder.exists()) {
                folder.mkdir();
            }
            for (DiskFileItem item : items) {
                photo = PsqlStore.instOf().savePhoto(new Photo(0, item.getName()));
                if (!item.isFormField()) {
                    File file = new File(folder + File.separator + item.getName());
                    try (FileOutputStream out = new FileOutputStream(file)) {
                        out.write(item.getInputStream().readAllBytes());
                    }
                }
            }
        } catch (FileUploadException e) {
            e.printStackTrace();
        }
        if (photo != null) {
            req.setAttribute("photoId", String.valueOf(photo.getId()));
        }
        doGet(req, resp);
    }
}