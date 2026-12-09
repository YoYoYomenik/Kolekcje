package model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "contact_request")
public class ContactRequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "laptop_id", nullable = false)
    private Laptop laptop;

    @Column(nullable = false, length = 320)
    private String contact;

    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt;

    protected ContactRequestEntity() {
        // Konstruktor wymagany przez JPA.
    }

    public ContactRequestEntity(Branch branch, Laptop laptop, String contact) {
        this.branch = branch;
        this.laptop = laptop;
        this.contact = contact == null ? "" : contact.trim();
        this.requestedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Branch getBranch() {
        return branch;
    }

    public Laptop getLaptop() {
        return laptop;
    }

    public String getContact() {
        return contact;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }
}