package ua.volyn.vcolnuft;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.opencsv.CSVWriter;
import kong.unirest.core.HttpResponse;
import kong.unirest.core.Unirest;
import ua.volyn.vcolnuft.models.*;

import java.io.FileWriter;
import java.util.*;

public class HttpDemoClient {

    private static final ObjectMapper mapper = new ObjectMapper();
    private static List<Product> lastFetched = new ArrayList<>();

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Fake Store API Client ===");
            System.out.println("1) GET list of products");
            System.out.println("2) GET product by ID");
            System.out.println("3) CREATE product (POST)");
            System.out.println("4) UPDATE product (PUT)");
            System.out.println("5) DELETE product");
            System.out.println("6) Export last products as CSV");
            System.out.println("0) Exit");
            System.out.print("Select option: ");

            String option = sc.nextLine();

            switch (option) {
                case "1" -> getAllProducts();
                case "2" -> getProductById(sc);
                case "3" -> createProduct(sc);
                case "4" -> updateProduct(sc);
                case "5" -> deleteProduct(sc);
                case "6" -> exportCsv(sc);
                case "0" -> { System.out.println("Bye!"); return; }
                default -> System.out.println("Wrong option!");
            }
        }
    }

    // ================================
    // GET LIST
    // ================================
    private static void getAllProducts() {
        try {
            HttpResponse<String> response = Unirest
                    .get("https://fakestoreapi.com/products")
                    .asString();

            List<Product> products = mapper.readValue(
                    response.getBody(),
                    new TypeReference<List<Product>>() {}
            );

            lastFetched = products;

            System.out.println("Products:");
            for (Product p : products) {
                System.out.println(p);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================================
    // GET BY ID
    // ================================
    private static void getProductById(Scanner sc) {
        try {
            System.out.print("Enter ID: ");
            int id = Integer.parseInt(sc.nextLine());

            HttpResponse<String> response = Unirest
                    .get("https://fakestoreapi.com/products/" + id)
                    .asString();

            Product product = mapper.readValue(response.getBody(), Product.class);

            System.out.println("Product:");
            System.out.println(product);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================================
    // CREATE PRODUCT (POST)
    // ================================
    private static void createProduct(Scanner sc) {
        try {
            System.out.print("Title: ");
            String title = sc.nextLine();

            System.out.print("Price: ");
            double price = Double.parseDouble(sc.nextLine());

            System.out.print("Description: ");
            String desc = sc.nextLine();

            System.out.print("Category: ");
            String category = sc.nextLine();

            Map<String, Object> body = new HashMap<>();
            body.put("title", title);
            body.put("price", price);
            body.put("description", desc);
            body.put("category", category);

            String jsonBody = mapper.writeValueAsString(body);

            HttpResponse<String> response = Unirest
                    .post("https://fakestoreapi.com/products")
                    .header("Content-Type", "application/json")
                    .body(jsonBody)
                    .asString();

            CreateProductResponse created =
                    mapper.readValue(response.getBody(), CreateProductResponse.class);

            System.out.println("Created product: " + created);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================================
    // UPDATE PRODUCT (PUT)
    // ================================
    private static void updateProduct(Scanner sc) {
        try {
            System.out.print("Enter ID: ");
            int id = Integer.parseInt(sc.nextLine());

            System.out.print("New title: ");
            String title = sc.nextLine();

            System.out.print("New price: ");
            double price = Double.parseDouble(sc.nextLine());

            System.out.print("New description: ");
            String desc = sc.nextLine();

            System.out.print("New category: ");
            String category = sc.nextLine();

            Map<String, Object> body = new HashMap<>();
            body.put("title", title);
            body.put("price", price);
            body.put("description", desc);
            body.put("category", category);

            String jsonBody = mapper.writeValueAsString(body);

            HttpResponse<String> resp = Unirest
                    .put("https://fakestoreapi.com/products/" + id)
                    .header("Content-Type", "application/json")
                    .body(jsonBody)
                    .asString();

            System.out.println("UPDATE response:");
            System.out.println(resp.getBody());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================================
    // DELETE
    // ================================
    private static void deleteProduct(Scanner sc) {
        try {
            System.out.print("Enter ID: ");
            int id = Integer.parseInt(sc.nextLine());

            HttpResponse<String> resp = Unirest
                    .delete("https://fakestoreapi.com/products/" + id)
                    .asString();

            System.out.println("DELETE status: " + resp.getStatus());
            System.out.println("Response: " + resp.getBody());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================================
    // EXPORT CSV
    // ================================
    private static void exportCsv(Scanner sc) {
        try {
            if (lastFetched.isEmpty()) {
                System.out.println("You must GET products first.");
                return;
            }

            System.out.print("Output CSV filename: ");
            String fileName = sc.nextLine();

            CSVWriter writer = new CSVWriter(new FileWriter(fileName));
            writer.writeNext(new String[]{"id", "title", "price", "category", "rate", "count"});

            for (Product p : lastFetched) {
                String rate = p.rating != null ? String.valueOf(p.rating.rate) : "";
                String count = p.rating != null ? String.valueOf(p.rating.count) : "";

                writer.writeNext(new String[]{
                        String.valueOf(p.id),
                        p.title,
                        String.valueOf(p.price),
                        p.category,
                        rate,
                        count
                });
            }

            writer.close();
            System.out.println("CSV saved: " + fileName);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
