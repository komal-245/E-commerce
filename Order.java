package com.shop.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private double total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at")
    private Date createdAt = new Date();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderItem> items = new ArrayList<>();

    public enum Status { PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED }

    // ---- Constructors ----

    public Order() {}

    public Order(User user, double total) {
        this.user  = user;
        this.total = total;
    }

    // ---- Getters & Setters ----

    public int getId()                  { return id; }
    public void setId(int id)           { this.id = id; }

    public User getUser()               { return user; }
    public void setUser(User user)      { this.user = user; }

    public double getTotal()                { return total; }
    public void setTotal(double total)      { this.total = total; }

    public Status getStatus()               { return status; }
    public void setStatus(Status status)    { this.status = status; }

    public Date getCreatedAt()                  { return createdAt; }
    public void setCreatedAt(Date createdAt)    { this.createdAt = createdAt; }

    public List<OrderItem> getItems()               { return items; }
    public void setItems(List<OrderItem> items)     { this.items = items; }
}
