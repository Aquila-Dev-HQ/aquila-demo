package dev.aquilacms.example.pages;

import dev.aquilacms.cms.content.PublicationStatus;
import dev.aquilacms.example.blog.BlogPost;
import dev.aquilacms.page.AbstractPage;
import dev.aquilacms.page.template.AquilaPageController;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

/**
 * Gives a page's template the three newest published posts, as {@code latestPosts}. It runs for every page whose
 * template has "Latest Posts Data" chosen as its controller; {@code templates/pages/content.html} lists the posts in
 * its footer.
 *
 * <p>{@code @Component} makes it a bean, so Spring finds it and calls the constructor with what it asks for
 * (constructor injection). The {@link EntityManager} is JPA's own object for querying and saving entities.
 */
@Component
public class LatestPostsData extends AquilaPageController {

    private final EntityManager em;

    public LatestPostsData(EntityManager em) {
        this.em = em;
    }

    @Override
    public void prepare(AbstractPage page, Model model) {
        // The view reads only the title and slug. For a lazy relation, such as the author, it would be too late: the
        // view is drawn after the transaction. Load one here, with "join fetch p.author".
        model.addAttribute("latestPosts", em.createQuery("select p from BlogPost p"
                        + " where p.publication.status = :published and p.softDeletion.deletedAt is null"
                        + " order by p.publication.publishedAt desc, p.id desc", BlogPost.class)
                .setParameter("published", PublicationStatus.PUBLISHED)
                .setMaxResults(3)
                .getResultList());
    }
}
