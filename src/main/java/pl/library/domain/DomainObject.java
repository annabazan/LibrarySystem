package pl.library.domain;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import org.hibernate.Hibernate;

/**
 * 
 * Layer Supertype for all entities.
 * Provides Identity Field (id) and Optimistic Offline Lock (version).
 * 
 */
@MappedSuperclass 
public abstract class DomainObject {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Version 
    private Long version;

    public Long getId(){
        return id;
    }

    public Long getVersion(){
        return version;
    }

    public boolean isNew(){
        return id == null;
    }

    /**
     * Entities are equal when they are of the same class and have the same id.
     * Transient entities (id == null) are equal only to themselves.
     * Hibernate.getClass() unwraps lazy-loading proxies.
     */
    @Override 
    public final boolean equals(Object o){
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        DomainObject other = (DomainObject) o;
        return id != null && id.equals(other.getId());
    }
    
    /**Constant per class, so the hash does not change when id is assigned on persist. */

    @Override
    public final int hashCode(){
        return Hibernate.getClass(this).hashCode();
    }
}
