package dev.aquilacms.example.blog;

import dev.aquilacms.cms.content.CmsField;
import dev.aquilacms.cms.content.CmsFieldType;
import dev.aquilacms.cms.content.CmsType;
import dev.aquilacms.cms.content.SoftDeletable;
import dev.aquilacms.cms.content.SoftDeletion;
import dev.aquilacms.cms.model.MediaAsset;
import dev.aquilacms.core.Model;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Example code only. Delete when a real blog module exists.
 *
 * <p>An author is not publishable (no draft stage) but can be trashed. {@code publicApi = true} still serves it from
 * the public API, so the blog list can show an author next to each post. {@code @Entity} makes it a JPA entity, a class
 * whose objects are stored as rows of a table; {@code @CmsType}/{@code @CmsField} say what the CMS may show.
 */
@Entity
@Table(name = "author")
@CmsType(apiId = "author", publicApi = true)
public class Author extends Model implements SoftDeletable {

    @CmsField(title = true, listed = true, searchable = true)
    private String name;

    @CmsField(type = CmsFieldType.LONG_TEXT)
    private String bio;

    // Media is referenced by plain id: photo_id has no foreign key to the CMS's media table.
    @CmsField
    @ManyToOne(fetch = FetchType.LAZY)
    private MediaAsset photo;

    // The capability's columns (deleted_at) come from this embeddable: its fields are columns of this table.
    @Embedded
    private SoftDeletion softDeletion = new SoftDeletion();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public MediaAsset getPhoto() { return photo; }
    public void setPhoto(MediaAsset photo) { this.photo = photo; }

    @Override
    public SoftDeletion getSoftDeletion() { return softDeletion; }
}
