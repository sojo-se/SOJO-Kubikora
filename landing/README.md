# Kubikora landing page

Static landing page for <https://kubikora.se/>. No build step, PHP, cookies,
tracking or external dependencies are required.

## Files

- `index.html` – the page (Swedish by default, with an English toggle)
- `styles.css` – responsive styling
- `main.js` – language toggle and localized title/meta tags
- `assets/` – icon, Open Graph image, favicons and WebP screenshots
- `manuals/` – Swedish and English PDF quick guides
- `robots.txt`, `sitemap.xml`, `site.webmanifest`

## Publish on Loopia

Upload the **contents** of this `landing/` folder directly to your web hosting
root (the folder Loopia shows for your website, often `public_html` or
`httpdocs` depending on the hosting package). Make sure `index.html` ends up in
the root, so `https://kubikora.se/` opens the page.

You can use Loopia's file manager or FTP/FileZilla. After uploading:

1. Make sure `kubikora.se` points to the Loopia web hosting in Loopia's control
   panel.
2. Enable SSL/HTTPS for the domain (Let's Encrypt is available from Loopia).
3. Visit <https://kubikora.se/> and check that the images, both PDF manuals and
   both language versions work.

The page uses relative links only, so it also works from a subfolder during
testing. No server configuration is required; `.webp` images and PDFs are
standard static files.

## Updating content

- Download links point to the GitHub release `v1.0.0`.
- When changing `styles.css` or `main.js`, bump the `?v=` query string in
  `index.html` so browsers do not keep serving an old cached file.
- Replace files in `assets/` if the screenshots or app icon change.
- Replace `manuals/USER_GUIDE.pdf` and `manuals/USER_GUIDE_EN.pdf` together
  with the guides in `docs/`.
- Update `sitemap.xml` (`lastmod`) when making significant content changes.

The page is released under the same MIT License as Kubikora.
