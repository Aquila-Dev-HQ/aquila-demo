package dev.aquilacms.example.blog;

/**
 * Example code only. Delete when a real blog module exists.
 *
 * <p>A plain Java enum: the CMS turns an enum field into a select box. It is stored by name (see the
 * {@code @Enumerated(STRING)} on BlogPost), and its labels come from messages.properties ({@code Category.NEWS}).
 */
public enum Category {
    NEWS,
    DEV
}
