package dev.aquilacms.example.pages;

import dev.aquilacms.cms.content.CmsField;
import dev.aquilacms.cms.content.CmsFieldType;
import dev.aquilacms.cms.content.MediaRef;
import dev.aquilacms.page.block.AquilaPageBlock;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * A banner a content manager can place in a page. Extending {@link AquilaPageBlock} is all it takes: the class is found
 * at startup, "Hero" is offered when a template's slot is set up, and it is drawn by
 * {@code templates/blocks/hero.html}, a file found by the name of this class.
 *
 * <p>A block is data inside its page, stored there as JSON: no table and no migration.
 */
public class HeroBlock extends AquilaPageBlock {

    @CmsField
    @NotBlank
    @Size(max = 120)
    private String heading;

    // The id of an image in the media library. The view gets the image itself, with its url and altText.
    @CmsField
    private MediaRef image;

    @CmsField(type = CmsFieldType.RICH_TEXT)
    @Size(max = 20000)
    private String text;

    public String getHeading() { return heading; }
    public void setHeading(String heading) { this.heading = heading; }

    public MediaRef getImage() { return image; }
    public void setImage(MediaRef image) { this.image = image; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}
