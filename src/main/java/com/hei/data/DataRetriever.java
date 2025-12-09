package com.hei.data;

import com.hei.db.DBConnection;
import com.hei.model.Category;
import com.hei.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.Instant;

public class DataRetriever {
    public List<Category> getAllCategories() {
        String sql = "SELECT id, name FROM categories ORDER BY id";
        List<Category> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn .createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Category(rs.getInt("id"), rs.getString("name")));
            }

        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Product> getProductList(int page, int size) {
        int offset = (page - 1) * size;

        String sql = """
                SELECT p.id, p.name, p.price, p.creation_datetime,
                       c.id AS cid, c.name AS cname
                FROM products p
                     LEFT JOIN categories c ON p.category_id = c.id
                ORDER BY p.id
                LIMIT ? OFFSET ?
                """;
        List<Product> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, size);
            ps.setInt(2, offset);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Category cat = new Category(rs.getInt("cid"), rs.getString("cname"));
                Product p = new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getTimestamp("creation_datetime").toInstant(),
                        cat
                );
                list.add(p);
            }

        } catch (SQLException e) { e.printStackTrace(); }

        return list;
    }

    public List<Product> getProductsByCriteria(
            String productName, String categoryName,
            Instant creationMin, Instant creationMax) {

        StringBuilder sb = new StringBuilder("""
                SELECT p.id, p.name, p.price, p.creation_datetime,
                       c.id AS cid, c.name AS cname
                FROM products p
                LEFT JOIN categories c ON p.category_id = c.id
                """);

        List<Object> params = new ArrayList<>();
        boolean where = false;

        if (productName != null && !productName.isBlank()) {
            sb.append(" WHERE p.name ILIKE ?");
            params.add("%" + productName + "%");
            where = true;
        }

        if (categoryName != null && !categoryName.isBlank()) {
            sb.append(where ? " AND" : " WHERE");
            sb.append(" c.name ILIKE ?");
            params.add("%" + categoryName + "%");
            where = true;
        }

        if (creationMin != null) {
            sb.append(where ? " AND" : " WHERE");
            sb.append(" p.creation_datetime >= ?");
            params.add(Timestamp.from(creationMin));
            where = true;
        }

        if (creationMax != null) {
            sb.append(where ? " AND" : " WHERE");
            sb.append(" p.creation_datetime <= ?");
            params.add(Timestamp.from(creationMax));
        }

        sb.append(" ORDER BY p.id");

        List<Product> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Category cat = new Category(rs.getInt("cid"), rs.getString("cname"));
                Product p = new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getTimestamp("creation_datetime").toInstant(),
                        cat
                );
                list.add(p);
            }

        } catch (SQLException e) { e.printStackTrace(); }

        return list;
    }
}
