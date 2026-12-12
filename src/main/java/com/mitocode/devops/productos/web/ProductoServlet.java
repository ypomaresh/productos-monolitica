package com.mitocode.devops.productos.web;

import com.mitocode.devops.productos.model.Producto;
import com.mitocode.devops.productos.service.ProductoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet(name = "ProductoServlet", urlPatterns = {"/productos"})
public class ProductoServlet extends HttpServlet {

    private final transient ProductoService productoService = new ProductoService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Producto> productos = productoService.listarTodos();
        req.setAttribute("productos", productos);
        req.getRequestDispatcher("/index.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String nombre = req.getParameter("nombre");
        String categoria = req.getParameter("categoria");
        String precioParam = req.getParameter("precio");
        String stockParam = req.getParameter("stock");

        BigDecimal precio = precioParam != null && !precioParam.isBlank()
                ? new BigDecimal(precioParam)
                : BigDecimal.ZERO;
        int stock = stockParam != null && !stockParam.isBlank()
                ? Integer.parseInt(stockParam)
                : 0;

        productoService.crear(new Producto(null, nombre, categoria, precio, stock));
        resp.sendRedirect(req.getContextPath() + "/productos");
    }
}
