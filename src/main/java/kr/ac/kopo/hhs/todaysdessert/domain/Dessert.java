package kr.ac.kopo.hhs.todaysdessert.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "dessert")
public class Dessert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dessert_id")
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "image_url")
    private String image;

    @Column(name = "price")
    private int price;

    @Column(name = "calories")
    private int calories;

    @Column(name = "allergy")
    private String allergy;

    @Column(name = "category", nullable = false)
    private String category;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "tags")
    private String tags;

    @Column(name = "like_count")
    private Integer likeCount = 0;

    @Column(name = "view_count")
    private Integer viewCount = 0;

    @Column(name = "last_rank_date")
    private java.time.LocalDate lastRankDate;

    @Column(name = "liked_member_ids", columnDefinition = "TEXT")
    private String likedMemberIds = "";

    public Dessert() {}

    public Dessert(Long id, String name, String image, int price, int calories, String allergy, String category) {
        this.id = id;
        this.name = name;
        this.image = image;
        this.price = price;
        this.calories = calories;
        this.allergy = allergy;
        this.category = category;
        this.description = "달콤하고 부드러운 매력이 돋보이는 오늘의 추천 디저트입니다.";
    }

    public Dessert(Long id, String name, String image, int price, int calories, String allergy, String category, String description) {
        this.id = id;
        this.name = name;
        this.image = image;
        this.price = price;
        this.calories = calories;
        this.allergy = allergy;
        this.category = category;
        this.description = description;
    }

    public Dessert(Long id, String name, String image, int price, int calories, String allergy, String category, String description, String tags) {
        this.id = id;
        this.name = name;
        this.image = image;
        this.price = price;
        this.calories = calories;
        this.allergy = allergy;
        this.category = category;
        this.description = description;
        this.tags = tags;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public String getImageUrl() { return image; }
    public void setImageUrl(String imageUrl) { this.image = imageUrl; }

    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }

    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }

    public String getAllergy() { return allergy; }
    public void setAllergy(String allergy) { this.allergy = allergy; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTags() { return tags != null ? tags : ""; }
    public void setTags(String tags) { this.tags = tags; }

    public int getLikeCount() { return likeCount != null ? likeCount : 0; }
    public void setLikeCount(Integer likeCount) { this.likeCount = likeCount != null ? likeCount : 0; }

    public int getViewCount() { return viewCount != null ? viewCount : 0; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount != null ? viewCount : 0; }

    public java.time.LocalDate getLastRankDate() { return lastRankDate; }
    public void setLastRankDate(java.time.LocalDate lastRankDate) { this.lastRankDate = lastRankDate; }

    public String getLikedMemberIds() { return likedMemberIds != null ? likedMemberIds : ""; }
    public void setLikedMemberIds(String likedMemberIds) { this.likedMemberIds = likedMemberIds; }
}
