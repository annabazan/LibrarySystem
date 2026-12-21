package pl.library.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import java.util.Objects;

/** Single issue of a magazine. */
@Entity
public class Magazine extends CatalogItem {

    @Column(nullable = false, length = 9)
    private String issn;

    @Column(name = "issue_number", nullable = false)
    private int issueNumber;

    /** Required by JPA. */
    protected Magazine() {
    }

    public Magazine(String title, String issn, int issueNumber, Integer publicationYear) {
        super(title, publicationYear);
        this.issn = Objects.requireNonNull(issn, "issn must not be null");
        this.issueNumber = issueNumber;
    }

    public String getIssn() {
        return issn;
    }

    public int getIssueNumber() {
        return issueNumber;
    }
}