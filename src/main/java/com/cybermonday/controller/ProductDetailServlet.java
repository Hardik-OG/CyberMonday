package com.cybermonday.controller;

import com.cybermonday.model.Product;
import com.cybermonday.service.CatalogService;
import com.cybermonday.service.ValidationException;
import com.cybermonday.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/product")
public class ProductDetailServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(ProductDetailServlet.class.getName());
    private final CatalogService catalogService = new CatalogService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        populateNavState(request);
        Integer productId = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        if (productId == null) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        try {
            Product product = catalogService.getProductById(productId);
            if (product == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                request.setAttribute("errorMessage", "Product #" + productId + " was not found.");
                request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
                return;
            }

            recordRecentlyViewed(request.getSession(true), product.getId());
            List<Product> relatedProducts = catalogService.getRelatedProducts(product, 4);

            request.setAttribute("product", product);
            request.setAttribute("relatedProducts", relatedProducts);
            request.getRequestDispatcher("/WEB-INF/views/product-detail.jsp").forward(request, response);
        } catch (ValidationException e) {
            response.sendRedirect(request.getContextPath() + "/products");
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to load product details for id=" + productId, e);
            request.setAttribute("relatedProducts", Collections.emptyList());
            request.setAttribute("errorMessage", "Unable to load product details: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
        }
    }

    private void recordRecentlyViewed(HttpSession session, int productId) {
        List<Integer> recent = new ArrayList<>();
        Object existing = session.getAttribute(ProductServlet.RECENTLY_VIEWED_KEY);
        if (existing instanceof List<?> list) {
            for (Object item : list) {
                if (item instanceof Integer id && id != productId) {
                    recent.add(id);
                }
            }
        }
        recent.add(0, productId);
        if (recent.size() > 6) {
            recent = new ArrayList<>(recent.subList(0, 6));
        }
        session.setAttribute(ProductServlet.RECENTLY_VIEWED_KEY, recent);
    }
}
