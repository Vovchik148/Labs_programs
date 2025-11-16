package ua.volyn.vcolnuft.models;

import java.util.List;

public class ProductListResponse {
    public List<Product> products;

    public ProductListResponse(List<Product> list) {
        this.products = list;
    }
}
