package com.cybermonday.controller;

import com.cybermonday.model.Category;
import com.cybermonday.model.Product;
import com.cybermonday.service.CatalogService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/products")
public class ProductServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(ProductServlet.class.getName());
    public static final String RECENTLY_VIEWED_KEY = "CYBERMONDAY_RECENT_PRODUCTS";

    private final CatalogService catalogService = new CatalogService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        populateNavState(request);
        String sortBy = request.getParameter("sort");
        request.setAttribute("activeSort", sortBy != null ? sortBy : "featured");

        List<Product> products = Collections.emptyList();
        try {
            products = catalogService.getAllProducts(sortBy);
            request.setAttribute("products", products);
            request.setAttribute("featuredDeals", catalogService.getFeaturedDeals(products, 3));

            HttpSession session = request.getSession(false);
            if (session != null) {
                Object rawRecent = session.getAttribute(RECENTLY_VIEWED_KEY);
                if (rawRecent instanceof List<?> list) {
                    @SuppressWarnings("unchecked")
                    List<Integer> recentIds = (List<Integer>) list;
                    request.setAttribute("recentlyViewed", catalogService.resolveRecentlyViewed(recentIds, products, 4));
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to load products catalog", e);
            request.setAttribute("products", Collections.emptyList());
            request.setAttribute("featuredDeals", Collections.emptyList());
            request.setAttribute("errorMessage", "Database connection notice: " + e.getMessage());
        }

        try {
            List<Category> categories = catalogService.getAllCategories();
            request.setAttribute("categories", categories);
        } catch (Exception e) {
            LOGGER.log(Level.FINE, "Failed to load categories; falling back to defaults", e);
            request.setAttribute("categories", Collections.emptyList());
        }

        request.getRequestDispatcher("/products.jsp").forward(request, response);
    }
}
