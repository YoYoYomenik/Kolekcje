package model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "branch_rating")
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int score;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @Column(name = "rated_at", nullable = false)
    private LocalDateTime ratedAt;

    @Column(nullable = false, length = 1000)
    private String comment = "";

    protected Rating() {
        // Konstruktor wymagany przez JPA.
    }

    public Rating(int score, Branch branch, LocalDateTime ratedAt, String comment) {
        if (score < 0 || score > 5) {
            throw new IllegalArgumentException("Ocena musi być w zakresie 0–5.");
        }
        if (branch == null) {
            throw new IllegalArgumentException("Ocena musi dotyczyć oddziału.");
        }

        this.score = score;
        this.branch = branch;
        this.ratedAt = ratedAt == null ? LocalDateTime.now() : ratedAt;
        this.comment = comment == null ? "" : comment.trim();
    }

    public Long getId() {
        return id;
    }

    public int getScore() {
        return score;
    }

    public Branch getBranch() {
        return branch;
    }

    public LocalDateTime getRatedAt() {
        return ratedAt;
    }

    public String getComment() {
        return comment;
    }
}