package ua.volyn.vcolnuft.models;

public class CreateProductResponse {
    public int id;
    public String title;
    public double price;
    public String description;
    public String category;
    public String image;

    @Override
    public String toString() {
        return "CreateProductResponse{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", price=" + price +
                '}';
    }
}
