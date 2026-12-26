package pl.library.web;

import java.io.Serializable;
import java.util.UUID;

/**
 * Server Session State: choices made so far in the borrowing wizard.
 * Kept in the HTTP session. Stores only ids, never entities, so the data cannot go stale.
 */
public class BorrowingWizardState implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long readerId;
    private Long copyId;
    private String lockOwner;

    public void chooseReader(Long readerId) {
        this.readerId = readerId;
    }

    public void chooseCopy(Long copyId) {
        this.copyId = copyId;
    }

    public void forgetCopy() {
        this.copyId = null;
    }

    public void reset() {
        this.readerId = null;
        this.copyId = null;
    }

    /** Identifies this wizard as the owner of copy locks. */
    public String getLockOwner() {
        if (lockOwner == null) {
            lockOwner = UUID.randomUUID().toString();
        }
        return lockOwner;
    }
    
    public Long getReaderId() {
        return readerId;
    }

    public Long getCopyId() {
        return copyId;
    }
}