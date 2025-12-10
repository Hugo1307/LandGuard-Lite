package io.github.hugo1307.landguard.utils;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * A class representing a paginated list of entities.
 *
 * @param <T> the type of entities in the page
 */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class PageInstance<T> {

    private final List<T> entities;
    private final int page;
    private final int size;

    /**
     * Create a new Page object with the given entities and size.
     *
     * @param entities the list of entities to be paginated
     * @param size     the number of entities per page
     * @return a new Page object
     */
    public static <T> PageInstance<T> create(List<T> entities, int size) {
        return new PageInstance<>(entities, 0, size);
    }

    /**
     * Create a new Page object with the given entities and size.
     *
     * @param entities the list of entities to be paginated
     * @param page     the current page number
     * @param size     the number of entities per page
     * @return a new Page object
     */
    public static <T> PageInstance<T> create(List<T> entities, int page, int size) {
        return new PageInstance<>(entities, page, size);
    }

    /**
     * Get the next page of the current page.
     *
     * @return a new Page object representing the next page
     */
    public PageInstance<T> getNextPage() {
        if (page >= getMaxPage() - 1) {
            return this;
        }
        return new PageInstance<>(entities, page + 1, size);
    }

    /**
     * Get the previous page of the current page.
     *
     * @return a new Page object representing the previous page
     */
    public PageInstance<T> getPreviousPage() {
        if (page <= 0) {
            return this;
        }
        return new PageInstance<>(entities, page - 1, size);
    }

    /**
     * Get the maximum number of pages based on the size of the entities list.
     *
     * @return the maximum number of pages
     */
    public int getMaxPage() {
        return (int) Math.ceil((double) entities.size() / size);
    }

    /**
     * Get the entities in the current page.
     *
     * @return a list of entities in the current page
     */
    public List<T> getEntities() {
        int start = page * size;
        int end = Math.min(start + size, entities.size());

        // if the start index is greater than the size of the list, return an empty list
        if (start >= entities.size()) {
            return List.of();
        }
        return entities.subList(start, end);
    }

}
