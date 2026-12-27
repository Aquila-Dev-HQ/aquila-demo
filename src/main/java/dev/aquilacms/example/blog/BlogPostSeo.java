package dev.aquilacms.example.blog;

import dev.aquilacms.cms.content.CmsField;
import dev.aquilacms.core.Extends;
import dev.aquilacms.core.Model;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;

/**
 * Example code only. Delete when a real blog module exists.
 *
 * <p>An extension of {@link BlogPost}: a side table sharing the post's id, adding fields without touching the post
 * class. The CMS shows its fields in the post's form and in the public API.
 */
@Entity
@Table(name = "blog_post_seo")
@Extends(BlogPost.class)
public class BlogPostSeo extends Model {

    // @MapsId says "my id is the id of the post in target". The join column is named "id" because Model's id column
    // is "id" and, under @MapsId, they are one column (without it Hibernate would name it blog_post_id).
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "id")
    private BlogPost target;

    @CmsField
    @Size(max = 160)
    private String metaDescription;

    public BlogPost getTarget() { return target; }
    public void setTarget(BlogPost target) { this.target = target; }

    public String getMetaDescription() { return metaDescription; }
    public void setMetaDescription(String metaDescription) { this.metaDescription = metaDescription; }
}
