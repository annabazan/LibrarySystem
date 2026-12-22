package pl.library.repository;

/**
 * Query Object: search criteria for the catalogue as a plain object.
 * Empty fields mean "no restriction". BookSpecifications turns it into SQL.
 */
public record CatalogQuery(
        String title,
        String author,
        Integer yearFrom,
        Integer yearTo,
        boolean availableOnly) {

    public static CatalogQuery all() {
        return new CatalogQuery(null, null, null, null, false);
    }
}