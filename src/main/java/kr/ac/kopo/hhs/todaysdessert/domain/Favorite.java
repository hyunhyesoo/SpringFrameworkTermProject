package kr.ac.kopo.hhs.todaysdessert.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "favorite")
public class Favorite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "favorite_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "dessert_id", nullable = false)
    private Dessert dessert;

    @Column(name = "is_selected", nullable = false)
    private Integer isSelected = 1; // 1: 선택, 0: 해제

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Favorite() {}

    public Favorite(Member member, Dessert dessert, Integer isSelected) {
        this.member = member;
        this.dessert = dessert;
        this.isSelected = isSelected;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Member getMember() { return member; }
    public void setMember(Member member) { this.member = member; }

    public Dessert getDessert() { return dessert; }
    public void setDessert(Dessert dessert) { this.dessert = dessert; }

    public Integer getIsSelected() { return isSelected; }
    public void setIsSelected(Integer isSelected) {
        this.isSelected = isSelected;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
