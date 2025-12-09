package com.hei;

import com.hei.data.DataRetriever;
import com.hei.db.DBConnection;
import com.hei.model.Category;
import com.hei.model.Product;

import java.sql.Connection;
import java.time.Instant;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        DataRetriever dr = new DataRetriever();

        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("Connected to: " + conn.getMetaData().getURL());
        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("=== Categories ===");
        dr.getAllCategories().forEach(System.out::println);

        System.out.println("\n=== Products page 1 ===");
        dr.getProductList(1, 4).forEach(System.out::println);

        System.out.println("\n=== ProductName contains 'Smart' ===");
        dr.getProductsByCriteria("Smart", null, null, null).forEach(System.out::println);

        System.out.println("\n=== Category contains 'Book' ===");
        dr.getProductsByCriteria(null, "Book", null, null).forEach(System.out::println);

        System.out.println("\n=== Date Range 2025 ===");
        dr.getProductsByCriteria(
                null, null,
                Instant.parse("2025-01-01T00:00:00Z"),
                Instant.parse("2025-12-31T23:59:59Z")
        ).forEach(System.out::println);
    }
}
