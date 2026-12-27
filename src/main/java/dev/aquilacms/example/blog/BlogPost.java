package dev.aquilacms.example.blog;

import dev.aquilacms.cms.content.CmsField;
import dev.aquilacms.cms.content.CmsFieldType;
import dev.aquilacms.cms.content.CmsType;
import dev.aquilacms.cms.content.Publishable;
import dev.aquilacms.cms.content.Publication;
import dev.aquilacms.cms.content.SoftDeletable;
import dev.aquilacms.cms.content.SoftDeletion;
import dev.aquilacms.cms.model.MediaAsset;
import dev.aquilacms.core.Model;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

/**
 * Example code only. Delete when a real blog module exists.
 *
 * <p>What a site author writes: a JPA entity ({@code @Entity}: its objects are stored as rows of a table) plus
 * {@code @CmsType}/{@code @CmsField} saying what the CMS may show. Fields without {@code @CmsField} stay invisible to
 * the CMS. {@code Publishable} and {@code SoftDeletable} switch on drafts and a trash; their columns come from the
 * two embeddables at the bottom. The table is created by V2__blog.sql.
 */
@Entity
@Table(name = "blog_post")
@CmsType(apiId = "blog-post")
public class BlogPost extends Model implements Publishable, SoftDeletable {

    @CmsField(title = true, listed = true, searchable = true)
    @NotBlank
    @Size(max = 200)
    private String title;

    @CmsField(type = CmsFieldType.LONG_TEXT)
    @Size(max = 500)
    private String summary;

    // @Lob = a large-object column (H2 CLOB). This example runs on H2 only; PostgreSQL maps @Lob String differently.
    @CmsField(type = CmsFieldType.RICH_TEXT)
    @Lob
    private String body;

    // Stored as the constant's name ("NEWS"), so reordering the enum never corrupts data.
    @CmsField(listed = true, filterable = true)
    @Enumerated(EnumType.STRING)
    private Category category;

    // LAZY = load the author only when touched. Another managed type: a searchable dropdown.
    @CmsField(listed = true)
    @ManyToOne(fetch = FetchType.LAZY)
    private Author author;

    // Media is referenced by plain id: cover_id has no foreign key to the CMS's media table.
    @CmsField
    @ManyToOne(fetch = FetchType.LAZY)
    private MediaAsset cover;

    // @ElementCollection = a list of plain values kept in its own table; @OrderColumn keeps their order on reload.
    @CmsField
    @ElementCollection
    @CollectionTable(name = "blog_post_tags")
    @OrderColumn(name = "position")
    private List<String> tags = new ArrayList<>();

    @Embedded
    private Publication publication = new Publication();

    @Embedded
    private SoftDeletion softDeletion = new SoftDeletion();

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public Author getAuthor() { return author; }
    public void setAuthor(Author author) { this.author = author; }

    public MediaAsset getCover() { return cover; }
    public void setCover(MediaAsset cover) { this.cover = cover; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    @Override
    public Publication getPublication() { return publication; }

    @Override
    public SoftDeletion getSoftDeletion() { return softDeletion; }
}
