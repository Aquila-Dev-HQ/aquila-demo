# aquila-demo

A complete site built on the Aquila platform and its modules, to try things out in and to copy from. It is an ordinary
Spring Boot application (a "host"): the CMS and each module are dependencies in `pom.xml`, the file in which Maven, the
build tool, is told what the project needs.

The other repositories:

- [`aquila-cms`](https://github.com/Aquila-Dev-HQ/aquila-cms): the platform, the CMS itself.
- [`aquila-page`](https://github.com/Aquila-Dev-HQ/aquila-page): the pages module.
- [`aquila-design`](https://github.com/Aquila-Dev-HQ/aquila-design): the design system module.
- [`aquila-cli`](https://github.com/Aquila-Dev-HQ/aquila-cli): the `aquila` command-line tool, which creates and runs sites.
- [`aquila-cms-docs`](https://github.com/Aquila-Dev-HQ/aquila-cms-docs): the source of the documentation site.

Licence: Apache License 2.0 (see [`LICENSE`](LICENSE)).

**The documentation is at <https://docs.aquila-cms.dev>.** It describes release 0.1.0; this site may use things that
are newer.

**This site is built on the platform's release** named in `pom.xml`, 0.1.0, which Maven downloads. It is built on the
pages module's version named there too, which is a development version until the module's release 0.2.0 is published, so
it has to be installed from the `aquila-page` repository first (see [Building and running](#building-and-running)). To
start a site of your own on the released packages from Maven Central, use the
[`aquila` tool](https://github.com/Aquila-Dev-HQ/aquila-cli).

What it shows:

- **The CMS** (`aquila-cms`): a blog whose types are JPA entities in `src/main/java/dev/aquilacms/example/blog/`, with
  their tables in `db/migration/V2__blog.sql` and label overrides in `messages.properties`.
- **A Vue front end** in `frontend/` that reads the public API through `@aquila-cms/client`: a blog list at `/` and a
  post at `/posts/:slug`.
- **Pages** (`aquila-page`), made of blocks:
  - `templates/pages/content.html`, a template file with one slot, `content`;
  - `HeroBlock` in `dev/aquilacms/example/pages/`, a block of the site's own, drawn by `templates/blocks/hero.html`;
  - `LatestPostsData`, a page controller that gives a template the three newest published blog posts.

  No template or page is shipped: "Making a page" below has the steps.
- **The site's own code beside the CMS**: `Note`, its controller and its migration (`V1__notes.sql`), and its security
  rules in `SiteSecurityConfig`.

## Building and running

The site is built against the platform's release, which Maven downloads, and the pages module (`aquila-page`), which
Maven takes from your local repository (`~/.m2`) until the module's release is published. The front end reads the client
package straight from the platform's folder (the `aquila-cms` repository), so the three repositories have to be checked
out next to each other:

```
projects/
  aquila-cms/     the platform
  aquila-page/    the pages module
  aquila-demo/    this site
```

- **Everything in one go:** `./build-all.sh` installs the platform, then the module, then builds this site. Use it the
  first time, and after a change to the module or to the platform's client package. The site's Java side stays on the
  platform's release, whatever the platform's folder holds.
- **Only this site**, when the module is installed and the client package is built: `mvn -q clean install`.
- **Run it:** `mvn spring-boot:run`, then open <http://localhost:8080/>. The admin is at `/cms/admin/`: sign in as `admin`
  with the password `admin`. That login is for trying things on your own machine only: never use it on a site that
  others can reach. The database is a file under `data/`, which git ignores.

## Making a page

Templates are made in the admin, so do this once in a new database. Log in at `/cms/admin/`.

1. **Templates, New.** Name it "Content Page" and choose `pages/content` as its File. A hint says that the file has a
   slot "content" that is not set up yet.
2. **Controller** (optional): "Latest Posts Data" lists the newest blog posts at the foot of each page.
3. **Slots, Add.** Key: `content`. Label: "Main content".
4. **Blocks allowed in this slot, Add.** Choose Hero, with the name "Large banner" and the CSS class `banner-lg`. Add
   again: Rich text, with the name "Paragraph". The hint is gone. Save.
5. **Pages, New.** Give it a title and choose the template "Content Page".
6. **Add block**, beside "Main content": fill in a "Large banner" and a "Paragraph". Save, then Publish.
7. **Open `/<slug>`.** Ticking "Home page?" and publishing again puts the page at `/`, in place of the Vue blog list.

A CSS class does something only if the page has a rule for it; `banner-lg` is in the `<style>` of `content.html`. The
documentation explains templates, blocks and page controllers, beginning at
[Pages](https://docs.aquila-cms.dev/pages/overview).

## Working on the front end with hot reload

1. Start the site: `mvn spring-boot:run` (port 8080 by default).
2. In another terminal, `cd frontend`, run `npm ci` once, then `npm run dev`. If the site runs on another port, say
   8081, use `BACKEND_PORT=8081 npm run dev`.
3. Open <http://localhost:5173/>. Vite proxies `/cms` and `/api` to the site.

After changing the client package, run `npm run build` in `aquila-cms/aquila-cms/client` (or `mvn install` there) so the
site sees the new `dist/`.

## Which versions it uses

`aquila.version` and `aquila-page.version` in `pom.xml`. A new module gets a dependency and a version property of its
own there.
