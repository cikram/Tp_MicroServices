package ma.livreat.catalogue.model;

public class Restaurant {

    private Long id;
    private String name;
    private String city;
    private String cuisine;

    public Restaurant(Long id, String name, String city, String cuisine) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.cuisine = cuisine;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public String getCity() { return city; }
    public String getCuisine() { return cuisine; }
}